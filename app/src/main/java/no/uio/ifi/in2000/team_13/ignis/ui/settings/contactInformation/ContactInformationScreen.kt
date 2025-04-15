package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInformationScreen(
    viewModel: ContactInformationViewModel = hiltViewModel(),
    contactInformationDetailsNavigation: (Long) -> Unit
) {
    val contactInformationUiState by viewModel.uiState.collectAsState()
    val contactInformation = contactInformationUiState.contactInformation

    var addingContact by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.getContactInformation()
    }

    if (contactInformationUiState.isLoading) {
        Text("Is loading...")
    } else {
        if (addingContact) {
            AddContactInformation(viewModel) {
                addingContact = false
            }
        } else {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                PullToRefreshBox(
                    onRefresh = { viewModel.getContactInformation() },
                    isRefreshing = contactInformationUiState.isLoading,
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                ) {
                    LazyColumn {
                        items(contactInformation) { contactInformation ->
                            ContactCard(contactInformation, contactInformationDetailsNavigation)
                        }
                    }
                }
                Button({ addingContact = true }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add contact information")
                        Text("Add Contact")
                    }
                }
            }
        }
    }
}