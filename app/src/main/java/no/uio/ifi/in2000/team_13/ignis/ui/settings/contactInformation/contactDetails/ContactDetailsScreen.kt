package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation.contactDetails

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation

@Composable
fun ContactDetailsScreen(
    id: Long, viewModel: ContactDetailsViewModel = hiltViewModel(), dismiss: () -> Unit
) {

    LaunchedEffect(viewModel) {
        viewModel.getContactInformation(id)
    }

    val uiState: ContactDetailsViewModel.ContactDetailsUiState by viewModel.uiState.collectAsState()
    Log.d("ContactDetailsScreen", "Contact id: $id")

    when {
        uiState.isLoading -> {
            Column {
                Text("Loading...")
                CircularProgressIndicator()
            }
        }

        uiState.error != null -> {
            Text("Error: ${uiState.error}")
        }

        uiState.contactInformation != null -> {
            ContentDetails(viewModel, dismiss)
        }

        else -> {
            Text("No contact information found")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentDetails(
    viewModel: ContactDetailsViewModel = hiltViewModel(), dismiss: () -> Unit
) {
    val uiState: ContactDetailsViewModel.ContactDetailsUiState =
        viewModel.uiState.collectAsState().value
    val contactInformation: ContactInformation? = uiState.contactInformation
    var name by remember { mutableStateOf(contactInformation?.name) }
    var phone by remember { mutableStateOf(contactInformation?.phone) }
    var email by remember { mutableStateOf(contactInformation?.email) }


    val scope = rememberCoroutineScope()
    val snackbarHostState = LocalSnackbarHostState.current
    val phoneCallPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Calling permission granted",
                    actionLabel = "OK"
                )
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Calling permission not granted",
                    actionLabel = "OK"
                )
            }
        }
    }

    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 64.dp, start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name.toString(),
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    placeholder = { Text("Enter your name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email.toString(),
                    onValueChange = { email = it },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email, imeAction = ImeAction.Done
                    ),
                    label = { Text("Email") },
                    placeholder = { Text("Enter your email") },
                    modifier = Modifier.fillMaxWidth()

                )
                OutlinedTextField(
                    value = phone.toString(),
                    onValueChange = { phone = it },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done
                    ),
                    label = { Text("Phone") },
                    placeholder = { Text("Enter your phone number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button({
                    when {
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CALL_PHONE
                        ) == PackageManager.PERMISSION_GRANTED -> {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = "tel:${phone}".toUri()
                            context.startActivity(intent)
                        }

                        else -> {
                            phoneCallPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                        }
                    }
                }) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Phone")
                        Text("Call $phone")
                    }
                }
                Button({
                    try {
                        val intent = Intent(Intent.ACTION_SENDTO)
                        intent.data = "mailto:${email}".toUri()
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Log.e("ContactDetailsScreen", e.message.toString())
                    }
                }) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Mail, contentDescription = "Email")
                        Text("Mail $email")
                    }
                }

            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = {
                if (!(name.isNullOrEmpty() && email.isNullOrEmpty() && phone.isNullOrEmpty())) {
                    viewModel.updateContactInformation(
                        name.toString(),
                        email.toString(),
                        phone.toString(),
                        dismiss
                    )
                }
            }) {
                Text("Save Contact")
            }
            OutlinedButton(
                {
                    viewModel.deleteContactInformation(contactInformation, dismiss)
                },
                colors = ButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                    containerColor = ButtonDefaults.outlinedButtonColors().containerColor,
                    disabledContainerColor = ButtonDefaults.outlinedButtonColors().disabledContainerColor,
                    disabledContentColor = ButtonDefaults.outlinedButtonColors().disabledContentColor,
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text("Delete")
                }
            }
        }
    }
}
