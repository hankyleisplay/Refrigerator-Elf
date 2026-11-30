package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftTealContainer,
    onPrimaryContainer = Color(0xFF094843),
    secondary = TerracottaAccent,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = Color(0xFF6E2C1B),
    tertiary = FreezerBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF075985),
    background = WarmCreamBg,
    onBackground = Color(0xFF1C2526),
    surface = WarmCardWhite,
    onSurface = Color(0xFF1C2526),
    surfaceVariant = WarmSurfaceSubtle,
    onSurfaceVariant = Color(0xFF536267),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE6E4DF),
    error = ExpiredRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E8),
    onErrorContainer = Color(0xFF9F1239)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealGlowDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF114B46),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFF4A28C),
    onSecondary = Color(0xFF471B0E),
    secondaryContainer = Color(0xFF5C2B1E),
    onSecondaryContainer = Color(0xFFFDECE7),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0E4166),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = DarkSlateBg,
    onBackground = Color(0xFFE6F0F2),
    surface = DarkSlateCard,
    onSurface = Color(0xFFE6F0F2),
    surfaceVariant = DarkSlateSubtle,
    onSurfaceVariant = Color(0xFF9FB2B8),
    outline = Color(0xFF3B4F57),
    outlineVariant = Color(0xFF283A42),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF581322),
    onErrorContainer = Color(0xFFFECDD3)
)

object FridgeTheme {
    val colors: FridgeExtendedColors
        @Composable
        get() = LocalFridgeColors.current
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkFridgeExtendedColors else LightFridgeExtendedColors

    CompositionLocalProvider(LocalFridgeColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
