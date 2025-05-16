package no.uio.ifi.in2000.team_13.ignis.utils


import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowCard
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption

fun sortOptions(
    list: List<LaunchWindowCard>,
    by: SortOption
): List<LaunchWindowCard> = when (by) {
    SortOption.DATE -> list.sortedBy { it.launchWindow.fromTime }
    SortOption.TEMPERATURE_DESC -> list.sortedByDescending { it.launchWindow.data.temperature }
    SortOption.TEMPERATURE_ASC -> list.sortedBy { it.launchWindow.data.temperature }
    SortOption.PRECIPITATION -> list.sortedBy { it.launchWindow.data.precipitationAmount }
    SortOption.WIND_STRENGTH -> list.sortedBy { it.launchWindow.data.windStrength }
    SortOption.WIND_GUST -> list.sortedBy { it.launchWindow.data.windGustStrength }
    SortOption.HUMIDITY -> list.sortedBy { it.launchWindow.data.humidity }
}
