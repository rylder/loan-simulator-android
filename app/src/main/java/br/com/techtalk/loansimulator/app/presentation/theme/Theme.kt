package br.com.techtalk.loansimulator.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LoanSimulatorColorScheme = darkColorScheme(
    primary = Coral,
    onPrimary = Wine,
    secondary = Rose,
    onSecondary = Wine,
    background = Wine,
    onBackground = Cream,
    surface = Wine,
    onSurface = Cream,
    surfaceVariant = WineSurfaceHigh,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = Wine,
    surfaceContainerLow = WineSurface,
    surfaceContainer = WineSurface,
    surfaceContainerHigh = WineSurfaceHigh,
    surfaceContainerHighest = WineSurfaceHigh,
    outline = WineOutline,
    error = ErrorRed,
    onError = Wine,
)

@Composable
fun LoanSimulatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LoanSimulatorColorScheme,
        content = content,
    )
}
