package no.uio.ifi.in2000.team_13.ignis.data.repository.heightSharedPreference

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class HeightSharedPreferenceRepository @Inject constructor(@ApplicationContext private val context: Context) {
    fun saveHeight(height: Int) {
        val sharedPreferences = context.getSharedPreferences("height", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putInt("height", height)
            apply()
        }
    }

    fun getHeight(): Int {
        val sharedPreferences = context.getSharedPreferences("height", Context.MODE_PRIVATE)
        return sharedPreferences.getInt("height", 0)
    }
}