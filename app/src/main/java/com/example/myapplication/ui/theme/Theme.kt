package com.example.myapplication.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BotanicalDarkPrimary,
    onPrimary = BotanicalDarkOnPrimary,
    primaryContainer = BotanicalDarkPrimaryContainer,
    onPrimaryContainer = BotanicalDarkOnPrimaryContainer,
    secondary = BotanicalDarkSecondary,
    onSecondary = BotanicalDarkOnSecondary,
    secondaryContainer = BotanicalDarkSecondaryContainer,
    onSecondaryContainer = BotanicalDarkOnSecondaryContainer,
    background = BotanicalDarkBackground,
    onBackground = BotanicalDarkOnBackground,
    surface = BotanicalDarkSurface,
    onSurface = BotanicalDarkOnSurface,
    surfaceVariant = BotanicalDarkSurfaceVariant,
    onSurfaceVariant = BotanicalDarkOnSurfaceVariant,
    outline = BotanicalDarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = BotanicalPrimary,
    onPrimary = BotanicalOnPrimary,
    primaryContainer = BotanicalPrimaryContainer,
    onPrimaryContainer = BotanicalOnPrimaryContainer,
    secondary = BotanicalSecondary,
    onSecondary = BotanicalOnSecondary,
    secondaryContainer = BotanicalSecondaryContainer,
    onSecondaryContainer = BotanicalOnSecondaryContainer,
    tertiary = BotanicalTertiary,
    onTertiary = BotanicalOnTertiary,
    tertiaryContainer = BotanicalTertiaryContainer,
    onTertiaryContainer = BotanicalOnTertiaryContainer,
    background = BotanicalBackground,
    onBackground = BotanicalOnBackground,
    surface = BotanicalSurface,
    onSurface = BotanicalOnSurface,
    surfaceVariant = BotanicalSurfaceVariant,
    onSurfaceVariant = BotanicalOnSurfaceVariant,
    outline = BotanicalOutline
)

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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
