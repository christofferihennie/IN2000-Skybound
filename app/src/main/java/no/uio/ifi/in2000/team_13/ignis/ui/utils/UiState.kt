package no.uio.ifi.in2000.team_13.ignis.ui.utils

data class UiState<T>(
    val data: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
