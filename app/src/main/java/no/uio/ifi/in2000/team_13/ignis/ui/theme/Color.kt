package no.uio.ifi.in2000.team_13.ignis.ui.theme

import androidx.compose.ui.graphics.Color


//primary colors
val blue_dark = Color(0xFF1C4587)
val white = Color(0xFFFFFFFF)
val black = Color(0xFF000000)

//secondary colors
val blue_light = Color(0xFFC7DCFF)
val blue_light_dark_mode = Color(0xFF656D80)

//sorting colors
val green_sorting = Color(0xFFDCECD4)
val yellow_sorting = Color(0xFFFFFADC)
val red_sorting = Color(0xFFFFDCDC)

//background colors
val background = Color(0xFFF5F5F5)
val lightGreyBox = Color(0xFFEEEEEE)

//base colors
val almost_black = Color(0xFF1C1B1F)

//Component colors for cards

val warningIcon = Color(0xFFFFC107)
val favoriteColor = Color(0xFFEECE00)

data class IgnisColorScheme(
    val safe: Color,
    val warning: Color,
    val danger: Color,
    val white: Color,
    val warningIconYellow: Color,
    val favoriteYellow: Color,
    val lightGreyBox: Color
)

