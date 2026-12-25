package com.efu.bancacase.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object EfuColors {
    val Primary = Color(0xFF0B6B4F)
    val PrimaryDark = Color(0xFF084F3A)
    val PrimaryLight = Color(0xFFE6F2EC)
    val SurfaceBg = Color(0xFFF4F8F6)
    val CardBg = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFD8E4DE)
    val TextPrimary = Color(0xFF12231C)
    val TextSecondary = Color(0xFF52665D)
    val WhatsAppGreen = Color(0xFF1FA855)
    val WarningBg = Color(0xFFFFF6E5)
    val WarningBorder = Color(0xFFF0B44C)
    val WarningText = Color(0xFF8A5200)
    val ErrorRed = Color(0xFFC62828)
    val ErrorBg = Color(0xFFFDECEC)
}

private val EfuLightColors = lightColorScheme(
    primary = EfuColors.Primary,
    onPrimary = Color.White,
    primaryContainer = EfuColors.PrimaryLight,
    onPrimaryContainer = EfuColors.PrimaryDark,
    secondary = EfuColors.WhatsAppGreen,
    onSecondary = Color.White,
    background = EfuColors.SurfaceBg,
    onBackground = EfuColors.TextPrimary,
    surface = EfuColors.CardBg,
    onSurface = EfuColors.TextPrimary,
    surfaceVariant = Color(0xFFEBF2EE),
    onSurfaceVariant = EfuColors.TextSecondary,
    outline = EfuColors.CardBorder,
    error = EfuColors.ErrorRed,
    errorContainer = EfuColors.ErrorBg
)

private val EfuTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun EfuBancaCaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EfuLightColors,
        typography = EfuTypography,
        content = content
    )
}
