package com.example.spendwise.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = SpendWiseGreen,
    onPrimary = Color.White,
    secondary = SpendWiseNavy,
    onSecondary = Color.White,
    tertiary = SpendWiseGold,
    onTertiary = Color.White,
    background = SpendWiseBackground,
    onBackground = Color(0xFF18201D),
    surface = SpendWiseSurface,
    onSurface = Color(0xFF18201D),
    surfaceVariant = Color(0xFFE4ECE7),
    onSurfaceVariant = Color(0xFF44534D),
    error = SpendWiseExpense,
)

private val DarkColorScheme = darkColorScheme(
    primary = SpendWiseGreenDark,
    onPrimary = Color(0xFF00382B),
    secondary = SpendWiseNavyDark,
    onSecondary = Color(0xFF101A33),
    tertiary = SpendWiseGoldDark,
    onTertiary = Color(0xFF3D2500),
    background = SpendWiseBackgroundDark,
    onBackground = Color(0xFFE0E7E2),
    surface = SpendWiseSurfaceDark,
    onSurface = Color(0xFFE0E7E2),
    surfaceVariant = Color(0xFF3D4944),
    onSurfaceVariant = Color(0xFFC3CEC8),
    error = Color(0xFFFFB4AB),
)

@Composable
fun SpendWiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SpendWiseTypography,
        shapes = SpendWiseShapes,
        content = content,
    )
}
