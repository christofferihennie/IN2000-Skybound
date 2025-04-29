package no.uio.ifi.in2000.team_13.ignis.data.repository.sortRepository



import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast

object SortRepository {
    fun sort(
        list: List<LaunchWindowForecast>,
        by: SortOption
    ): List<LaunchWindowForecast> {
        return when (by) {
            SortOption.DATE -> list.sortedBy { it.fromTime }
            SortOption.TEMPERATURE -> list.sortedByDescending { it.temperature }
            SortOption.PRECIPITATION -> list.sortedByDescending { it.precipitationAmount }
            SortOption.WIND_STRENGTH -> list.sortedByDescending { it.windStrength }
            SortOption.WIND_GUST -> list.sortedByDescending { it.windGustStrength }
            SortOption.HUMIDITY -> list.sortedByDescending { it.humidity }
        }
    }
}
