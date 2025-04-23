package no.uio.ifi.in2000.team_13.ignis.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

val blue_100 = Color(0xFF8593FF)
val blue_300 = Color(0xFFDBDFFF)

val green_300 = Color(0xFFDCECD4)
val yellow_300 = Color(0xFFFFFADC)
val red_300 = Color(0xFFFFDCDC)

val background = Color(0xFFF5F5F5)
val white = Color(0xFFFFFFFF)

val light_gray = Color(0xFFEFEFF1)

data class IgnisColorScheme(
    val material3ColorScheme: ColorScheme,
    val safe: Color,
    val warning: Color,
    val danger: Color,
    val white: Color
)