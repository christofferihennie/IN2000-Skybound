package no.uio.ifi.in2000.team_13.ignis.ui.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowRightAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team_13.ignis.utils.getCompassBearing


@Composable
fun WindIcon(modifier: Modifier = Modifier, degrees: Float, dpSize: TextUnit) {
    Column(
        modifier = Modifier
            .wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Text(
            text = getCompassBearing(degrees),
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 12.sp,
                // remove default padding between text and Icon
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
        Icon(
            imageVector = Icons.Filled.ArrowRightAlt,
            contentDescription = "Wind icon",
            modifier = Modifier
                .size(dpSize.value.dp + 12.dp)
                // built in icon needs to be adjusted by -90f and point to the direction the wind
                // is going
                .rotate(degrees + 90f)
        )
    }
}




