package no.uio.ifi.in2000.team_13.ignis.service

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.datetime.Instant
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import javax.inject.Inject

/**
 * Service for managing storage of GRIB files in the application cache directory.
 * Provides functionality to create and delete temporary GRIB files.
 *
 * @property context The application context used to access the cache directory
 */
class GribFilesStorage @Inject constructor(@ApplicationContext private val context: Context) {

    /**
     * Creates a temporary GRIB file from an input stream.
     *
     * @param data The input stream containing the GRIB file data
     * @param updated The timestamp when the GRIB data was last updated
     * @param time The time instant associated with the GRIB forecast
     * @return A File object representing the created temporary file
     * @throws Exception If an error occurs during file creation or I/O operations
     */
    fun makeTempFile(data: InputStream, updated: Instant, time: Instant): File {
        return try {
            val fileName =
                "isobaricGrib_${updated.toEpochMilliseconds()}_${time.toEpochMilliseconds()}"

            val gribFile = File.createTempFile(fileName, ".grib2", context.cacheDir)

            FileOutputStream(gribFile).use { outputStream ->
                data.copyTo(outputStream)
            }

            gribFile
        } catch (e: Exception) {
            Log.e("IsobaricGribForecastDataSource", e.message.toString())
            throw Exception(e)
        }
    }

    /**
     * Deletes a temporary GRIB file from the filesystem.
     *
     * @param filePath The path to the temporary file to be deleted
     */
    fun deleteTempFile(filePath: String) {
        val file = File(filePath)
        if (file.exists()) {
            file.delete()
        }
    }
}
