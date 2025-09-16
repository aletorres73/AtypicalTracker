package com.example.atypicaltracker.ui.screens.clients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.ClientModel

@Composable
fun ClientsList(
    clients: List<ClientModel>,
    onEdit: (ClientModel) -> Unit = {},
    onDelete: (ClientModel) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(clients.size) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    clients[it].name,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onEdit(clients[it]) }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = { onDelete(clients[it]) }) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
                }
            }
            HorizontalDivider()
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ClientListPreview() {
    val clients = listOf(
        ClientModel("1", "Cliente 1"),
        ClientModel("2", "Cliente 2"),
        ClientModel("3", "Cliente 3"),
        ClientModel("4", "Cliente 4"),
    )

    ClientsList(clients)

}