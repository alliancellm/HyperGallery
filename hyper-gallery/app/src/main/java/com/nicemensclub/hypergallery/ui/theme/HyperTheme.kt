package com.nicemensclub.hypergallery.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nicemensclub.hypergallery.data.AccentColor
import com.nicemensclub.hypergallery.data.ThemeMode

private data class AccentTokens(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightTertiary: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkTertiary: Color,
)

private val OceanTealTokens = AccentTokens(
    lightPrimary = Color(0xFF0D6E68),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFD2F0EC),
    lightOnPrimaryContainer = Color(0xFF063B38),
    lightSecondary = Color(0xFF3E6360),
    lightTertiary = Color(0xFF475D7A),
    darkPrimary = Color(0xFF56CFC6),
    darkOnPrimary = Color(0xFF003734),
    darkPrimaryContainer = Color(0xFF0D4E4A),
    darkOnPrimaryContainer = Color(0xFFC2F3EE),
    darkSecondary = Color(0xFFA9CCC9),
    darkTertiary = Color(0xFFB1C8E8),
)

private val CobaltTokens = AccentTokens(
    lightPrimary = Color(0xFF1D58B8),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFD8E5FF),
    lightOnPrimaryContainer = Color(0xFF0A2A66),
    lightSecondary = Color(0xFF4F5E7A),
    lightTertiary = Color(0xFF2B6B73),
    darkPrimary = Color(0xFF82B1FF),
    darkOnPrimary = Color(0xFF002C6C),
    darkPrimaryContainer = Color(0xFF173D7D),
    darkOnPrimaryContainer = Color(0xFFD8E5FF),
    darkSecondary = Color(0xFFB8C6E0),
    darkTertiary = Color(0xFF8FD0D8),
)

private val ForestTokens = AccentTokens(
    lightPrimary = Color(0xFF266C3B),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFD2EED8),
    lightOnPrimaryContainer = Color(0xFF0A381A),
    lightSecondary = Color(0xFF4E6353),
    lightTertiary = Color(0xFF39656B),
    darkPrimary = Color(0xFF7FD699),
    darkOnPrimary = Color(0xFF003919),
    darkPrimaryContainer = Color(0xFF16522B),
    darkOnPrimaryContainer = Color(0xFFD2EED8),
    darkSecondary = Color(0xFFB5CCBA),
    darkTertiary = Color(0xFFA1CDD4),
)

private val TerracottaTokens = AccentTokens(
    lightPrimary = Color(0xFFB84E14),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFFFDFCE),
    lightOnPrimaryContainer = Color(0xFF441800),
    lightSecondary = Color(0xFF745848),
    lightTertiary = Color(0xFF636034),
    darkPrimary = Color(0xFFFFA576),
    darkOnPrimary = Color(0xFF4F1D00),
    darkPrimaryContainer = Color(0xFF7E3409),
    darkOnPrimaryContainer = Color(0xFFFFDFCE),
    darkSecondary = Color(0xFFE0BFA9),
    darkTertiary = Color(0xFFCDC994),
)

private val CrimsonTokens = AccentTokens(
    lightPrimary = Color(0xFFB01E56),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFFFD9E3),
    lightOnPrimaryContainer = Color(0xFF42001B),
    lightSecondary = Color(0xFF74565F),
    lightTertiary = Color(0xFF7B5735),
    darkPrimary = Color(0xFFFF8DB3),
    darkOnPrimary = Color(0xFF560024),
    darkPrimaryContainer = Color(0xFF80103D),
    darkOnPrimaryContainer = Color(0xFFFFD9E3),
    darkSecondary = Color(0xFFE2BDC7),
    darkTertiary = Color(0xFFECBE94),
)

private fun createEditorialLightPalette(tokens: AccentTokens) = lightColorScheme(
    primary = tokens.lightPrimary,
    onPrimary = tokens.lightOnPrimary,
    primaryContainer = tokens.lightPrimaryContainer,
    onPrimaryContainer = tokens.lightOnPrimaryContainer,
    secondary = tokens.lightSecondary,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E4DC),
    onSecondaryContainer = Color(0xFF202226),
    tertiary = tokens.lightTertiary,
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F6F2),
    surface = Color(0xFFF7F6F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F0EA),
    surfaceContainer = Color(0xFFECEAE3),
    surfaceContainerHigh = Color(0xFFE5E2DA),
    surfaceContainerHighest = Color(0xFFDDDAD0),
    surfaceVariant = Color(0xFFE8E5DD),
    onSurface = Color(0xFF18191B),
    onSurfaceVariant = Color(0xFF565961),
    outline = Color(0xFF787B82),
    outlineVariant = Color(0xFFD6D3C9),
)

