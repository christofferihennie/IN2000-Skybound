package no.uio.ifi.in2000.team_13.ignis.data.repository.heightSharedPreference

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for managing the user's height using shared preferences.
 * Provides methods to save and retrieve the height value.
 *
 * @property context Application context used to access shared preferences.
 */
class HeightSharedPreferenceRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Saves the user's height in shared preferences.
     *
     * @param height The height value to save.
     */
    fun saveHeight(height: Int) {
        val sharedPreferences = context.getSharedPreferences("height", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putInt("height", height)
            apply()
        }
    }

    /**
     * Retrieves the user's height from shared preferences.
     *
     * @return The saved height value, or 0 if not set.
     */
    fun getHeight(): Int {
        val sharedPreferences = context.getSharedPreferences("height", Context.MODE_PRIVATE)
        return sharedPreferences.getInt("height", 0)
    }
}
