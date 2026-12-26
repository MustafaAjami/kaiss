package com.qais.poet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

object QaisColors {
    val MidnightBg = Color(0xFF0D0A1F)
    val DeepNight = Color(0xFF130F29)
    val CardSurface = Color(0xFF1A1533)
    val CardElevated = Color(0xFF231C46)
    val InputBg = Color(0xFF100C24)
    val HeroStart = Color(0xFF1B283C)
    val HeroEnd = Color(0xFF23474D)
    val GoldPrimary = Color(0xFFD4AF37)
    val GoldChampagne = Color(0xFFFFE9A8)
    val GoldSoftBg = Color(0x24D4AF37)
    val GoldBorder = Color(0x55D4AF37)
    val SubtleBorder = Color(0x24FFFFFF)
    val ParchmentText = Color(0xFFF5EEDA)
    val MutedLavender = Color(0xFFC7B8DA)
    val DimText = Color(0xFF998BB0)
    val EmeraldOnline = Color(0xFF37D67A)
    val EmeraldSoft = Color(0xFFBFF6D3)
    val UserBubble = Color(0xFF292050)
    val RefusalBg = Color(0xFF2B1826)
    val RefusalBorder = Color(0x88FF8A9A)
    val DarkOnGold = Color(0xFF1A1206)
}

private val QaisColorScheme = darkColorScheme(
    primary = QaisColors.GoldPrimary,
    onPrimary = QaisColors.DarkOnGold,
    primaryContainer = QaisColors.GoldSoftBg,
    onPrimaryContainer = QaisColors.GoldChampagne,
    secondary = QaisColors.GoldChampagne,
    onSecondary = QaisColors.DarkOnGold,
    background = QaisColors.MidnightBg,
    onBackground = QaisColors.ParchmentText,
    surface = QaisColors.CardSurface,
    onSurface = QaisColors.ParchmentText,
    surfaceVariant = QaisColors.CardElevated,
    onSurfaceVariant = QaisColors.MutedLavender,
    outline = QaisColors.GoldBorder
)

val QaisTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 29.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun QaisTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = QaisColorScheme,
            typography = QaisTypography,
            content = content
        )
    }
}