private fun createDarkroomPalette(tokens: AccentTokens, amoled: Boolean) = darkColorScheme(
    primary = tokens.darkPrimary,
    onPrimary = tokens.darkOnPrimary,
    primaryContainer = tokens.darkPrimaryContainer,
    onPrimaryContainer = tokens.darkOnPrimaryContainer,
    secondary = tokens.darkSecondary,
    onSecondary = Color(0xFF181C20),
    secondaryContainer = if (amoled) Color(0xFF141618) else Color(0xFF22262C),
    onSecondaryContainer = Color(0xFFE4E7EC),
    tertiary = tokens.darkTertiary,
    onTertiary = Color(0xFF181C20),
    background = if (amoled) Color.Black else Color(0xFF111315),
    surface = if (amoled) Color.Black else Color(0xFF111315),
    surfaceContainerLowest = if (amoled) Color.Black else Color(0xFF0C0D0F),
    surfaceContainerLow = if (amoled) Color(0xFF08090A) else Color(0xFF16191C),
    surfaceContainer = if (amoled) Color(0xFF0E1012) else Color(0xFF1B1F23),
    surfaceContainerHigh = if (amoled) Color(0xFF15181C) else Color(0xFF23282E),
    surfaceContainerHighest = if (amoled) Color(0xFF1E2228) else Color(0xFF2C323A),
    surfaceVariant = if (amoled) Color(0xFF15181C) else Color(0xFF22272D),
    onSurface = Color(0xFFF1F3F5),
    onSurfaceVariant = Color(0xFFA0A8B3),
    outline = Color(0xFF58606B),
    outlineVariant = if (amoled) Color(0xFF23272D) else Color(0xFF2D333B),
)

private fun createMonochromeLightPalette() = lightColorScheme(
    primary = Color(0xFF18191B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5E0),
    onPrimaryContainer = Color(0xFF111214),
    secondary = Color(0xFF3F4247),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFECEBE6),
    onSecondaryContainer = Color(0xFF18191B),
    tertiary = Color(0xFF6B7078),
    onTertiary = Color.White,
    background = Color(0xFFF7F6F2),
    surface = Color(0xFFF7F6F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F0EA),
    surfaceContainer = Color(0xFFECEAE3),
    surfaceContainerHigh = Color(0xFFE4E2DA),
    surfaceContainerHighest = Color(0xFFDBD8CF),
    surfaceVariant = Color(0xFFE8E6DF),
    onSurface = Color(0xFF141517),
    onSurfaceVariant = Color(0xFF545860),
    outline = Color(0xFF7B7F87),
    outlineVariant = Color(0xFFD7D4CB),
)

private fun createMonochromeDarkPalette(amoled: Boolean) = darkColorScheme(
    primary = Color(0xFFF2F4F7),
    onPrimary = Color(0xFF111315),
    primaryContainer = Color(0xFF272B30),
    onPrimaryContainer = Color(0xFFF8F9FA),
    secondary = Color(0xFFC9CFD8),
    onSecondary = Color(0xFF181B1F),
    secondaryContainer = if (amoled) Color(0xFF141618) else Color(0xFF20242A),
    onSecondaryContainer = Color(0xFFE5E7EB),
    tertiary = Color(0xFF9AA1AC),
    onTertiary = Color(0xFF111315),
    background = if (amoled) Color.Black else Color(0xFF101214),
    surface = if (amoled) Color.Black else Color(0xFF101214),
    surfaceContainerLowest = if (amoled) Color.Black else Color(0xFF0B0C0E),
    surfaceContainerLow = if (amoled) Color(0xFF08090A) else Color(0xFF15181C),
    surfaceContainer = if (amoled) Color(0xFF0E1012) else Color(0xFF1A1E23),
    surfaceContainerHigh = if (amoled) Color(0xFF16191D) else Color(0xFF23282F),
    surfaceContainerHighest = if (amoled) Color(0xFF1E2228) else Color(0xFF2C323B),
    surfaceVariant = if (amoled) Color(0xFF15181C) else Color(0xFF21262D),
    onSurface = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF9EA5B0),
    outline = Color(0xFF565E68),
    outlineVariant = Color(0xFF2B3139),
)

private val HyperTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
    ),
)

private val HyperShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun HyperTheme(
    accentColor: AccentColor = AccentColor.OCEAN_TEAL,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    amoledBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colors = if (accentColor == AccentColor.MONOCHROME) {
        if (isDark) createMonochromeDarkPalette(amoledBlack) else createMonochromeLightPalette()
    } else if (accentColor == AccentColor.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dynamicScheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (isDark && amoledBlack) {
            dynamicScheme.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF08090A),
                surfaceContainer = Color(0xFF0E1012),
                surfaceContainerHigh = Color(0xFF15181C),
                surfaceVariant = Color(0xFF15181C),
            )
        } else dynamicScheme
    } else {
        val tokens = when (accentColor) {
            AccentColor.OCEAN_TEAL, AccentColor.MATERIAL_YOU, AccentColor.MONOCHROME -> OceanTealTokens
            AccentColor.COBALT -> CobaltTokens
            AccentColor.FOREST -> ForestTokens
            AccentColor.TERRACOTTA -> TerracottaTokens
            AccentColor.CRIMSON -> CrimsonTokens
        }
        if (isDark) createDarkroomPalette(tokens, amoledBlack) else createEditorialLightPalette(tokens)
    }

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = HyperTypography,
        shapes = HyperShapes,
        content = content,
    )
}
