package com.arrowpulse.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.arrowpulse.game.R

val AppFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold)
)

object AppColors {
    val BgLight        = Color(0xFFF6F7FB)
    val BgCard         = Color(0xFFFFFFFF)
    val BgCardSoft     = Color(0xFFF1F4FA)
    val BorderSoft     = Color(0xFFE2E8F0)
    val DotGrid        = Color(0xFFCBD5E1)

    val IndigoAccent   = Color(0xFF4F46E5)
    val SkyAccent      = Color(0xFF0EA5E9)
    val EmeraldSuccess = Color(0xFF10B981)
    val AmberHint      = Color(0xFFF59E0B)
    val CoralError     = Color(0xFFEF4444)
    val VioletAccent   = Color(0xFF8B5CF6)

    val TextPrimary    = Color(0xFF0F172A)
    val TextSecondary  = Color(0xFF64748B)

    val ArrowPalette = listOf(
        Color(0xFF4F46E5),
        Color(0xFF0EA5E9),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFFF43F5E),
        Color(0xFF8B5CF6),
        Color(0xFF06B6D4)
    )
}

private val LightGameScheme = lightColorScheme(
    primary      = AppColors.IndigoAccent,
    secondary    = AppColors.EmeraldSuccess,
    tertiary     = AppColors.AmberHint,
    background   = AppColors.BgLight,
    surface      = AppColors.BgCard,
    onPrimary    = Color.White,
    onBackground = AppColors.TextPrimary,
    onSurface    = AppColors.TextPrimary,
    error        = AppColors.CoralError
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = AppFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
)

@Composable
fun ArrowPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightGameScheme,
        typography = AppTypography,
        content = content
    )
}