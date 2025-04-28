package no.uio.ifi.in2000.team_13.ignis.service

import androidx.room.TypeConverter
import kotlinx.datetime.Instant

class DatabaseTypeConverters {
    @TypeConverter
    fun fromInstantToLong(value: Instant): Long =
        value.toEpochMilliseconds()

    @TypeConverter
    fun fromLongToInstant(value: Long): Instant =
        Instant.fromEpochMilliseconds(value)
}