package br.com.enois.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme(
    primary = BotecoPrimary,
    onPrimary = BotecoOnPrimary,
    primaryContainer = BotecoPrimaryContainer,
    onPrimaryContainer = BotecoOnPrimaryContainer,
    background = BotecoBackground,
    onBackground = BotecoOnBackground,
    surface = BotecoSurface,
    onSurface = BotecoOnSurface,
    surfaceVariant = BotecoSurfaceVariant,
    onSurfaceVariant = BotecoOnSurfaceVariant,
    outline = BotecoOutline,
    outlineVariant = BotecoOutlineVariant,
    error = BotecoError,
    onError = BotecoOnError,
)

private val DarkColorScheme = darkColorScheme(
    primary = BotecoDarkPrimary,
    onPrimary = BotecoDarkOnPrimary,
    primaryContainer = BotecoDarkPrimaryContainer,
    onPrimaryContainer = BotecoDarkOnPrimaryContainer,
    background = BotecoDarkBackground,
    onBackground = BotecoDarkOnBackground,
    surface = BotecoDarkSurface,
    onSurface = BotecoDarkOnSurface,
    surfaceVariant = BotecoDarkSurfaceVariant,
    onSurfaceVariant = BotecoDarkOnSurfaceVariant,
    outline = BotecoDarkOutline,
    outlineVariant = BotecoDarkOutlineVariant,
    error = BotecoDarkError,
    onError = BotecoDarkOnError,
)

@Composable
fun EnoisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalSpacing provides EnoisSpacing(),
        LocalRadius provides EnoisRadius(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EnoisTypography,
            content = content,
        )
    }
}

object EnoisTheme {
    val spacing: EnoisSpacing
        @Composable get() = LocalSpacing.current
    val radius: EnoisRadius
        @Composable get() = LocalRadius.current
}
