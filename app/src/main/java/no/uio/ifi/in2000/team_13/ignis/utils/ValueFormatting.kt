package no.uio.ifi.in2000.team_13.ignis.utils

import java.util.Locale


fun justTwoDecimals(data: Double): String {

    val locale = Locale.getDefault()
    return String.format(locale, "%.2f", data)
}

fun justTwoDecimalsRoundTo100(data: Int): String {
    val roundedHundreds = kotlin.math.ceil(data / 100.0) * 100.0

    val locale = Locale.getDefault()
    return String.format(locale, "%.0f", roundedHundreds)
}


