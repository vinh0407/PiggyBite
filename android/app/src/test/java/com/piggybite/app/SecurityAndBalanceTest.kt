package com.piggybite.app

import com.piggybite.app.data.BalanceLedger
import com.piggybite.app.model.BankAccount
import com.piggybite.app.model.Transaction
import com.piggybite.app.util.BackupHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityAndBalanceTest {

    @Test
    fun escapeCsv_neutralizesSpreadsheetFormulasAndPreservesQuoting() {
        assertEquals("'=1+1", BackupHelper.escapeCsv("=1+1"))
        assertEquals("'+SUM(A1:A2)", BackupHelper.escapeCsv("+SUM(A1:A2)"))
        assertEquals("'-100", BackupHelper.escapeCsv("-100"))
        assertEquals("'@cmd|' /C calc'!A0", BackupHelper.escapeCsv("@cmd|' /C calc'!A0"))
        assertEquals("\"' =HYPERLINK(\"\"https://example.com\"\")\"", BackupHelper.escapeCsv(" =HYPERLINK(\"https://example.com\")"))
        assertEquals("'\t=1+1", BackupHelper.escapeCsv("\t=1+1"))
        assertEquals("\"'\r=1+1\"", BackupHelper.escapeCsv("\r=1+1"))
        assertEquals("\"Cơm trưa, trà đá\"", BackupHelper.escapeCsv("Cơm trưa, trà đá"))
        assertEquals("Ăn sáng", BackupHelper.escapeCsv("Ăn sáng"))
        assertEquals("", BackupHelper.escapeCsv(""))
    }

    @Test
    fun escapeCsv_neutralizesLineFeedPrefixWithoutCrashing() {
        assertEquals("\"'\n=1+1\"", BackupHelper.escapeCsv("\n=1+1"))
    }

    @Test
    fun applyTransaction_createsCashWalletOnFirstIncomeAndAvoidsDuplicate() {
        val income1 = Transaction(
            id = "tx_1",
            amount = 8_000_000L,
            isIncome = true,
            bankAccountId = "cash",
            bankName = "Tiền mặt",
            note = "Lương",
            category = "Lương"
        )
        val afterFirst = BalanceLedger.applyTransaction(emptyList(), income1)
        assertEquals(1, afterFirst.size)
        val cashAfterFirst = afterFirst.firstOrNull { it.id == "cash" }
        assertNotNull(cashAfterFirst)
        assertEquals("cash", cashAfterFirst!!.bankId)
        assertEquals("Tiền mặt", cashAfterFirst.bankName)
        assertEquals(8_000_000L, cashAfterFirst.balance)

        val income2 = income1.copy(id = "tx_2", amount = 500_000L)
        val afterSecond = BalanceLedger.applyTransaction(afterFirst, income2)
        assertEquals(1, afterSecond.size)
        assertEquals(8_500_000L, afterSecond.first().balance)
    }

    @Test
    fun applyTransaction_updatesExistingCashWalletOnExpenseAndClampsAtZero() {
        val initial = listOf(
            BankAccount(id = "cash", bankId = "cash", bankName = "Tiền mặt", accountNumber = "Tiền mặt", balance = 500_000L)
        )
        val expense = Transaction(
            id = "tx_exp",
            amount = 120_000L,
            isIncome = false,
            bankAccountId = "cash",
            bankName = "Tiền mặt",
            note = "Ăn trưa",
            category = "Ăn uống"
        )
        val afterExpense = BalanceLedger.applyTransaction(initial, expense)
        assertEquals(1, afterExpense.size)
        assertEquals(380_000L, afterExpense.first().balance)

        val overExpense = expense.copy(id = "tx_over", amount = 900_000L)
        val afterOver = BalanceLedger.applyTransaction(afterExpense, overExpense)
        assertEquals(0L, afterOver.first().balance)
    }

    @Test
    fun applyTransaction_matchesExistingBankIdCashAndDoesNotAffectOtherBanks() {
        val vcb = BankAccount(id = "acc_vcb", bankId = "vcb", bankName = "Vietcombank", accountNumber = "1234", balance = 2_000_000L)
        val customCash = BankAccount(id = "wallet_cash", bankId = "cash", bankName = "Tiền mặt", accountNumber = "Ví", balance = 300_000L)
        val tx = Transaction(
            id = "tx_cash",
            amount = 200_000L,
            isIncome = true,
            bankAccountId = "cash",
            bankName = "Tiền mặt",
            note = "Thưởng",
            category = "Thưởng"
        )
        val updated = BalanceLedger.applyTransaction(listOf(vcb, customCash), tx)
        assertEquals(2, updated.size)
        assertEquals(2_000_000L, updated.first { it.id == "acc_vcb" }.balance)
        assertEquals(500_000L, updated.first { it.id == "wallet_cash" }.balance)
    }

    @Test
    fun bankNotificationService_doesNotLogFullMessageContent() {
        val serviceFile = File("src/main/java/com/piggybite/app/service/BankNotificationListenerService.kt")
        assertTrue(serviceFile.exists())
        val content = serviceFile.readText(Charsets.UTF_8)
        assertFalse("Must not log fullMessage", content.contains("\$fullMessage"))
        assertFalse("Must not log raw notification text", content.contains("Received notification:"))
    }

    @Test
    fun manifestAndBackupRules_excludeSharedPrefsFromCloudAndDeviceTransfer() {
        val manifest = File("src/main/AndroidManifest.xml").readText(Charsets.UTF_8)
        assertTrue("Manifest must set dataExtractionRules", manifest.contains("android:dataExtractionRules=\"@xml/data_extraction_rules\""))
        assertTrue("Manifest must set fullBackupContent", manifest.contains("android:fullBackupContent=\"@xml/backup_rules\""))

        val extractionRules = File("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exist", extractionRules.exists())
        val extractionText = extractionRules.readText(Charsets.UTF_8)
        assertTrue(extractionText.contains("piggybite_native_prefs.xml"))
        assertTrue(extractionText.contains("cloud-backup"))
        assertTrue(extractionText.contains("device-transfer"))

        val legacyRules = File("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml must exist", legacyRules.exists())
        val legacyText = legacyRules.readText(Charsets.UTF_8)
        assertTrue(legacyText.contains("piggybite_native_prefs.xml"))
    }
}
