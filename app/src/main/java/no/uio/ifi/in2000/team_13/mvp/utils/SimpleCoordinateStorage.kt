package no.uio.ifi.in2000.team_13.ignis.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SimpleCoordinateStorage @Inject constructor(@ApplicationContext private val context: Context) {
    fun saveCoordinates(lat: Double, lon: Double) {
        val sharedPreferences = context.getSharedPreferences("coordinates", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("lat", lat.toString())
            putString("lon", lon.toString())
            apply()
        }
    }

    fun getCoordinates(): Pair<Double, Double> {
        val sharedPreferences = context.getSharedPreferences("coordinates", Context.MODE_PRIVATE)
        val lat = sharedPreferences.getString("lat", "0.0")?.toDouble() ?: 0.0
        val lon = sharedPreferences.getString("lon", "0.0")?.toDouble() ?: 0.0
        return Pair(lat, lon)
    }
}