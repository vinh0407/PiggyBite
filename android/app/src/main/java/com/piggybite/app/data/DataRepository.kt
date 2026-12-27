package com.piggybite.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.piggybite.app.model.Bank
import com.piggybite.app.model.BankAccount
import com.piggybite.app.model.BankDirectory
import com.piggybite.app.model.NotificationCategory
import com.piggybite.app.model.ReceivedNotification
import com.piggybite.app.model.Transaction
import com.piggybite.app.service.ExpenseClassifierAI
import com.piggybite.app.service.IncomeClassifierAI
import com.piggybite.app.service.NotificationParser
import com.piggybite.app.service.ParsedNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class NotificationEvent(
    val bankName: String,
    val amount: Long,
    val isIncome: Boolean,
    val note: String,
    val newBalance: Long,
    val aiCategory: String = if (isIncome) "Thu nhập" else "Chi tiêu"
)

internal object BalanceLedger {
    const val CASH_ACCOUNT_ID = "cash"
    const val CASH_ACCOUNT_NAME = "Tiền mặt"

    fun applyTransaction(
        accounts: List<BankAccount>,
        tx: Transaction,
        now: Long = System.currentTimeMillis()
    ): List<BankAccount> {
        val currentAccs = accounts.toMutableList()
        val isCashTx = tx.bankAccountId == CASH_ACCOUNT_ID
        val accIdx = currentAccs.indexOfFirst {
            it.id == tx.bankAccountId || (isCashTx && it.bankId == CASH_ACCOUNT_ID)
        }
        if (accIdx >= 0) {
            val acc = currentAccs[accIdx]
            val newBal = if (tx.isIncome) acc.balance + tx.amount else maxOf(0L, acc.balance - tx.amount)
            currentAccs[accIdx] = acc.copy(balance = newBal, lastUpdated = now)
        } else if (isCashTx) {
            val initialBalance = if (tx.isIncome) tx.amount else 0L
            currentAccs.add(
                BankAccount(
                    id = CASH_ACCOUNT_ID,
                    bankId = CASH_ACCOUNT_ID,
                    bankName = CASH_ACCOUNT_NAME,
                    accountNumber = CASH_ACCOUNT_NAME,
                    balance = initialBalance,
                    lastUpdated = now
                )
            )
        }
        return currentAccs
    }
}

class DataRepository private constructor(private val appContext: Context) {

