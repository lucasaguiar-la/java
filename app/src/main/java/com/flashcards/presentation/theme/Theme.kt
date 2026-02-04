package com.flashcards.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Esquema de cores para modo claro (padrão do Minna Bank)
 */
private val LightColorScheme = lightColorScheme(
    primary = MinnaBlack,
    onPrimary = MinnaWhite,
    primaryContainer = MinnaGray100,
    onPrimaryContainer = MinnaBlack,
    
    secondary = MinnaYellow,
    onSecondary = MinnaBlack,
    secondaryContainer = MinnaYellowLight,
    onSecondaryContainer = MinnaBlack,
    
    tertiary = MinnaGray700,
    onTertiary = MinnaWhite,
    tertiaryContainer = MinnaGray200,
    onTertiaryContainer = MinnaGray900,
    
    background = MinnaWhite,
    onBackground = MinnaBlack,
    
    surface = MinnaWhite,
    onSurface = MinnaBlack,
    surfaceVariant = MinnaGray100,
    onSurfaceVariant = MinnaGray700,
    
    surfaceTint = MinnaYellow,
    inverseSurface = MinnaBlack,
    inverseOnSurface = MinnaWhite,
    
    error = ErrorRed,
    onError = MinnaWhite,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    
    outline = MinnaGray400,
    outlineVariant = MinnaGray300,
    scrim = OverlayScrim
)

/**
 * Esquema de cores para modo escuro
 */
private val DarkColorScheme = darkColorScheme(
    primary = MinnaWhite,
    onPrimary = MinnaBlack,
    primaryContainer = MinnaGray800,
    onPrimaryContainer = MinnaWhite,
    
    secondary = MinnaYellow,
    onSecondary = MinnaBlack,
    secondaryContainer = Color(0xFFCCB800),
    onSecondaryContainer = MinnaBlack,
    
    tertiary = MinnaGray300,
    onTertiary = MinnaBlack,
    tertiaryContainer = MinnaGray700,
    onTertiaryContainer = MinnaGray100,
    
    background = MinnaBlack,
    onBackground = MinnaWhite,
    
    surface = MinnaGray900,
    onSurface = MinnaWhite,
    surfaceVariant = MinnaGray800,
    onSurfaceVariant = MinnaGray300,
    
    surfaceTint = MinnaYellow,
    inverseSurface = MinnaWhite,
    inverseOnSurface = MinnaBlack,
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    outline = MinnaGray600,
    outlineVariant = MinnaGray700,
    scrim = OverlayScrim
)

/**
 * Tema principal do aplicativo inspirado no Minna Bank
 */
@Composable
fun FlashcardsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MinnaTypography,
        content = content
    )
}
