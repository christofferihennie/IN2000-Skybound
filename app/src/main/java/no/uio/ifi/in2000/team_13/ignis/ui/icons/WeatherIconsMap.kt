package no.uio.ifi.in2000.team_13.ignis.ui.icons

import no.uio.ifi.in2000.team_13.ignis.R

object WeatherIconsMap {
    private val iconsMap = mapOf(
        // Started adding icons from weathericons folder starting from the top of folder, have not added polartwilight variants yet
        "clearsky_day" to R.drawable.clearsky_day,
        "clearsky_night" to R.drawable.clearsky_night,
        "cloudy" to R.drawable.cloudy,
        "fair_day" to R.drawable.fair_day,
        "fair_night" to R.drawable.fair_night,
        "fog" to R.drawable.fog,
        "heavyrain" to R.drawable.heavyrain,
        "heavyrainandthunder" to R.drawable.heavyrainandthunder,
        "heavyrainshowers_day" to R.drawable.heavyrainshowers_day,
        // Not added chronologically like the ones above
        "partlycloudy_day" to R.drawable.partlycloudy_day,
        "partlycloudy_night" to R.drawable.partlycloudy_night,
        "heavyrainshowers_night" to R.drawable.heavyrainshowers_night,
        "lightrainshowers_day" to R.drawable.lightrainshowers_day,
    )

    fun getWeatherIcon(name: String): Int {
        return iconsMap[name] ?: R.drawable.clearsky_day
    }
}

