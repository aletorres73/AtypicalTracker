package com.example.atypicaltracker.ui.screens.clients

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.viewmodels.ClientsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    onNavigationBottomBar: (Any) -> Unit,
    vm: ClientsViewModel = hiltViewModel(),
    onBackHandler: () -> Unit
) {
    var bottomSheetState by remember { mutableStateOf<ClientBottomSheetState>(ClientBottomSheetState.None) }
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }

    BackHandler {
        onBackHandler()
    }

    when (bottomSheetState) {
        is ClientBottomSheetState.Add -> {
            ClientFormBottomSheet(
                state = bottomSheetState,
                onDismiss = { bottomSheetState = ClientBottomSheetState.None },
                onConfirm = { clientName ->
                    Log.i("ClientsScreen", "Client name: $clientName")
                    vm.addClient(clientName)
                    bottomSheetState = ClientBottomSheetState.None
                },
            )
        }
        /*todo implementar funciones en vm de bottomsheet edit y delete*/
        is ClientBottomSheetState.Delete -> {}
        is ClientBottomSheetState.Edit -> {
            ClientFormBottomSheet(
                state = bottomSheetState,
                onDismiss = { bottomSheetState = ClientBottomSheetState.None },
                onConfirm = {
                    Log.i("ClientsScreen", "Client name edited: $it")
                    val client = (bottomSheetState as ClientBottomSheetState.Edit).client
                    client.name = it
                    vm.updateClient(client)
                    bottomSheetState = ClientBottomSheetState.None
                },
            )
        }

        ClientBottomSheetState.None -> Unit
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = { TopAppBar(title = { Text("Clientes") }) },
        bottomBar = { NavigationBottomBar { result -> onNavigationBottomBar(result) } },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { bottomSheetState = ClientBottomSheetState.Add },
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
                    ClientsList(
                        state.clients,
                        onEdit = { client ->
                            bottomSheetState = ClientBottomSheetState.Edit(client)
                        }
                    )
                }
            }
        }
    }
}