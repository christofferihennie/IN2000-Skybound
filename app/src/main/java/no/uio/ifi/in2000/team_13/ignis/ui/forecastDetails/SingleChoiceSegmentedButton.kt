package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Multi choice button for Ground, Air and switching between grib files.
@Composable
fun SingleChoiceSegmentedButton(
    selectedIndex: Int,
    onIndexChange: (Int) -> Unit,
    options: List<String>,
    widthScale: Dp,
    optionsEnables: List<Boolean> = options.map { true },
) {
    val cornerRadius = 12.dp
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .height(50.dp)
            .width(widthScale)
    ) {
        options.forEachIndexed { index, label ->
            val shape = when {
                options.size == 1 -> RoundedCornerShape(cornerRadius)

                index == 0 -> RoundedCornerShape(
                    topStart = cornerRadius,
                    bottomStart = cornerRadius
                )

                index == options.lastIndex -> RoundedCornerShape(
                    topEnd = cornerRadius,
                    bottomEnd = cornerRadius
                )

                else -> RoundedCornerShape(0.dp)
            }
            SegmentedButton(
                shape = shape,
                onClick = { onIndexChange(index) },
                selected = index == selectedIndex,
                label = {
                    Text(label, fontWeight = MaterialTheme.typography.labelLarge.fontWeight)
                },
                icon = {},
                enabled = optionsEnables[index],
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.primary,
                    disabledInactiveContentColor = MaterialTheme.colorScheme.outlineVariant,
                    disabledInactiveContainerColor = MaterialTheme.colorScheme.surfaceDim
                )
            )
        }
    }
}