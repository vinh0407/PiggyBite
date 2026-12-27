package com.piggybite.app.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// PIGGYBITE QUIET LUXURY DESIGN SYSTEM (iOS NẾP AESTHETIC)
// Warm Alabaster Paper & Deep Obsidian / Natural Jade Emerald
// ==========================================

// LIGHT MODE PALETTE — Warm Porcelain & Editorial Linen
val PiggyBgLight = Color(0xFFF6F5F0)             // Nền giấy ấm Alabaster siêu dịu mắt (Nếp signature)
val PiggySurfaceLight = Color(0xFFFFFFFF)        // Nền thẻ sứ trắng tinh khiết
val PiggySurfaceSoftLight = Color(0xFFEFEEE8)    // Ô nhập / Nền phụ màu đá ấm (Warm Stone)
val PiggySurfaceHoverLight = Color(0xFFE7E5DD)
val PiggyBorderLight = Color(0xFFE8E6DE)         // Viền hairline ấm tinh tế
val PiggyTextLight = Color(0xFF141514)           // Chữ chính đen mực Obsidian (Rich Ink)
val PiggyMutedLight = Color(0xFF6B6A65)          // Chữ phụ xám ấm (Warm Graphite)
val PiggySubtleLight = Color(0xFF9C9A93)         // Chữ ghi chú màu sỏi nhạt

// DARK MODE PALETTE — Pure OLED Obsidian & Brushed Charcoal
val PiggyBgDark = Color(0xFF0A0A0B)              // Nền OLED đen tuyền sang trọng
val PiggySurfaceDark = Color(0xFF151618)         // Nền thẻ than chì nổi
val PiggySurfaceSoftDark = Color(0xFF1E2023)     // Ô nhập / Nền phụ xám than
val PiggySurfaceHoverDark = Color(0xFF26282C)
val PiggyBorderDark = Color(0xFF26282C)          // Viền hairline sáng nhẹ trên nền tối
val PiggyTextDark = Color(0xFFF5F4F0)            // Chữ chính trắng ngà ấm (Ivory)
val PiggyMutedDark = Color(0xFF8E8D88)           // Chữ phụ bạc ấm
val PiggySubtleDark = Color(0xFF61605B)          // Chữ ghi chú trầm

// BRAND ACCENTS — Natural Jade Emerald & Deep Obsidian
val PiggyPrimary = Color(0xFF147D5B)             // Xanh ngọc lá nếp trầm sang trọng (Jade Emerald)
val PiggyPrimaryDark = Color(0xFF0E6045)
val PiggyPrimarySoftLight = Color(0xFFE7F4EE)    // Nền ngọc bích siêu nhẹ
val PiggyPrimarySoftDark = Color(0xFF122C23)
val PiggyNavy = Color(0xFF141716)                // Obsidian Forest Ink
val PiggyNavyDark = Color(0xFF0D100F)

// LUXURY INK / OBSIDIAN TOKENS (iOS primary CTA & hero surfaces)
val PiggyObsidian = Color(0xFF141615)
val PiggyObsidianLight = Color(0xFF222624)
val PiggyIvory = Color(0xFFF7F6F2)
val PiggyChampagne = Color(0xFFD4B886)

// SEMANTIC COLORS — Muted Editorial Financial Tones
val PiggyGreen = Color(0xFF158059)               // Thu nhập / Thành công (Jade)
val PiggyGreenSoftLight = Color(0xFFE8F5EF)
val PiggyGreenSoftDark = Color(0xFF132E24)

val PiggyRed = Color(0xFFC94A4A)                 // Chi tiêu / Cảnh báo (Muted Terracotta Rose)
val PiggyRedSoftLight = Color(0xFFFCECEC)
val PiggyRedSoftDark = Color(0xFF351B1D)

val PiggyOrange = Color(0xFFC8742B)              // Cà phê / Ăn uống (Warm Ochre)
val PiggyOrangeSoftLight = Color(0xFFFBF1E7)
val PiggyOrangeSoftDark = Color(0xFF332418)