    private val prefs: SharedPreferences = appContext.getSharedPreferences("piggybite_native_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val incomeClassifier = IncomeClassifierAI.getInstance(appContext)
    private val expenseClassifier = ExpenseClassifierAI.getInstance(appContext)

    private val _accounts = MutableStateFlow<List<BankAccount>>(emptyList())
    val accounts: StateFlow<List<BankAccount>> = _accounts.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _receivedNotifications = MutableStateFlow<List<ReceivedNotification>>(emptyList())
    val receivedNotifications: StateFlow<List<ReceivedNotification>> = _receivedNotifications.asStateFlow()

    private val _isBalanceHidden = MutableStateFlow(prefs.getBoolean("hide_balance", false))
    val isBalanceHidden: StateFlow<Boolean> = _isBalanceHidden.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_enabled", false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _notificationEvents = MutableSharedFlow<NotificationEvent>(replay = 0)
    val notificationEvents: SharedFlow<NotificationEvent> = _notificationEvents.asSharedFlow()

    init {
        loadData()
    }

    private fun loadData() {
        // Tự động xóa sạch toàn bộ dữ liệu cũ trên máy theo yêu cầu người dùng
        val hasPurgedSampleData = prefs.getBoolean("has_purged_sample_data_v9_clean", false)
        if (!hasPurgedSampleData) {
            prefs.edit()
                .remove("bank_accounts")
                .remove("transactions")
                .remove("received_notifications")
                .putBoolean("has_purged_sample_data_v9_clean", true)
                .apply()
        }

        val accJson = prefs.getString("bank_accounts", null)
        val accList = if (!accJson.isNullOrBlank()) {
            val type = object : TypeToken<List<BankAccount>>() {}.type
            gson.fromJson<List<BankAccount>>(accJson, type) ?: emptyList()
        } else {
            emptyList()
        }
        _accounts.value = accList

        val txJson = prefs.getString("transactions", null)
        val txList = if (!txJson.isNullOrBlank()) {
            val type = object : TypeToken<List<Transaction>>() {}.type
            gson.fromJson<List<Transaction>>(txJson, type) ?: emptyList()
        } else {
            emptyList()
        }
        _transactions.value = txList

        val notifJson = prefs.getString("received_notifications", null)
        val notifList = if (!notifJson.isNullOrBlank()) {
            val type = object : TypeToken<List<ReceivedNotification>>() {}.type
            gson.fromJson<List<ReceivedNotification>>(notifJson, type) ?: emptyList()
        } else {
            emptyList()
        }
        _receivedNotifications.value = notifList

        saveAccounts(accList)
        saveTransactions(txList)
        saveReceivedNotifications(notifList)
    }

    fun addReceivedNotification(notif: ReceivedNotification) {
        val current = _receivedNotifications.value.toMutableList()
        current.add(0, notif)
        _receivedNotifications.value = current
        saveReceivedNotifications(current)
    }

    fun clearReceivedNotifications() {
        _receivedNotifications.value = emptyList()
        saveReceivedNotifications(emptyList())
    }

    fun deleteReceivedNotification(id: String) {
        val current = _receivedNotifications.value.filter { it.id != id }
        _receivedNotifications.value = current
        saveReceivedNotifications(current)
    }

    private fun saveReceivedNotifications(list: List<ReceivedNotification>) {
        prefs.edit().putString("received_notifications", gson.toJson(list)).apply()
    }

    private fun saveAccounts(list: List<BankAccount>) {
        prefs.edit().putString("bank_accounts", gson.toJson(list)).apply()
        try {
            com.piggybite.app.widget.PiggyBiteWidgetProvider.updateAllWidgets(appContext)
        } catch (_: Exception) {}
    }

    private fun saveTransactions(list: List<Transaction>) {
        prefs.edit().putString("transactions", gson.toJson(list)).apply()
        try {
            com.piggybite.app.widget.PiggyBiteWidgetProvider.updateAllWidgets(appContext)
        } catch (_: Exception) {}
    }

    fun toggleBalanceVisibility() {
        val next = !_isBalanceHidden.value
        _isBalanceHidden.value = next
        prefs.edit().putBoolean("hide_balance", next).apply()
    }

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        prefs.edit().putBoolean("dark_mode", next).apply()
    }

    fun getTotalBalance(): Long {
        return _accounts.value.sumOf { it.balance }
    }

    fun getTodayExpenses(): Long {
        val now = System.currentTimeMillis()
        val startOfDay = now - (now % 86400000L)
        return _transactions.value
            .filter { !it.isIncome && it.timestamp >= startOfDay }
            .sumOf { it.amount }
    }

    fun getTodayIncome(): Long {
        val now = System.currentTimeMillis()
        val startOfDay = now - (now % 86400000L)
        return _transactions.value
            .filter { it.isIncome && it.timestamp >= startOfDay }
            .sumOf { it.amount }
    }

    fun addOrUpdateAccount(account: BankAccount) {
        val current = _accounts.value.toMutableList()
        val idx = current.indexOfFirst { it.id == account.id }
        if (idx >= 0) {
            current[idx] = account
        } else {
            current.add(account)
        }
        _accounts.value = current
        saveAccounts(current)
    }

    fun saveAccountQr(accountId: String, qrPath: String) {
        val current = _accounts.value.toMutableList()
        val idx = current.indexOfFirst { it.id == accountId }
        if (idx >= 0) {
            current[idx] = current[idx].copy(qrImagePath = qrPath)
            _accounts.value = current
            saveAccounts(current)
        }
    }

    fun deleteAccount(accountId: String) {
        val current = _accounts.value.filter { it.id != accountId }
        _accounts.value = current
        saveAccounts(current)
    }

