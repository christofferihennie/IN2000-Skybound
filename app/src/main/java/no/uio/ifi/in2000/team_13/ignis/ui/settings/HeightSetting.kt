package no.uio.ifi.in2000.team_13.ignis.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly

@Composable
fun HeightSetting(initialHeight: Int?, onHeightChange: (Int) -> Unit) {
    var height: String by remember { mutableStateOf(initialHeight.toString()) }

    var focusManager = LocalFocusManager.current

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Height of rocket", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = height,
            onValueChange = {
                if (it.isEmpty() || (it.isDigitsOnly() && it.length < 9)) {
                    height = it
                    if (it.isNotEmpty()) onHeightChange(it.toInt())
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            label = { Text("Max height of rocket (m)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.padding(2.dp))
        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
fun HeightSettingPreview() {
    HeightSetting(1000) {}
}