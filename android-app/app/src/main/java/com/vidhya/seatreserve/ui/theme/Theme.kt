package com.vidhya.seatreserve.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// BookMyShow-inspired + SAVIDHYA Palette
val BmsCrimson = Color(0xFFF84464)
val BmsCrimsonDark = Color(0xFFD62D4D)
val BmsCharcoal = Color(0xFF1F2533)
val BmsCharcoalLight = Color(0xFF2B3148)
val SavidhyaNavy = Color(0xFF0F2C59)
val SavidhyaTeal = Color(0xFF0D9488)
val SeatAvailableGreen = Color(0xFF16A34A)
val SeatAvailableBg = Color(0xFFF0FDF4)
val SeatHeldAmber = Color(0xFFD97706)
val SeatHeldBg = Color(0xFFFEF3C7)
val SeatOccupiedBorder = Color(0xFFCBD5E1)
val SeatOccupiedBg = Color(0xFFF1F5F9)
val SurfaceWhite = Color(0xFFFFFFFF)
val BackgroundSoft = Color(0xFFF5F5F7)
val TextPrimary = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)

private val SavidhyaColorScheme = lightColorScheme(
    primary = BmsCrimson,
    onPrimary = Color.White,
    secondary = BmsCharcoal,
    onSecondary = Color.White,
    tertiary = SavidhyaTeal,
    background = BackgroundSoft,
    surface = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun VidhyaSeatReserveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SavidhyaColorScheme,
        content = content
    )
}
