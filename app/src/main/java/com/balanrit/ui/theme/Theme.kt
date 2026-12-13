package com.balanrit.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val Sage = Color(0xFF6F8F6B)
val SageDeep = Color(0xFF4E6B4B)
val Cream = Color(0xFFFBFAF6)
val Ink = Color(0xFF24261F)
val Warm = Color(0xFFE3B476)

private val LightColors = lightColorScheme(
    primary = SageDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EFE2),
    onPrimaryContainer = Color(0xFF2C4029),
    secondary = Color(0xFF8A6A3D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBF0E1),
    onSecondaryContainer = Color(0xFF5C4520),
    tertiary = Sage,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1F0E9),
    onSurfaceVariant = Color(0xFF6E7367),
    outline = Color(0xFFDDE1D6),
    outlineVariant = Color(0xFFEDEAE1),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C8A0),
    onPrimary = Color(0xFF1F321D),
    primaryContainer = Color(0xFF33472F),
    onPrimaryContainer = Color(0xFFD9EAD1),
    secondary = Color(0xFFE3B476),
    onSecondary = Color(0xFF3F2E12),
    secondaryContainer = Color(0xFF4A3A1F),
    onSecondaryContainer = Color(0xFFF6E2C3),
    background = Color(0xFF121511),
    onBackground = Color(0xFFE6EADF),
    surface = Color(0xFF1A1E19),
    onSurface = Color(0xFFE6EADF),
    surfaceVariant = Color(0xFF252B23),
    onSurfaceVariant = Color(0xFFB4BAAD),
    outline = Color(0xFF3C4339),
    outlineVariant = Color(0xFF2A3028),
    error = Color(0xFFF2B8B5)
)

private val BalanRitTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
)

/** [themePref]: 0 = system, 1 = light, 2 = dark. */
@Composable
fun BalanRitTheme(themePref: Int = 0, content: @Composable () -> Unit) {
    val dark = when (themePref) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = BalanRitTypography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content
        )
    }
}
