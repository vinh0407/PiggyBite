package com.piggybite.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * PiggyBite Quiet Luxury Shapes & Dimensions (iOS Squircle Hierarchy)
 */
val PiggyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object PiggyRadius {
    val Chip = 12.dp
    val Button = 16.dp
    val TextField = 16.dp
    val Card = 24.dp
    val HeroCard = 28.dp
    val FloatingBar = 32.dp
    val Modal = 28.dp
    val Pill = 999.dp
}

object PiggySpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}
