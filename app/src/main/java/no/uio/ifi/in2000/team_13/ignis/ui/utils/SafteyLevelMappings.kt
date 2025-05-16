package no.uio.ifi.in2000.team_13.ignis.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyLevel
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

fun getSafetyLevelTitle(safetyLevel: SafetyLevel): String = when (safetyLevel) {
    SafetyLevel.SAFE -> "Ready to Launch"
    SafetyLevel.WARNING -> "Re-evaluate Launch"
    SafetyLevel.DANGER -> "DO NOT LAUNCH"
}

@Composable
fun getSafetyLevelColor(safetyLevel: SafetyLevel): Color = when (safetyLevel) {
    SafetyLevel.SAFE -> IgnisTheme.colors.safe
    SafetyLevel.WARNING -> IgnisTheme.colors.warning
    SafetyLevel.DANGER -> IgnisTheme.colors.danger
}
