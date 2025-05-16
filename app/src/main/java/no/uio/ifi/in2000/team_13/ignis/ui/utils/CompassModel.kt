package no.uio.ifi.in2000.team_13.ignis.ui.utils

data class CompassModel(
    val name: String,
    val range: ClosedFloatingPointRange<Float>
)

private val compassSectors = listOf(
    CompassModel("N", 337.5f..360f),
    CompassModel("N", 0f..22.5f),
    CompassModel("NE", 22.5f..67.5f),
    CompassModel("E", 67.5f..112.5f),
    CompassModel("SE", 112.5f..157.5f),
    CompassModel("S", 157.5f..202.5f),
    CompassModel("SW", 202.5f..247.5f),
    CompassModel("W", 247.5f..292.5f),
    CompassModel("NW", 292.5f..337.5f)
)

/**
 * Returns the compass bearing (e.g., N, NE, E) as a string for a given degree value.
 *
 * @param degree The degree to convert to a compass bearing. Can be any double value.
 * @return The compass direction name corresponding to the degree.
 */
fun getCompassBearing(degree: Double): String {
    val normalizeValue = (((degree % 360f) + 360f) % 360f).toFloat()

    val findCorrectDegree =
        compassSectors.first { normalizeValue in it.range }

    return findCorrectDegree.name
}