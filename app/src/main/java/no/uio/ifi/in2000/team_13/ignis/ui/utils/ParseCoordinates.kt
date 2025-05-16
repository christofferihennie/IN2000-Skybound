package no.uio.ifi.in2000.team_13.ignis.ui.utils

/**
 * Checks if the given latitude and longitude are within the supported bounds.
 *
 * @param latitude Latitude in decimal degrees.
 * @param longitude Longitude in decimal degrees.
 * @return True if the coordinates are within the defined bounds, false otherwise.
 */
fun isCoordinatesBetween(latitude: Double, longitude: Double): Boolean {
    // Boundaries is from the Norwegian Meteorological Institute (https://api.met.no/weatherapi/isobaricgrib/1.0/documentation)
    val minLat = -55.35   // 55.35S
    val maxLat = 64.25    // 64.25N
    val minLon = -1.45    // 1.45W
    val maxLon = 14.51    // 14.51E

    return latitude in minLat..maxLat && longitude in minLon..maxLon
}

/**
 * Parses a coordinate string in the format "latitude,longitude" and returns a Pair of Doubles.
 * Throws IllegalArgumentException if the format is invalid or the coordinates are out of bounds.
 *
 * @param coordinates String in the format "latitude,longitude".
 * @return Pair of latitude and longitude as Doubles.
 * @throws IllegalArgumentException if the input is invalid or out of bounds.
 */
fun parseCoordinates(coordinates: String): Pair<Double, Double> {
    val parts = coordinates.split(",")
    if (parts.size != 2)
        throw IllegalArgumentException("Invalid coordinates format: $coordinates")

    val latitude = parts[0].toDoubleOrNull()
        ?: throw IllegalArgumentException("Invalid latitude value: ${parts[0]}")
    val longitude = parts[1].toDoubleOrNull()
        ?: throw IllegalArgumentException("Invalid longitude value: ${parts[1]}")

    if (!isCoordinatesBetween(latitude, longitude))
        throw IllegalArgumentException("Coordinates are out of bounds: $coordinates")

    return Pair(latitude, longitude)
}
