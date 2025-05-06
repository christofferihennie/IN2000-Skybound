import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class IsobaricGribForecast(
    val coordinates: Map<String, Double>,
    val time: Instant,
    val units: Map<String, String>,
    val forecast: List<IsobaricGribForecastData>
)

@Serializable
data class IsobaricGribForecastData(
    val height: Int,
    val temperature: Double?,
    val windDirection: Double?,
    val windSpeed: Double?,
    val shearWind: Double?,
)

@Serializable
data class IsobaricGribForecastTwoPairs(
    val isobaricGribForecastFirst: IsobaricGribForecast?,
    val isobaricGribForecastSecond: IsobaricGribForecast?,
)

