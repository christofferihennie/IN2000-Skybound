package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation

@Composable
fun ContactCard(contact: ContactInformation, navigateToContact: (Long) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = { navigateToContact(contact.id) }),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Outlined.Person,
                contentDescription = "Contact Icon",
                modifier = Modifier.size(36.dp)
            )
            Column {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(contact.phone, style = MaterialTheme.typography.bodyMedium)
                Text(contact.email, style = MaterialTheme.typography.bodyMedium)
            }

        }
        Icon(
            Icons.Outlined.ChevronRight, contentDescription = "Navigate to contact, ${contact.name}"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ContactCardPreview() {
    ContactCard(
        ContactInformation(
            0, "Ola Nordmann", "ola@nordman.no", "+47 123 45 678", "Leader"
        )
    ) {}
}
