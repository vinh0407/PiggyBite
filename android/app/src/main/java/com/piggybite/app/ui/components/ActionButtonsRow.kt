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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyBorderDark
import com.piggybite.app.ui.theme.PiggyBorderLight
import com.piggybite.app.ui.theme.PiggyGreen
import com.piggybite.app.ui.theme.PiggyGreenSoftDark
import com.piggybite.app.ui.theme.PiggyGreenSoftLight
import com.piggybite.app.ui.theme.PiggyOrange
import com.piggybite.app.ui.theme.PiggyOrangeSoftDark
import com.piggybite.app.ui.theme.PiggyOrangeSoftLight
import com.piggybite.app.ui.theme.PiggyPrimary
import com.piggybite.app.ui.theme.PiggyPrimarySoftDark
import com.piggybite.app.ui.theme.PiggyPrimarySoftLight
import com.piggybite.app.ui.theme.PiggySurfaceDark
import com.piggybite.app.ui.theme.PiggySurfaceLight
import com.piggybite.app.ui.theme.PiggySurfaceSoftDark
import com.piggybite.app.ui.theme.PiggyViolet
import com.piggybite.app.ui.theme.PiggyVioletSoftDark
import com.piggybite.app.ui.theme.PiggyVioletSoftLight

@Composable
fun ActionButtonsRow(
    onScanQr: () -> Unit,
    onPasteStk: () -> Unit,
    onAddManual: () -> Unit,
    onMyQr: () -> Unit,
    onOpenNotificationSimulator: () -> Unit = {}
) {
    val isDark = LocalIsDarkMode.current

    // Single sleek iOS 4-column Quick Action Dock (Revolut / Apple Wallet / Nếp aesthetic)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (isDark) PiggySurfaceDark else PiggySurfaceLight)
            .border(
                0.8.dp,
                if (isDark) PiggyBorderDark else PiggyBorderLight,
                RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickActionTile(
            modifier = Modifier.weight(1f),
            label = "Quét QR",
            icon = Icons.Default.QrCodeScanner,
            iconBg = if (isDark) PiggySurfaceSoftDark else PiggyPrimarySoftLight,
            iconTint = if (isDark) Color(0xFF68B89A) else PiggyPrimary,
            onClick = onScanQr
        )

        QuickActionTile(
            modifier = Modifier.weight(1f),
            label = "Dán STK",
            icon = Icons.Default.ContentPaste,
            iconBg = if (isDark) PiggySurfaceSoftDark else PiggyVioletSoftLight,
            iconTint = if (isDark) Color(0xFFA69AD6) else PiggyViolet,
            onClick = onPasteStk
        )

        QuickActionTile(
            modifier = Modifier.weight(1f),
            label = "Ghi chép",
            icon = Icons.Default.Edit,
            iconBg = if (isDark) PiggySurfaceSoftDark else PiggyOrangeSoftLight,
            iconTint = if (isDark) Color(0xFFD9AE6E) else PiggyOrange,
            onClick = onAddManual
        )

        QuickActionTile(
            modifier = Modifier.weight(1f),
            label = "QR của tôi",
            icon = Icons.Default.QrCode,
            iconBg = if (isDark) PiggySurfaceSoftDark else PiggyGreenSoftLight,
            iconTint = if (isDark) Color(0xFF68B89A) else PiggyGreen,
            onClick = onMyQr
        )
    }
}

@Composable
private fun QuickActionTile(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
