package com.piggybite.app.ui.dialogs

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.piggybite.app.model.Transaction
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyGreen
import com.piggybite.app.ui.theme.PiggyGreenSoftDark
import com.piggybite.app.ui.theme.PiggyGreenSoftLight
import com.piggybite.app.ui.theme.PiggyOrange
import com.piggybite.app.ui.theme.PiggyOrangeSoftDark
import com.piggybite.app.ui.theme.PiggyOrangeSoftLight
import com.piggybite.app.ui.theme.PiggyPrimarySoftDark
import com.piggybite.app.ui.theme.PiggyPrimarySoftLight
import com.piggybite.app.util.Formatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MonthlyWrappedDialog(
    transactions: List<Transaction>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkMode.current
    val scrollState = rememberScrollState()

    // Phân tích dữ liệu tháng hiện tại
    val now = Calendar.getInstance()
    val curMonth = now.get(Calendar.MONTH)
    val curYear = now.get(Calendar.YEAR)
    val monthTitle = "Tháng ${curMonth + 1}/${curYear}"

    val monthTransactions = remember(transactions) {
        transactions.filter { tx ->
            val cal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            cal.get(Calendar.MONTH) == curMonth && cal.get(Calendar.YEAR) == curYear
        }
    }

    val totalIncome = remember(monthTransactions) {
        monthTransactions.filter { it.isIncome }.sumOf { it.amount }
    }
    val totalExpense = remember(monthTransactions) {
        monthTransactions.filter { !it.isIncome }.sumOf { it.amount }
    }

    // Tỷ lệ tiết kiệm = (Thu - Chi) / Thu * 100%
    val savingsRate = remember(totalIncome, totalExpense) {
        if (totalIncome > 0) {
            val rate = ((totalIncome - totalExpense).toFloat() / totalIncome) * 100
            rate.toInt()
        } else {
            0
        }
    }

    // Danh mục chi nhiều nhất
    val topCategory = remember(monthTransactions) {
        val expenseTxs = monthTransactions.filter { !it.isIncome }
        val grouped = expenseTxs.groupBy { it.category }
        grouped.maxByOrNull { entry -> entry.value.sumOf { it.amount } }
    }

    // Ngày chi tiêu nhiều nhất
    val topExpenseDay = remember(monthTransactions) {
        val expenseTxs = monthTransactions.filter { !it.isIncome }
        val dayFormat = SimpleDateFormat("EEEE, dd/MM", Locale("vi", "VN"))
        val groupedByDay = expenseTxs.groupBy { tx -> dayFormat.format(Date(tx.timestamp)) }
        groupedByDay.maxByOrNull { entry -> entry.value.sumOf { it.amount } }
    }

    // Danh hiệu tài chính
    val badgeTitle = remember(savingsRate, totalExpense) {
        when {
            savingsRate >= 35 -> "BẬC THẦY TÍCH LŨY"
            savingsRate in 15..34 -> "CHI TIÊU THÔNG THÁI"
            savingsRate in 0..14 -> "CÂN BẰNG TÀI CHÍNH"
            else -> "CẦN CHÚ Ý CẮT GIẢM"
        }
    }
    val badgeIcon = remember(savingsRate) {
        when {
            savingsRate >= 35 -> Icons.Default.EmojiEvents
            savingsRate in 15..34 -> Icons.Default.Star
            savingsRate in 0..14 -> Icons.Default.Balance
            else -> Icons.Default.Warning
        }
    }
    val badgeSubtitle = remember(savingsRate) {
        when {
            savingsRate >= 35 -> "Bạn đang tích lũy cực kỳ xuất sắc, hãy tiếp tục duy trì!"
            savingsRate in 15..34 -> "Tỷ lệ chi tiêu và tiết kiệm của bạn rất lành mạnh."
            savingsRate in 0..14 -> "Mức tiết kiệm vừa phải, có thể tối ưu thêm các khoản ăn uống mua sắm."
            else -> "Chi tiêu tháng này đang vượt quá thu nhập, hãy xem lại các khoản chi lớn."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(0.8.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar (Minimal Quiet Luxury)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TỔNG KẾT THÁNG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Đóng",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Tháng ${curMonth + 1}/${curYear}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Badge Banner (Soft, editorial tone)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight)
                            .border(0.8.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = badgeIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = badgeTitle,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    letterSpacing = 0.4.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = badgeSubtitle,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Highlights Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Tỷ lệ tiết kiệm
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(0.6.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) PiggyGreenSoftDark else PiggyGreenSoftLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TỶ LỆ TIẾT KIỆM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (savingsRate >= 0) "+$savingsRate%" else "$savingsRate%",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (savingsRate >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        // 2. Danh mục tiêu tốn nhất
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(0.6.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) PiggyOrangeSoftDark else PiggyOrangeSoftLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFD9AE6E) else PiggyOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TIÊU TỐN NHIỀU NHẤT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val topCatName = topCategory?.key ?: "Chưa có"
                                val topCatAmount = topCategory?.value?.sumOf { it.amount } ?: 0L
                                Text(
                                    text = "$topCatName • ${Formatters.formatMoney(topCatAmount)}",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // 3. Ngày chi tiêu đỉnh điểm
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(0.6.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NGÀY CHI TIÊU ĐỈNH ĐIỂM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val topDayName = topExpenseDay?.key ?: "Chưa có"
                                val topDayAmount = topExpenseDay?.value?.sumOf { it.amount } ?: 0L
                                Text(
                                    text = "$topDayName • ${Formatters.formatMoney(topDayAmount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Nút Chia sẻ tổng kết
                    Button(
                        onClick = {
                            val shareText = """
                                PIGGYBITE WRAPPED • $monthTitle
                                - Danh hiệu: $badgeTitle
                                - Tỷ lệ tiết kiệm: $savingsRate%
                                - Chi nhiều nhất: ${topCategory?.key ?: "N/A"} (${Formatters.formatMoney(topCategory?.value?.sumOf { it.amount } ?: 0L)})
                                - Ngày chi đỉnh điểm: ${topExpenseDay?.key ?: "N/A"}
                                - Tổng thu: +${Formatters.formatMoney(totalIncome)}
                                - Tổng chi: -${Formatters.formatMoney(totalExpense)}
                                ---
                                Quản lý tài chính cá nhân an toàn, 100% Offline với PiggyBite!
                            """.trimIndent()

                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "PiggyBite Wrapped $monthTitle")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Chia sẻ tổng kết tài chính"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chia sẻ tổng kết",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
