package com.example.atypicaltracker.ui.screens.clients

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.ClientsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    onNavigationBottomBar: (Any) -> Unit,
    vm: ClientsViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }
    var addNewClient by remember { mutableStateOf(false) }

    if (addNewClient) {
        AddNewClientBottomSheet(
            onDismiss = { addNewClient = false },
            onAddClient = {
                Log.i("ClientsScreen", "Client name: $it")
                addNewClient = false
                vm.addClient(it)
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = { TopAppBar(title = { Text("Clientes") }) },
        bottomBar = { NavigationBottomBar { result -> onNavigationBottomBar(result) } },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { addNewClient = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar pedido")
            }
        }

    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    LoadingIndicator(true)
                }

                state.error != null -> {
                    LaunchedEffect(Unit) {
                        scope.launch {
                            snackBarHostState.showSnackbar(
                                state.error ?: "Error desconocido",
                                withDismissAction = true
                            )
                        }
                    }
                }

                state.clients.isNotEmpty() -> {
                    ClientsList(state.clients)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewClientBottomSheet(onDismiss: () -> Unit, onAddClient: (String) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var clientName by remember { mutableStateOf(String()) }

    ModalBottomSheet(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AtypicalTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = clientName,
                onValueChange = { clientName = it },
                placeholder = { Text("Ingrese razón social") },
                label = { Text("Razon Social") }
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onAddClient(clientName) },
                shape = CircleShape
            ) {
                Text(
                    "Agregar nuevo cliente",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun ClientsList(clients: List<ClientModel>) {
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
                IconButton(onClick = { /*TODO edit*/ }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = { /*TODO delete*/ }) {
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