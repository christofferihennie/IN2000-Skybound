package no.uio.ifi.in2000.team_13.ignis.ui.components

enum class SortOption(val displayName: String) {
    DATE("date"),
    TEMPERATURE_ASC("Temperature ↑"),
    TEMPERATURE_DESC("Temperature ↓"),
    PRECIPITATION("Precipitation"),
    WIND_STRENGTH("Wind Strength"),
    WIND_GUST("Wind Gust"),
    HUMIDITY("Humidity");

    override fun toString(): String = displayName
}
