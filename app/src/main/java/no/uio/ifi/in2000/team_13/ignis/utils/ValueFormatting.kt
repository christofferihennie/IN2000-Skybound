package no.uio.ifi.in2000.team_13.ignis.utils

import java.util.Locale


fun justTwoDecimals(data: Double): String {
    val locale = Locale.getDefault()
    return String.format(locale, "%.2f", data)
}