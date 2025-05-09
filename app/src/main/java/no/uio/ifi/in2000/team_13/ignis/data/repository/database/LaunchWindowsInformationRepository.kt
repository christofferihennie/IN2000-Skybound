package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import kotlinx.datetime.LocalTime
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LaunchWindowInformationDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.LaunchWindowInformationTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LaunchWindowsInformationRepository @Inject constructor(
    private val launchWindowInformationDao: LaunchWindowInformationDao,
) {
    /**
     * Retrieves the maximum rocket height from the database, or 10_000 meters if not set.
     *
     * @return The maximum rocket height in meters.
     */
    suspend fun getMaxRocketHeight(): Int {
        val maxHeight = launchWindowInformationDao.getMaxRocketHeight()
        return maxHeight ?: 10_000
    }

    /**
     * Updates the maximum rocket height in the database.
     *
     * @param maxRocketHeight The new maximum rocket height in meters.
     */
    suspend fun updateMaxRocketHeight(maxRocketHeight: Int) =
        launchWindowInformationDao.updateMaxRocketHeight(maxRocketHeight)

    /**
     * Retrieves the launch window from and to times from the database.
     *
     * @return A pair of integers representing the launch window from and to times.
     */
    suspend fun getLaunchWindowTimeRange(): Pair<LocalTime, LocalTime> {
        val launchWindow: LaunchWindowInformationTime? =
            launchWindowInformationDao.getLaunchWindow()
        // If there are none in the database, insert default values
        if (launchWindow == null) {
            launchWindowInformationDao.setFromTime(0)
            launchWindowInformationDao.setToTime(2359)
        }

        // Convert the launch window from and to times to LocalTime
        val fromTime =
            LocalTime(
                launchWindow?.launchWindowFromTime?.div(100) ?: 0,
                launchWindow?.launchWindowFromTime?.rem(100) ?: 0
            )
        val toTime =
            LocalTime(
                launchWindow?.launchWindowToTime?.div(100) ?: 0,
                launchWindow?.launchWindowToTime?.rem(100) ?: 0
            )

        return Pair<LocalTime, LocalTime>(fromTime, toTime)
    }

    /**
     * Update the launch window from time in the database.
     *
     * @param fromTime [LocalTime] The new launch window from time.
     */
    suspend fun setFromTime(fromTime: LocalTime) {
        val fromTimeInt = fromTime.hour * 100 + fromTime.minute
        launchWindowInformationDao.setFromTime(fromTimeInt)
    }

    /**
     * Update the launch window to time in the database.
     *
     * @param toTime [LocalTime] The new launch window to time.
     */
    suspend fun setToTime(toTime: LocalTime) {
        val toTimeInt = toTime.hour * 100 + toTime.minute
        launchWindowInformationDao.setToTime(toTimeInt)
    }
}
