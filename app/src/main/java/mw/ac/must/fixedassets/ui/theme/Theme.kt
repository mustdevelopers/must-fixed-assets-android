package mw.ac.must.fixedassets.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = lightColorScheme(
    primary = AppColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AppColors.PrimarySoft,
    onPrimaryContainer = AppColors.Primary,
    secondary = AppColors.Primary,
    onSecondary = Color.White,
    background = AppColors.Canvas,
    onBackground = AppColors.Ink,
    surface = AppColors.Surface,
    onSurface = AppColors.Ink,
    surfaceVariant = AppColors.Canvas,
    onSurfaceVariant = AppColors.InkSecondary,
    surfaceTint = Color.Transparent,
    outline = AppColors.Border,
    outlineVariant = AppColors.Border,
    error = AppColors.Danger,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = AppColors.Canvas,
)

@Composable
fun FixedAssetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content,
    )
}