val PiggyViolet = Color(0xFF6E56CF)              // Mua sắm / AI Magic (Refined Iris)
val PiggyVioletSoftLight = Color(0xFFF1EEFC)
val PiggyVioletSoftDark = Color(0xFF231D38)

val PiggyAmber = Color(0xFFD9941E)               // Vàng hổ phách trầm
val PiggyAmberSoftLight = Color(0xFFFCF4E3)
val PiggyAmberSoftDark = Color(0xFF332814)

// HERO CARD GRADIENT — Matte Obsidian & Deep Emerald Sheen (Apple Card / Nếp Dark Card)
val HeroGradientStart = Color(0xFF131615)
val HeroGradientMid = Color(0xFF1A2320)
val HeroGradientEnd = Color(0xFF14342A)

// BACKWARD COMPATIBILITY ALIASES (Preserves all existing screen & dialog references)
val PureWhite = Color(0xFFFFFFFF)
val ModernBackground = PiggyBgLight
val CardBackground = PiggySurfaceLight
val CardBorder = PiggyBorderLight
val CardBorderLight = PiggySurfaceSoftLight

val TextDeepNavy = PiggyTextLight
val TextMain = PiggyTextLight
val TextMuted = PiggyMutedLight
val TextSub = PiggySubtleLight

val HighlightBlueLightBg = PiggyPrimarySoftLight
val HighlightBlueLightBorder = Color(0xFFBDE3D2)
val HighlightBlueLightText = PiggyPrimary
val SkyBluePrimary = PiggyPrimary
val SkyBlueHover = PiggyPrimaryDark
val SkyBlueVibrant = Color(0xFF1E9B72)
val SkyBlueSoft = PiggyPrimarySoftLight
val SkyBlueUltraLight = Color(0xFFF2F9F6)

val DarkAppBackground = PiggyBgDark
val DarkCardBackground = PiggySurfaceDark
val DarkCardBorder = PiggyBorderDark

val DarkTextMain = PiggyTextDark
val DarkTextMuted = PiggyMutedDark
val DarkTextSub = PiggySubtleDark

val DarkHighlightNavyBg = PiggyPrimarySoftDark
val DarkHighlightNavyBorder = Color(0xFF1F4739)
val DarkHighlightNavyText = Color(0xFF34D399)
val DarkTitleBlue = Color(0xFF34D399)

val DarkButtonBg = PiggySurfaceSoftDark
val DarkButtonBorder = PiggyBorderDark
val DarkButtonIconBg = Color(0xFF25282C)
val DarkButtonText = PiggyTextDark

val DarkHeroBtnBg = Color(0xFF151918)
val DarkHeroBtnBorder = Color(0xFF263831)
val DarkHeroBtnText = Color(0xFFFFFFFF)

val IncomeGreen = PiggyGreen
val IncomeGreenSoft = PiggyGreenSoftLight
val ExpenseRed = PiggyRed
val ExpenseRedSoft = PiggyRedSoftLight
val GoldAccent = PiggyAmber

val DarkExpenseBg = PiggyRedSoftDark
val DarkExpenseBorder = Color(0xFF4A2326)
val DarkExpenseText = Color(0xFFF08080)

val DarkIncomeBg = PiggyGreenSoftDark
val DarkIncomeBorder = Color(0xFF1B4335)
val DarkIncomeText = Color(0xFF34D399)

val NepGreenPrimary = PiggyPrimary
val NepGreenHover = PiggyPrimaryDark
val NepGreenAccent = Color(0xFF34D399)
val NepGreenSoft = PiggyPrimarySoftLight
val NepGreenUltraLight = Color(0xFFF2F9F6)
val ForestGreen = PiggyPrimary
val ForestGreenDark = PiggyObsidian
val ForestGreenHover = PiggyPrimaryDark
val MintLight = PiggyPrimarySoftLight
val MintSoft = PiggyPrimarySoftLight
val CreamBackground = PiggyBgLight
