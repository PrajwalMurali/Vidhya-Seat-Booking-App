package com.vidhya.seatreserve.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandPurple = Color(0xFF4C1D95)
val BrandPurpleAccent = Color(0xFF5B21B6)
val SeatAvailableGreen = Color(0xFF16A34A)
val SeatAvailableBg = Color(0xFFF0FDF4)
val SeatOccupiedBorder = Color(0xFFCBD5E1)
val SeatOccupiedBg = Color(0xFFF1F5F9)
val SurfaceWhite = Color(0xFFFFFFFF)
val BackgroundSoft = Color(0xFFF8FAFC)
val TextPrimary = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)

private val VidhyaColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    secondary = BrandPurpleAccent,
    background = BackgroundSoft,
    surface = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun VidhyaSeatReserveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VidhyaColorScheme,
        content = content
    )
}
