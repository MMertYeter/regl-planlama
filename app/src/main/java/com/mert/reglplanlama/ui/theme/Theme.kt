package com.mert.reglplanlama.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = AccentButton,
    onPrimary = CreamBackground,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    secondary = PhaseAdetOncesi,
    tertiary = PhaseYumurtlama
)

// Uygulama mat/sakin bir his hedeflediği için tek (light) tema kullanılır; koyu tema
// istenirse ayrı bir DarkColors seti eklenip isSystemInDarkTheme() ile seçilebilir.
@Composable
fun ReglPlanlamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
