package no.uio.ifi.in2000.team_13.ignis.data.utils

class NoNetworkError(source: String, errorMessage: String) : Exception(
    "Failed to fetch data from $source No network connection available.\nReason: $errorMessage"
)