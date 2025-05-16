package no.uio.ifi.in2000.team_13.ignis.service.room

import androidx.room.TypeConverter
import kotlinx.datetime.Instant

/**
 * Type converters for Room database to handle custom types.
 * Provides conversion between [Instant] and [Long] for database storage.
 */
class DatabaseTypeConverters {
    /**
     * Converts an [Instant] to a [Long] representing epoch milliseconds.
     *
     * @param value The [Instant] to convert.
     * @return The epoch milliseconds as [Long].
     */
    @TypeConverter
    fun fromInstantToLong(value: Instant): Long = value.toEpochMilliseconds()

    /**
     * Converts a [Long] representing epoch milliseconds to an [Instant].
     *
     * @param value The epoch milliseconds as [Long].
     * @return The corresponding [Instant].
     */
    @TypeConverter
    fun fromLongToInstant(value: Long): Instant = Instant.fromEpochMilliseconds(value)
}
