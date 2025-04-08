package no.uio.ifi.in2000.team_13.ignis.utils

fun parseCoordinates(coordinates: String): Pair<Double, Double> {
    val parts = coordinates.split(",")
    if (parts.size != 2) {
        throw IllegalArgumentException("Invalid coordinates format: $coordinates")
    }

    val latitude = parts[0].toDoubleOrNull()
        ?: throw IllegalArgumentException("Invalid latitude value: ${parts[0]}")
    val longitude = parts[1].toDoubleOrNull()
        ?: throw IllegalArgumentException("Invalid longitude value: ${parts[1]}")
    return Pair(latitude, longitude)
}