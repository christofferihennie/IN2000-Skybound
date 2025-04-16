package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInformationScreen(
    viewModel: ContactInformationViewModel = hiltViewModel(),
    contactInformationDetailsNavigation: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val contacts = uiState.contactInformation
    var isAddingContact by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.getContactInformation()
    }


    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            isAddingContact -> AddContactInformation(viewModel) { isAddingContact = false }

            else -> Column(
                modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween
            ) {
                PullToRefreshBox(
                    onRefresh = { viewModel.getContactInformation() },
                    isRefreshing = uiState.isLoading,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when {
                        uiState.isLoading -> Box(
                            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }

                        contacts.isEmpty() -> Box(
                            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No contacts available.\nAdd a contact to get started.",
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(contacts) { contact ->
                                ContactCard(contact, contactInformationDetailsNavigation)
                            }
                        }
                    }
                }

                Button(
                    onClick = { isAddingContact = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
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
