package com.piggybite.app.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.piggybite.app.model.BankAccount
import com.piggybite.app.model.Transaction
import com.piggybite.app.ui.theme.DarkExpenseBg
import com.piggybite.app.ui.theme.DarkExpenseBorder
import com.piggybite.app.ui.theme.DarkExpenseText
import com.piggybite.app.ui.theme.DarkIncomeBg
import com.piggybite.app.ui.theme.DarkIncomeBorder
import com.piggybite.app.ui.theme.DarkIncomeText
import com.piggybite.app.ui.theme.DarkTextMuted
import com.piggybite.app.ui.theme.DarkTitleBlue
import com.piggybite.app.ui.theme.ExpenseRed
import com.piggybite.app.ui.theme.IncomeGreen
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyBorderDark
import com.piggybite.app.ui.theme.PiggyBorderLight
import com.piggybite.app.ui.theme.PiggyObsidian
import com.piggybite.app.ui.theme.PiggyPrimary
import com.piggybite.app.ui.theme.PiggyPrimarySoftDark
import com.piggybite.app.ui.theme.PiggyPrimarySoftLight
import com.piggybite.app.ui.theme.PiggySurfaceDark
import com.piggybite.app.ui.theme.PiggySurfaceLight
import com.piggybite.app.ui.theme.PiggySurfaceSoftDark
import com.piggybite.app.ui.theme.PiggySurfaceSoftLight
import com.piggybite.app.ui.theme.SkyBluePrimary
import com.piggybite.app.ui.theme.TextMuted
import com.piggybite.app.util.Formatters
import java.util.UUID

