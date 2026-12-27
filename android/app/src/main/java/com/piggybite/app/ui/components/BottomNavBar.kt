package com.piggybite.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piggybite.app.ui.theme.LocalIsDarkMode
import com.piggybite.app.ui.theme.PiggyBorderDark
import com.piggybite.app.ui.theme.PiggyBorderLight
import com.piggybite.app.ui.theme.PiggyMutedDark
import com.piggybite.app.ui.theme.PiggyMutedLight
import com.piggybite.app.ui.theme.PiggyObsidian
import com.piggybite.app.ui.theme.PiggyPrimary
import com.piggybite.app.ui.theme.PiggySurfaceDark
import com.piggybite.app.ui.theme.PiggySurfaceSoftDark
import com.piggybite.app.ui.theme.PiggySurfaceSoftLight
import com.piggybite.app.ui.theme.PiggyTextDark
import com.piggybite.app.ui.theme.PiggyTextLight

enum class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Tổng quan", Icons.Filled.Home, Icons.Outlined.Home),
    HISTORY("Lịch sử", Icons.Filled.Schedule, Icons.Outlined.Schedule),
    SCAN_QR("Quét QR", Icons.Filled.Home, Icons.Outlined.Home), // Giữ lại enum để tương thích
    REPORTS("Báo cáo", Icons.Filled.PieChart, Icons.Outlined.PieChart),
    SETTINGS("Cài đặt", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun BottomNavBar(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    onScanQrClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // iOS Frosted Floating Dock Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.10f)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(
                    if (isDark) {
                        PiggySurfaceDark.copy(alpha = 0.96f)
                    } else {
                        Color(0xFFFFFFFF).copy(alpha = 0.96f)
                    }
                )
                .border(
                    width = 0.8.dp,
                    color = if (isDark) PiggyBorderDark else PiggyBorderLight,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val leftTabs = listOf(NavTab.HOME, NavTab.HISTORY)
            val rightTabs = listOf(NavTab.REPORTS, NavTab.SETTINGS)

            // Left Tabs
            leftTabs.forEach { tab ->
                NavTabItem(
                    tab = tab,
                    isSelected = currentTab == tab,
                    isDark = isDark,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Center QR Scan Action (Signature Obsidian / Jade Squircle)
            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onScanQrClick() }
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(16.dp),
                                spotColor = if (isDark) PiggyPrimary.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.25f)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) PiggyPrimary else PiggyObsidian),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = "Quét QR",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Quét QR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) PiggyTextDark else PiggyTextLight,
                        letterSpacing = (-0.2).sp
                    )
                }
            }

            // Right Tabs
            rightTabs.forEach { tab ->
                NavTabItem(
                    tab = tab,
                    isSelected = currentTab == tab,
                    isDark = isDark,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    tab: NavTab,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (isDark) PiggyTextDark else PiggyTextLight
        } else {
            if (isDark) PiggyMutedDark else PiggyMutedLight
        },
        animationSpec = tween(180),
        label = "tabTint"
    )

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (isDark) PiggySurfaceSoftDark else PiggySurfaceSoftLight
        } else {
            Color.Transparent
        },
        animationSpec = tween(180),
        label = "tabBg"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.title,
                tint = tintColor,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = tab.title,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = tintColor,
                letterSpacing = (-0.15).sp
            )
        }
    }
}
