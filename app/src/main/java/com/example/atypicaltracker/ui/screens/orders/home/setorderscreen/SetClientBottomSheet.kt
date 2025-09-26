package com.example.atypicaltracker.ui.screens.orders.home.setorderscreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetClientBottomSheet(
    enabled: Boolean,
    clients: List<ClientModel>,
    onDismissRequest: () -> Unit,
    onSelectedClient: (ClientModel) -> Unit = {}
) {

    var clientsList by remember { mutableStateOf(listOf<ClientModel>()) }

    LaunchedEffect(clients) { if (clients.isNotEmpty()) clientsList = clients }

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    if (enabled) {
        ModalBottomSheet(
            modifier = Modifier.fillMaxSize(),
            containerColor = AtypicalTheme.colorScheme.surfaceVariant,
            onDismissRequest = {
                scope.launch {
                    sheetState.hide()
                    onDismissRequest()
                }
            },
            sheetState = sheetState
        ) {
            var input by remember { mutableStateOf("") }
            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it
                    clientsList = clients.filter { client ->
                        client.name.contains(input, ignoreCase = true)
                    }
                },
                label = { Text("Razón Social") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Find client",
                    )
                },
                trailingIcon = {
                    if (input.isNotEmpty()) {
                        IconButton(onClick = {
                            input = ""
                            clientsList = clients
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "clear input",
                            )

                        }
                    }
                }
            )
            ClientList(clientsList) { onSelectedClient(it) }
        }
    }
}

@Composable
private fun ClientList(clients: List<ClientModel>, onSelectedClient: (ClientModel) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(clients) { item ->
            Card(
                modifier = Modifier
                    .clickable { onSelectedClient(item) }
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp)
                )
            }
        }
    }
}