@Composable
fun AddTransactionDialog(
    accounts: List<BankAccount>,
    onDismiss: () -> Unit,
    onAddTransaction: (Transaction) -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkMode.current

    var isIncome by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var categoryText by remember { mutableStateOf(if (isIncome) "Lương" else "Ăn uống") }
    var selectedAccount by remember { mutableStateOf<BankAccount?>(accounts.firstOrNull()) }
    var isCashSelected by remember { mutableStateOf(accounts.isEmpty()) }

    val expenseCategories = listOf("Ăn uống", "Mua sắm", "Di chuyển", "Hóa đơn", "Giải trí", "Sức khỏe", "Khác")
    val incomeCategories = listOf("Lương", "Thưởng", "Kinh doanh", "Được cho/tặng", "Khác")
    val quickAmounts = listOf(50_000L to "50k", 100_000L to "100k", 200_000L to "200k", 500_000L to "500k")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    // Drag handle pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isDark) PiggyBorderDark else PiggyBorderLight)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ghi chép giao dịch",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Đóng",
                                tint = if (isDark) DarkTextMuted else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Toggle Income / Expense (42dp+ comfortable thumb height)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight)
                            .padding(4.dp)
                    ) {
                        val expBg = if (!isIncome) {
                            if (isDark) DarkExpenseBg else ExpenseRed
                        } else Color.Transparent
                        val expBorder = if (!isIncome && isDark) DarkExpenseBorder else Color.Transparent
                        val expText = if (!isIncome) {
                            if (isDark) DarkExpenseText else Color.White
                        } else (if (isDark) DarkTextMuted else TextMuted)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(expBg)
                                .border(if (!isIncome && isDark) 1.dp else 0.dp, expBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    isIncome = false
                                    categoryText = "Ăn uống"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Chi tiêu",
                                color = expText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }

                        val incBg = if (isIncome) {
                            if (isDark) DarkIncomeBg else IncomeGreen
                        } else Color.Transparent
                        val incBorder = if (isIncome && isDark) DarkIncomeBorder else Color.Transparent
                        val incText = if (isIncome) {
                            if (isDark) DarkIncomeText else Color.White
                        } else (if (isDark) DarkTextMuted else TextMuted)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(incBg)
                                .border(if (isIncome && isDark) 1.dp else 0.dp, incBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    isIncome = true
                                    categoryText = "Lương"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Thu nhập",
                                color = incText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Amount
                    Text(
                        text = "SỐ TIỀN (VNĐ):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            val (formatted, _) = Formatters.formatAmountInput(amountText, input)
                            amountText = formatted
                        },
                        placeholder = { Text("0", color = if (isDark) DarkTextMuted else TextMuted) },
                        textStyle = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) DarkTitleBlue else SkyBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Amount Chips for 1-thumb fast entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { (value, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight)
                                    .border(
                                        0.8.dp,
                                        if (isDark) PiggyBorderDark else PiggyBorderLight,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        amountText = Formatters.formatWithComma(value)
                                    }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Note
                    Text(
                        text = "GHI CHÚ / MÔ TẢ:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { input ->
                            noteText = input
                            if (input.length >= 3) {
                                if (!isIncome) {
                                    val aiRes = com.piggybite.app.service.ExpenseClassifierAI.getInstance(context).classifyExpense(input)
                                    if (aiRes.confidence >= 0.70f) {
                                        val match = when (aiRes.category) {
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_FOOD -> "Ăn uống"
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_SHOPPING -> "Mua sắm"
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_TRANSPORT -> "Di chuyển"
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_BILLS -> "Hóa đơn"
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_ENTERTAINMENT -> "Giải trí"
                                            com.piggybite.app.service.ExpenseClassifierAI.CAT_HEALTH -> "Sức khỏe"
                                            else -> null
                                        }
                                        if (match != null && expenseCategories.contains(match)) {
                                            categoryText = match
                                        }
                                    }
                                } else {
                                    val aiRes = com.piggybite.app.service.IncomeClassifierAI.getInstance(context).classifyIncome(input)
                                    if (aiRes.confidence >= 0.70f) {
                                        val match = when (aiRes.category) {
                                            com.piggybite.app.service.IncomeClassifierAI.CAT_SALARY -> "Lương"
                                            com.piggybite.app.service.IncomeClassifierAI.CAT_BONUS -> "Thưởng"
                                            com.piggybite.app.service.IncomeClassifierAI.CAT_BUSINESS -> "Kinh doanh"
                                            com.piggybite.app.service.IncomeClassifierAI.CAT_GIFT -> "Được cho/tặng"
                                            else -> null
                                        }
                                        if (match != null && incomeCategories.contains(match)) {
                                            categoryText = match
                                        }
                                    }
                                }
                            }
                        },
                        placeholder = { Text("Ví dụ: Cơm trưa, đổ xăng...", color = if (isDark) DarkTextMuted else TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) DarkTitleBlue else SkyBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Categories
                    Text(
                        text = "DANH MỤC:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val cats = if (isIncome) incomeCategories else expenseCategories
                        items(cats) { cat ->
                            val isSelected = categoryText == cat
                            val catBg = if (isSelected) {
                                if (isDark) PiggyPrimary else PiggyObsidian
                            } else {
                                if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight
                            }
                            val catBorder = if (isSelected) {
                                if (isDark) PiggyPrimary else PiggyObsidian
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                            val catText = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(catBg)
                                    .border(0.8.dp, catBorder, RoundedCornerShape(12.dp))
                                    .clickable { categoryText = cat }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = catText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Nguồn tiền / Tài khoản
                    Text(
                        text = "NGUỒN TIỀN:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val isSelected = isCashSelected
                            val cashBg = if (isSelected) {
                                if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight
                            } else {
                                if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight
                            }
                            val cashBorder = if (isSelected) {
                                if (isDark) DarkTitleBlue else PiggyPrimary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                            val cashText = if (isSelected) {
                                if (isDark) DarkTitleBlue else PiggyPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cashBg)
                                    .border(1.dp, cashBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        isCashSelected = true
                                        selectedAccount = null
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = cashText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tiền mặt",
                                    color = cashText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        items(accounts) { acc ->
                            val isSelected = !isCashSelected && selectedAccount?.id == acc.id
                            val accBg = if (isSelected) {
                                if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight
                            } else {
                                if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight
                            }
                            val accBorder = if (isSelected) {
                                if (isDark) DarkTitleBlue else PiggyPrimary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                            val accText = if (isSelected) {
                                if (isDark) DarkTitleBlue else PiggyPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accBg)
                                    .border(1.dp, accBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        isCashSelected = false
                                        selectedAccount = acc
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = acc.bankName,
                                    color = accText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val amount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                            if (amount <= 0L) {
                                Toast.makeText(context, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val availableBalance: Long = if (isCashSelected) {
                                accounts.find { it.id == "cash" || it.bankId == "cash" }?.balance ?: 0L
                            } else {
                                selectedAccount?.balance ?: 0L
                            }

                            if (!isIncome && amount > availableBalance) {
                                Toast.makeText(
                                    context,
                                    "Lỗi: Số tiền chi (${Formatters.formatMoney(amount)}) vượt quá số dư ví hiện có (${Formatters.formatMoney(availableBalance)})!",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@Button
                            }

                            val bId = if (isCashSelected) "cash" else (selectedAccount?.id ?: "cash")
                            val bName = if (isCashSelected) "Tiền mặt" else (selectedAccount?.bankName ?: "Tiền mặt")

                            val tx = Transaction(
                                id = "tx_" + UUID.randomUUID().toString().take(8),
                                amount = amount,
                                isIncome = isIncome,
                                bankAccountId = bId,
                                bankName = bName,
                                note = noteText.ifBlank { categoryText },
                                category = categoryText
                            )
                            onAddTransaction(tx)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) PiggyPrimary else PiggyObsidian,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Lưu giao dịch",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
