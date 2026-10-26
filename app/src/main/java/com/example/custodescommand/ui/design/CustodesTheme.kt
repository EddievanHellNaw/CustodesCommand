package com.example.custodescommand.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The only colour declarations needed throughout Custodes Command. */
object CustodesPalette {
    val Background = Color(0xFF0B0D12)
    val Surface = Color(0xFF161820)
    val Card = Color(0xFF1B1D26)
    val Gold = Color(0xFFE6BD64)
    val GoldMuted = Color(0xFFAF8C49)
    val Text = Color(0xFFF4F0E7)
    val SubtleText = Color(0xFFBBB4A7)
    val Outline = Color(0xFF4F4433)
    val Crimson = Color(0xFFFF8585)
}

private val custodesColors = darkColorScheme(
    primary = CustodesPalette.Gold,
    onPrimary = Color(0xFF211709),
    primaryContainer = Color(0xFF42321C),
    onPrimaryContainer = CustodesPalette.Text,
    secondary = CustodesPalette.GoldMuted,
    onSecondary = Color(0xFF16120B),
    background = CustodesPalette.Background,
    onBackground = CustodesPalette.Text,
    surface = CustodesPalette.Surface,
    onSurface = CustodesPalette.Text,
    surfaceVariant = CustodesPalette.Card,
    onSurfaceVariant = CustodesPalette.SubtleText,
    outline = CustodesPalette.GoldMuted,
    outlineVariant = CustodesPalette.Outline,
    error = CustodesPalette.Crimson,
    onError = CustodesPalette.Background
)

private val custodesTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 31.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 27.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontSize = 23.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 21.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
)

private val custodesShapes = Shapes(
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(23.dp)
)

/** Wrap the app once in MainActivity.setContent; this styles every Material 3 screen. */
@Composable
fun CustodesCommandTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = custodesColors,
        typography = custodesTypography,
        shapes = custodesShapes,
        content = content
    )
}
