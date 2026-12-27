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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.piggybite.app.model.Bank
import com.piggybite.app.model.BankAccount
import com.piggybite.app.model.BankDirectory
import com.piggybite.app.ui.components.BankLogoView
import com.piggybite.app.ui.theme.DarkExpenseBg
import com.piggybite.app.ui.theme.DarkExpenseBorder
import com.piggybite.app.ui.theme.DarkExpenseText
import com.piggybite.app.ui.theme.DarkTextMuted
import com.piggybite.app.ui.theme.DarkTitleBlue
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyBorderDark
import com.piggybite.app.ui.theme.PiggyBorderLight
import com.piggybite.app.ui.theme.PiggyObsidian
import com.piggybite.app.ui.theme.PiggyPrimary
import com.piggybite.app.ui.theme.PiggyPrimarySoftDark
import com.piggybite.app.ui.theme.PiggyPrimarySoftLight
import com.piggybite.app.ui.theme.PiggySurfaceSoftDark
import com.piggybite.app.ui.theme.PiggySurfaceSoftLight
import com.piggybite.app.ui.theme.SkyBluePrimary
import com.piggybite.app.ui.theme.TextMuted
import com.piggybite.app.util.Formatters
import java.util.UUID

@Composable
fun AddBankAccountDialog(
    initialAccount: BankAccount? = null,
    onDismiss: () -> Unit,
    onSaveAccount: (BankAccount) -> Unit,
    onDeleteAccount: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkMode.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedBank by remember {
        mutableStateOf(
            if (initialAccount != null) {
                BankDirectory.findBankById(initialAccount.bankId) ?: BankDirectory.ALL_BANKS.first()
            } else {
                BankDirectory.ALL_BANKS.first()
            }
        )
    }
    var accountNumber by remember { mutableStateOf(initialAccount?.accountNumber ?: "") }
    var balanceText by remember {
        mutableStateOf(
            if (initialAccount != null && initialAccount.balance > 0) {
                Formatters.formatWithComma(initialAccount.balance)
            } else {
                ""
            }
        )
    }

    val filteredBanks = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            BankDirectory.ALL_BANKS
        } else {
            val q = searchQuery.lowercase()
            BankDirectory.ALL_BANKS.filter {
                it.shortName.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }
    }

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
                            text = if (initialAccount != null) "Chỉnh sửa ngân hàng / ví" else "Thêm tài khoản ngân hàng / Ví",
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

                    Text(
                        text = "CHỌN NGÂN HÀNG HOẶC VÍ ĐIỆN TỬ (36 NGÂN HÀNG VIỆT NAM):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Tìm kiếm ngân hàng, ví MoMo, VCB, MB...",
                                fontSize = 12.5.sp,
                                color = if (isDark) DarkTextMuted else TextMuted
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) DarkTitleBlue else SkyBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(filteredBanks) { b ->
                            val isSelected = selectedBank.id == b.id
                            val rowBg = if (isSelected) {
                                if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight
                            } else {
                                if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight
                            }
                            val rowBorder = if (isSelected) {
                                if (isDark) DarkTitleBlue else PiggyPrimary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(rowBg)
                                    .border(
                                        width = if (isSelected) 1.2.dp else 0.8.dp,
                                        color = rowBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedBank = b }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BankLogoView(bankId = b.id, size = 28.dp)

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = "${b.shortName} (${b.name})",
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Đã chọn",
                                        tint = if (isDark) DarkTitleBlue else PiggyPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Account Number
                    Text(
                        text = "SỐ TÀI KHOẢN (STK) / SỐ ĐIỆN THOẠI VÍ:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it },
                        placeholder = { Text("Ví dụ: 0988776655", color = if (isDark) DarkTextMuted else TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) DarkTitleBlue else SkyBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Balance Input
                    Text(
                        text = "SỐ TIỀN HIỆN CÓ TRONG TÀI KHOẢN (VNĐ):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { input ->
                            val (formatted, _) = Formatters.formatAmountInput(balanceText, input)
                            balanceText = formatted
                        },
                        placeholder = { Text("0", color = if (isDark) DarkTextMuted else TextMuted) },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) DarkTitleBlue else SkyBluePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (initialAccount != null && onDeleteAccount != null) {
                            Button(
                                onClick = {
                                    onDeleteAccount(initialAccount.id)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) DarkExpenseBg else Color(0xFFFCECEC),
                                    contentColor = if (isDark) DarkExpenseText else Color(0xFFC94A4A)
                                ),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDark) DarkExpenseBorder else Color(0xFFF5B7B7)
                                )
                            ) {
                                Text(text = "Xóa", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Button(
                            onClick = {
                                val bal = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                                val acc = BankAccount(
                                    id = initialAccount?.id ?: ("acc_" + UUID.randomUUID().toString().take(8)),
                                    bankId = selectedBank.id,
                                    bankName = selectedBank.shortName,
                                    accountNumber = accountNumber.trim(),
                                    balance = bal
                                )
                                onSaveAccount(acc)
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(2f)
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) PiggyPrimary else PiggyObsidian,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (initialAccount != null) "Lưu thay đổi" else "Thêm tài khoản",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
