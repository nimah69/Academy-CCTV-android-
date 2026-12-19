package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

private val Forest = Color(0xFF123C3A)
private val ForestDeep = Color(0xFF0B2928)
private val Teal = Color(0xFF168C83)
private val Mint = Color(0xFF9AD8C8)
private val Paper = Color(0xFFF5F7F4)
private val White = Color(0xFFFFFFFF)
private val Ink = Color(0xFF172321)
private val MutedInk = Color(0xFF65736F)
private val Line = Color(0xFFDCE4DF)
private val DarkBackground = Color(0xFF101A19)
private val DarkSurface = Color(0xFF192624)
private val DarkElevated = Color(0xFF22332F)
private val DarkText = Color(0xFFE7F0EC)
private val DarkMuted = Color(0xFFAFBFBA)

private val AcademyLightColors = lightColorScheme(
    primary = Forest,
    onPrimary = White,
    primaryContainer = Color(0xFFDDECE6),
    onPrimaryContainer = Color(0xFF123C3A),
    secondary = Teal,
    onSecondary = White,
    secondaryContainer = Color(0xFFD7F0E9),
    onSecondaryContainer = Color(0xFF124C45),
    tertiary = Color(0xFFB36B32),
    onTertiary = White,
    tertiaryContainer = Color(0xFFF7E5D4),
    onTertiaryContainer = Color(0xFF663711),
    error = Color(0xFFB3261E),
    onError = White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Paper,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEBF0EC),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFF879690),
    outlineVariant = Line
)

private val AcademyDarkColors = darkColorScheme(
    primary = Color(0xFF9AD8C8),
    onPrimary = Color(0xFF073B35),
    primaryContainer = Color(0xFF1E5149),
    onPrimaryContainer = Color(0xFFD2F1E8),
    secondary = Color(0xFF80CFC0),
    onSecondary = Color(0xFF073B35),
    secondaryContainer = Color(0xFF234A44),
    onSecondaryContainer = Color(0xFFD2F1E8),
    tertiary = Color(0xFFF0B77F),
    onTertiary = Color(0xFF452B12),
    tertiaryContainer = Color(0xFF5C4028),
    onTertiaryContainer = Color(0xFFFFE2C2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF81918B),
    outlineVariant = Color(0xFF354641)
)

private val AcademyTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 40.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 35.sp, letterSpacing = (-0.25).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 31.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 25.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 29.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 25.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
)

private val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AcademyTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) AcademyDarkColors else AcademyLightColors,
        typography = AcademyTypography,
        shapes = AcademyShapes,
        content = content
    )
}
