package com.example.atypicaltracker.ui.screens.orders.home.setorderscreen

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.SendAndArchive
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetOrderScreen(
    vm: SetOrderViewModel = hiltViewModel(),
    onBackPressed: () -> Unit = {}
) {
    val state by vm.state.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var comments by remember { mutableStateOf("") }
    var isSetClient by remember { mutableStateOf(false) }
    var isSetArticles by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    fun handleBackPress() {
        val isEmpty = vm.checkOrderEmpty()
        if (isEmpty) {
            onBackPressed() // No hay nada, volver directamente
        } else {
            // Mostrar el diálogo para guardar o descartar
            showSaveDialog = true
        }
    }

    // 🔹 Observa eventos del ViewModel
    LaunchedEffect(Unit) {
        vm.event.collect { event ->
            when (event) {
                is SetOrderViewModel.UiEvent.OrderSent -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(
                            event.message,
                            duration = SnackbarDuration.Short
                        )
                    }
                    comments = ""
                    vm.resetOrder()
                }

                is SetOrderViewModel.UiEvent.ShowError -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(
                            event.message,
                            withDismissAction = true
                        )
                    }
                }

                is SetOrderViewModel.UiEvent.OrderInProgress -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(
                            event.message,
                            withDismissAction = true,
                            duration = SnackbarDuration.Short
                        )
                    }
                }

                is SetOrderViewModel.UiEvent.CommentEmpty -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(
                            event.message,
                            withDismissAction = true,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
            Log.d("SetOrderScreen", "Event: $event")
            Log.d("SetOrderScreen", "Order: ${state.newOrder}")
        }
    }

    BackHandler { handleBackPress() }

    if (showSaveDialog)
        AlertDialogCommon(
            onDismissRequest = {
                showSaveDialog = false
                onBackPressed()
            },
            onConfirmation = {
                showSaveDialog =
                    false /*todo guardar orden en colección usuario y volver a pantalla anterior*/
            },
            dialogTitle = "Descartar pedido",
            dialogText = "¿Descartar el pedido actual?",
            confirmText = "Continuar",
            dismissText = "Descartar",
            icon = Icons.Default.Delete
        )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Nuevo pedido", fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { handleBackPress() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Column(
                        modifier = Modifier.padding(1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            modifier = Modifier.size(30.dp),
                            onClick = { vm.checkOrder(comments) }) {
                            Icon(
                                Icons.AutoMirrored.Filled.SendAndArchive,
                                contentDescription = "Send order"
                            )
                        }
                        Text("Enviar", style = MaterialTheme.typography.labelSmall)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SetClientBottomSheet(
                isSetClient,
                state.clientList,
                onDismissRequest = { isSetClient = false },
                onSelectedClient = {
                    isSetClient = false
                    vm.setClient(it)
                    Log.i("SetOrderScreen", "Client selected: ${it.name}")
                }
            )
            SetArticlesBottomSheet(
                state = state,
                enabled = isSetArticles,
                onQueryChange = { vm.filterArticleList(it) },
                onDismissRequest = { isSetArticles = false },
                onArticleSelected = { vm.getStockById(it) },
                onSeasonSelected = { vm.setOnSeason(it) },
                setCurrentName = { vm.setCurrentName(it) },
                updateOrderDetail = { vm.upsertOrder(it, false) }
            )

            val pad = 6.dp
            Text(
                "Fecha de carga: ${state.newOrder.date}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(pad)
            )

            // Cliente
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = pad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Razón Social:")
                val name = state.newOrder.clientName
                val font = if (name == "Seleccionar") FontWeight.Medium else FontWeight.Bold
                Text(name, fontWeight = font)
                IconButton(onClick = {
                    isSetClient = true
                    vm.getClientList()
                }) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = "add client")
                }
            }

            HorizontalDivider(color = AtypicalTheme.colorScheme.surfaceVariant)

            // Artículos
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = pad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Agregar articulos", textAlign = TextAlign.Center)
                IconButton(onClick = { isSetArticles = true }) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = "add article")
                }
            }

            // 🔹 Encabezados
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(AtypicalTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    .border(
                        1.dp,
                        AtypicalTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = pad, vertical = 8.dp)

            ) {
                val styleText = MaterialTheme.typography.labelSmall
                Text("ARTICULO", style = styleText, modifier = Modifier.weight(1f))
                Text("COLOR", style = styleText, modifier = Modifier.weight(1f))
                Text("MODULOS", style = styleText, modifier = Modifier.weight(1f))
                Text("PARES", style = styleText, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(20.dp)) // espacio para el botón eliminar
            }

// 🔹 Filas
            LazyColumn(Modifier.padding(horizontal = pad)) {
                items(state.newOrder.orderDetail, key = { it.id }) { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val styleText = MaterialTheme.typography.bodySmall
                        Text(item.article, style = styleText, modifier = Modifier.weight(1f))
                        Text(item.color, style = styleText, modifier = Modifier.weight(1f))
                        Text(
                            item.modules.toString(),
                            style = styleText,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            item.quantity.toString(),
                            style = styleText,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )

                        IconButton(onClick = { vm.upsertOrder(item, true) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "delete")
                        }
                    }
                }
            }


            HorizontalDivider(color = AtypicalTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.size(16.dp))

            // Comentarios
            Text(
                text = "Indicar la siguiente información: \n" +
                        "* Tipo de facturación ( cta 1, cta 2 o % de facturación)\n" +
                        "* Descuento comercial ( Si aplica en la facturacion)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(pad)
            )

            OutlinedTextField(
                value = comments,
                onValueChange = { comments = it },
                label = { Text("Comentarios") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = pad),
                singleLine = false,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors().copy(
                    focusedTextColor = AtypicalTheme.colorScheme.onPrimary,
                    focusedLabelColor = AtypicalTheme.colorScheme.surface,
                    unfocusedTextColor = AtypicalTheme.colorScheme.surfaceVariant,
                    unfocusedLabelColor = AtypicalTheme.colorScheme.surfaceVariant,
                )
            )
        }
    }
}



