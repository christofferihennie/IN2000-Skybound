package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.Embedded
import androidx.room.Relation

data class FavoritesWithLocation(
    @Embedded val location: Location,
    @Relation(
        parentColumn = "id",
        entityColumn = "locationId",
    )
    val favorites: List<Favorites>
)