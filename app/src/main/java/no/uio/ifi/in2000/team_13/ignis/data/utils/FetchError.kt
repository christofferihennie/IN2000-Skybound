package no.uio.ifi.in2000.team_13.ignis.data.utils

class FetchError(source: String, code: Int, reason: String) :
    Exception(
        "Failed to fetch data from $source. " +
                "\n\t Response resolved with the http code: $code. " +
                "\n\t Reason: $reason"
    )