    fun addTransaction(tx: Transaction) {
        val currentTxs = _transactions.value.toMutableList()
        currentTxs.add(0, tx)
        _transactions.value = currentTxs
        saveTransactions(currentTxs)

        // Self-train AI if transaction has custom category and note
        if (tx.isIncome && tx.note.isNotBlank()) {
            incomeClassifier.train(tx.note, tx.category)
        } else if (!tx.isIncome && tx.note.isNotBlank()) {
            expenseClassifier.train(tx.note, tx.category)
        }

        // Adjust corresponding bank account balance (auto-creates cash wallet when missing)
        val updatedAccs = BalanceLedger.applyTransaction(_accounts.value, tx)
        if (updatedAccs != _accounts.value) {
            _accounts.value = updatedAccs
            saveAccounts(updatedAccs)
        }
    }

    /**
     * Xóa một bản ghi giao dịch khỏi danh sách lịch sử
     */
    fun deleteTransaction(txId: String) {
        val currentTxs = _transactions.value.filter { it.id != txId }
        _transactions.value = currentTxs
        saveTransactions(currentTxs)
    }

    /**
     * Báo giao dịch thất bại: Hoàn lại tiền vào ví nguồn đã trích
     */
    fun refundFailedTransaction(tx: Transaction): Boolean {
        // Xóa giao dịch thất bại khỏi lịch sử
        val currentTxs = _transactions.value.filter { it.id != tx.id }.toMutableList()

        // Nếu là giao dịch chi tiền, hoàn trả lại tiền vào ví nguồn
        if (!tx.isIncome) {
            val currentAccs = _accounts.value.toMutableList()
            val accIdx = currentAccs.indexOfFirst { 
                it.id == tx.bankAccountId || it.bankName.equals(tx.bankName, ignoreCase = true) 
            }
            if (accIdx >= 0) {
                val acc = currentAccs[accIdx]
                val refundedBal = acc.balance + tx.amount
                currentAccs[accIdx] = acc.copy(balance = refundedBal, lastUpdated = System.currentTimeMillis())
                _accounts.value = currentAccs
                saveAccounts(currentAccs)
            }

            // Ghi một giao dịch hoàn tiền vào lịch sử
            val refundTx = Transaction(
                id = UUID.randomUUID().toString(),
                amount = tx.amount,
                isIncome = true,
                category = "Hoàn tiền",
                note = "Hoàn tiền GD thất bại: ${tx.note.ifBlank { tx.category }}",
                bankAccountId = tx.bankAccountId,
                bankName = tx.bankName,
                timestamp = System.currentTimeMillis()
            )
            currentTxs.add(0, refundTx)
        }
        _transactions.value = currentTxs
        saveTransactions(currentTxs)
        return true
    }

    /**
     * Huấn luyện AI từ phản hồi người dùng khi xác nhận thông báo giao dịch
     */
    fun trainNotificationFeedback(notifId: String, isTransaction: Boolean, correctedCategory: String? = null) {
        val notif = _receivedNotifications.value.find { it.id == notifId } ?: return
        if (isTransaction) {
            if (notif.category == NotificationCategory.INCOME) {
                incomeClassifier.train(notif.rawText, correctedCategory ?: "Thu nhập khác")
            } else if (notif.category == NotificationCategory.EXPENSE) {
                expenseClassifier.train(notif.rawText, correctedCategory ?: "Chi tiêu khác")
            }
        }
    }

