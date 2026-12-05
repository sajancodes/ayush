package com.ayush.birthdaysurprise.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object RosePalette {
    val BlushCanvasTop = Color(0xFFFFF4F8)
    val BlushCanvasBottom = Color(0xFFFDE2EC)
    val TwilightTop = Color(0xFF281226)
    val TwilightBottom = Color(0xFF471B3B)
    val CreamPaper = Color(0xFFFFFDF9)
    val FrostedSurface = Color(0xD9FFFFFF)
    val BerryPrimary = Color(0xFFBE185D)
    val BerryDeep = Color(0xFF9D174D)
    val CrimsonRose = Color(0xFFE11D48)
    val AntiqueGold = Color(0xFFD4A359)
    val SoftGoldLight = Color(0xFFF6E3B4)
    val InkPrimary = Color(0xFF3B1228)
    val InkMuted = Color(0xFF7A4B63)
    val HairlineRose = Color(0x26BE185D)
    val PastelRose = Color(0xFFF9A8D4)
    val PastelLavender = Color(0xFFC4B5FD)
    val PastelPeach = Color(0xFFFDBA74)
    val PastelMint = Color(0xFF6EE7B7)
}

private val RomanticColorScheme = lightColorScheme(
    primary = RosePalette.BerryPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE7F3),
    onPrimaryContainer = RosePalette.InkPrimary,
    secondary = RosePalette.AntiqueGold,
    onSecondary = Color.White,
    background = RosePalette.BlushCanvasTop,
    onBackground = RosePalette.InkPrimary,
    surface = RosePalette.CreamPaper,
    onSurface = RosePalette.InkPrimary,
    surfaceVariant = Color(0xFFFCEEF4),
    onSurfaceVariant = RosePalette.InkMuted,
    outline = RosePalette.HairlineRose
)

val RomanticTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 27.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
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
fun BirthdaySurpriseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RomanticColorScheme,
        typography = RomanticTypography,
        content = content
    )
}
