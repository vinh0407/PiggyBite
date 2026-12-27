package com.piggybite.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piggybite.app.model.Transaction
import com.piggybite.app.ui.theme.DarkTextMuted
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyBorderDark
import com.piggybite.app.ui.theme.PiggyBorderLight
import com.piggybite.app.ui.theme.PiggyGreen
import com.piggybite.app.ui.theme.PiggyGreenSoftDark
import com.piggybite.app.ui.theme.PiggyGreenSoftLight
import com.piggybite.app.ui.theme.PiggyObsidian
import com.piggybite.app.ui.theme.PiggyOrange
import com.piggybite.app.ui.theme.PiggyOrangeSoftDark
import com.piggybite.app.ui.theme.PiggyOrangeSoftLight
import com.piggybite.app.ui.theme.PiggyPrimary
import com.piggybite.app.ui.theme.PiggyPrimarySoftDark
import com.piggybite.app.ui.theme.PiggyPrimarySoftLight
import com.piggybite.app.ui.theme.PiggyRed
import com.piggybite.app.ui.theme.PiggyRedSoftDark
import com.piggybite.app.ui.theme.PiggyRedSoftLight
import com.piggybite.app.ui.theme.PiggySurfaceDark
import com.piggybite.app.ui.theme.PiggySurfaceLight
import com.piggybite.app.ui.theme.PiggySurfaceSoftDark
import com.piggybite.app.ui.theme.PiggySurfaceSoftLight
import com.piggybite.app.ui.theme.PiggyViolet
import com.piggybite.app.ui.theme.PiggyVioletSoftDark
import com.piggybite.app.ui.theme.PiggyVioletSoftLight
import com.piggybite.app.ui.theme.TextMuted
import com.piggybite.app.util.Formatters

@Composable
fun TransactionList(
    transactions: List<Transaction>,
    onAddClick: () -> Unit,
    onSeeAllClick: () -> Unit = {}
) {
    val isDark = LocalIsDarkMode.current

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Editorial Section Header outside the grouped card (Authentic iOS Grouped Inset pattern)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Giao dịch gần đây",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSeeAllClick() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Xem tất cả",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grouped Inset Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) PiggySurfaceDark else PiggySurfaceLight)
                .border(
                    0.8.dp,
                    if (isDark) PiggyBorderDark else PiggyBorderLight,
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            if (transactions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = if (isDark) DarkTextMuted else TextMuted,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Chưa có giao dịch nào",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Quét mã QR hoặc thêm giao dịch đầu tiên",
                        fontSize = 12.5.sp,
                        color = if (isDark) DarkTextMuted else TextMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isDark) PiggyPrimary else PiggyObsidian)
                            .clickable { onAddClick() }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ghi thu chi",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            } else {
                val displayItems = transactions.take(5)
                Column {
                    displayItems.forEachIndexed { index, tx ->
                        TransactionRowItem(tx = tx)
                        if (index < displayItems.size - 1) {
                            // iOS Inset Hairline Divider (aligned with text, not icon)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 54.dp)
                                    .height(0.6.dp)
                                    .background(if (isDark) PiggyBorderDark else PiggyBorderLight)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(tx: Transaction) {
    val isDark = LocalIsDarkMode.current
    val (icon, bg, tint) = getCategoryVisuals(tx.category, tx.isIncome, isDark)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tx.category,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = if (tx.note.isNotBlank()) tx.note else tx.category,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${tx.category} · ${tx.bankName}",
                fontSize = 11.5.sp,
                color = if (isDark) DarkTextMuted else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = (if (tx.isIncome) "+" else "−") + Formatters.formatMoney(tx.amount),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (tx.isIncome) {
                        if (isDark) Color(0xFF34D399) else PiggyGreen
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontFeatureSettings = "tnum"
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = Formatters.formatTime(tx.timestamp),
                fontSize = 11.sp,
                color = if (isDark) DarkTextMuted else TextMuted
            )
        }
    }
}

private fun getCategoryVisuals(
    category: String,
    isIncome: Boolean,
    isDark: Boolean
): Triple<ImageVector, Color, Color> {
    if (isIncome) {
        return Triple(
            Icons.Default.Payments,
            if (isDark) PiggyGreenSoftDark else PiggyGreenSoftLight,
            if (isDark) Color(0xFF34D399) else PiggyGreen
        )
    }

    val lower = category.lowercase()
    return when {
        lower.contains("ăn") || lower.contains("cơm") || lower.contains("nhà hàng") -> Triple(
            Icons.Default.Restaurant,
            if (isDark) PiggyRedSoftDark else PiggyRedSoftLight,
            if (isDark) Color(0xFFF08080) else PiggyRed
        )
        lower.contains("cà phê") || lower.contains("cafe") || lower.contains("nước") -> Triple(
            Icons.Default.Coffee,
            if (isDark) PiggyOrangeSoftDark else PiggyOrangeSoftLight,
            if (isDark) Color(0xFFFBBF24) else PiggyOrange
        )
        lower.contains("sắm") || lower.contains("đồ") || lower.contains("quần áo") -> Triple(
            Icons.Default.ShoppingBag,
            if (isDark) PiggyVioletSoftDark else PiggyVioletSoftLight,
            if (isDark) Color(0xFFA78BFA) else PiggyViolet
        )
        lower.contains("xe") || lower.contains("di chuyển") || lower.contains("xăng") -> Triple(
            Icons.Default.DirectionsCar,
            if (isDark) PiggyPrimarySoftDark else PiggyPrimarySoftLight,
            if (isDark) Color(0xFF34D399) else PiggyPrimary
        )
        else -> Triple(
            Icons.Default.SyncAlt,
            if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight,
            if (isDark) DarkTextMuted else TextMuted
        )
    }
}