    fun processBankNotification(rawText: String): ParsedNotification? {
        // Automatically classify and save to notification history (Distinguishes Income, Expense, Promo/Ads)
        val classified = NotificationParser.classifyNotification(rawText)
        addReceivedNotification(classified)

        val parsed = NotificationParser.parse(rawText)
        if (parsed == null || parsed.amount <= 0L) {
            // Promotional or non-transaction notification - logged to history but no balance change
            return null
        }

        val currentAccs = _accounts.value.toMutableList()
        var targetAcc = currentAccs.firstOrNull { it.bankId == parsed.bank.id }

        if (targetAcc == null) {
            // Auto create account for this bank if not yet exists
            targetAcc = BankAccount(
                id = "acc_" + parsed.bank.id,
                bankId = parsed.bank.id,
                bankName = parsed.bank.shortName,
                accountNumber = if (parsed.accountNumber.isNotBlank()) parsed.accountNumber else "Auto",
                balance = if (parsed.isIncome) parsed.amount else 0L
            )
            currentAccs.add(targetAcc)
        } else {
            val idx = currentAccs.indexOfFirst { it.id == targetAcc.id }
            val newBal = if (parsed.isIncome) {
                targetAcc.balance + parsed.amount
            } else {
                maxOf(0L, targetAcc.balance - parsed.amount)
            }
            targetAcc = targetAcc.copy(balance = newBal, lastUpdated = System.currentTimeMillis())
            currentAccs[idx] = targetAcc
        }

        _accounts.value = currentAccs
        saveAccounts(currentAccs)

        // AI Categorization for Income & Expense
        var resolvedCategory = if (parsed.isIncome) "Thu nhập khác" else "Chi tiêu khác"
        if (parsed.isIncome) {
            val aiResult = incomeClassifier.classifyIncome(parsed.rawText)
            resolvedCategory = aiResult.category
            // Self-train only on confident predictions to avoid reinforcing mistakes
            if (aiResult.confidence >= IncomeClassifierAI.AUTO_LEARN_THRESHOLD) {
                incomeClassifier.train(parsed.rawText, resolvedCategory, weight = 1.0)
            }
        } else {
            val aiResult = expenseClassifier.classifyExpense(parsed.rawText)
            resolvedCategory = aiResult.category
            if (aiResult.confidence >= ExpenseClassifierAI.AUTO_LEARN_THRESHOLD) {
                expenseClassifier.train(parsed.rawText, resolvedCategory, weight = 1.0)
            }
        }

        // Record transaction
        val tx = Transaction(
            id = "tx_auto_" + UUID.randomUUID().toString().take(8),
            amount = parsed.amount,
            isIncome = parsed.isIncome,
            bankAccountId = targetAcc.id,
            bankName = parsed.bank.shortName,
            note = parsed.note,
            timestamp = System.currentTimeMillis(),
            category = resolvedCategory
        )
        val currentTxs = _transactions.value.toMutableList()
        currentTxs.add(0, tx)
        _transactions.value = currentTxs
        saveTransactions(currentTxs)

        // Broadcast notification event
        scope.launch {
            _notificationEvents.emit(
                NotificationEvent(
                    bankName = parsed.bank.shortName,
                    amount = parsed.amount,
                    isIncome = parsed.isIncome,
                    note = parsed.note,
                    newBalance = targetAcc.balance,
                    aiCategory = resolvedCategory
                )
            )
        }

        return parsed
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
        _isBiometricEnabled.value = enabled
    }

    fun isNotificationPromptDismissed(): Boolean = prefs.getBoolean("notification_prompt_dismissed", false)

    fun setNotificationPromptDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean("notification_prompt_dismissed", dismissed).apply()
    }

    fun restoreBackup(newAccounts: List<BankAccount>?, newTransactions: List<Transaction>?) {
        if (!newAccounts.isNullOrEmpty()) {
            _accounts.value = newAccounts
            saveAccounts(newAccounts)
        }
        if (!newTransactions.isNullOrEmpty()) {
            // Hợp nhất các giao dịch, tránh trùng lặp id
            val currentMap = _transactions.value.associateBy { it.id }.toMutableMap()
            newTransactions.forEach { tx ->
                currentMap[tx.id] = tx
            }
            val mergedList = currentMap.values.sortedByDescending { it.timestamp }
            _transactions.value = mergedList
            saveTransactions(mergedList)
        }
    }

    fun clearAllData() {
        prefs.edit()
            .remove("bank_accounts")
            .remove("transactions")
            .remove("received_notifications")
            .putBoolean("has_purged_sample_data_v7_final", true)
            .apply()
        _accounts.value = emptyList()
        _transactions.value = emptyList()
        _receivedNotifications.value = emptyList()
    }

    companion object {
        @Volatile
        private var instance: DataRepository? = null

        fun getInstance(context: Context): DataRepository {
            return instance ?: synchronized(this) {
                instance ?: DataRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
