package no.uio.ifi.in2000.team_13.ignis.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext



private val DarkColorScheme = darkColorScheme(
    primary = blue_dark,
)

private val LightColorScheme = lightColorScheme(
    primary = blue_dark,
    primaryContainer = blue_light,
    background = background,
    //Other default colors to override
    surface = white,
    onPrimary = white,
    onSecondary = white,
    secondary = blue_dark,
    //onTertiary = Color.White
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),

)

val LocalIgnisColorScheme = staticCompositionLocalOf<IgnisColorScheme> {
    error("No ExtendedColorScheme provided")
}

object IgnisTheme {
    val colors: IgnisColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalIgnisColorScheme.current
}

@Composable
fun IgnisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val projectColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val ignisColorScheme = IgnisColorScheme(
        material3ColorScheme = projectColorScheme,
        safe = green_sorting,
        warning = yellow_sorting,
        danger = red_sorting,
        white = white
    )

    CompositionLocalProvider(
        LocalIgnisColorScheme provides ignisColorScheme,
    ) {
        MaterialTheme(
            colorScheme = projectColorScheme,
            typography = Typography,
            content = content
        )


    }

}


