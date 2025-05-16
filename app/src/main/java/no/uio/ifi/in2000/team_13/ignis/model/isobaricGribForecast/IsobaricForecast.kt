import kotlinx.datetime.Instant

data class IsobaricGribForecast(
    val coordinates: Map<String, Double>,
    val time: Instant,
    val units: Map<String, String>,
    val forecast: List<IsobaricGribForecastData>
)

data class IsobaricGribForecastData(
    val height: Int,
    val temperature: Double?,
    val windDirection: Double?,
    val windSpeed: Double?,
    val shearWind: Double?,
)
