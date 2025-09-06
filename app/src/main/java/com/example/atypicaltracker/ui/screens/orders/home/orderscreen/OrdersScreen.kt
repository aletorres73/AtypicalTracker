package com.example.atypicaltracker.ui.screens.orders.home.orderscreen

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.domain.model.local.CommentModel
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.OrdersViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    vm: OrdersViewModel = hiltViewModel(),
    onNavigation: (Any) -> Unit = {},
    onSetNewOrderClick: () -> Unit = {},
) {
    val state by vm.state.collectAsState()
    var showOrderDetailBottomSheet by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    if (showOrderDetailBottomSheet) {
        OrderDetailBottomSheet(state.orderDetailSelected) {
            showOrderDetailBottomSheet = false
        }
    }

    Scaffold(
        topBar = {
            OrdersTopBar(scrollBehavior)
        },
        bottomBar = { NavigationBottomBar { onNavigation(it) } },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { onSetNewOrderClick() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar pedido")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val tabs = listOf(
                OrderStatus.Pending.state,
                OrderStatus.InProgress.state,
                OrderStatus.Completed.state
            )
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                            when (selectedTabIndex) {
                                0 -> vm.getOrders(OrderStatus.Pending)
                                1 -> vm.getOrders(OrderStatus.InProgress)
                                2 -> vm.getOrders(OrderStatus.Completed)
                            }
                            Log.i("OrdersScreen", "On tab: $title")
                        }
                    )
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
                if (state.isLoading) {
                    LoadingIndicator(true, modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.orderList, key = { it.id }) {
                            OrderCard(order = it) {
                                vm.showOrderSelected(it)
                                showOrderDetailBottomSheet = true
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun OrderDetailPreview() {
    val order = OrderModel(
        id = 1,
        clientId = "C01",
        clientName = "Cliente prueba",
        userId = "U01",
        comments = listOf(CommentModel("Comentario prueba", "05/09/2025")),
        deliveryTime = "10/10/1992",
        date = "05/09/2025",
        orderDetail = (1..5).map {
            OrderDetailModel(
                id = "S0$it",
                article = "monaco",
                modules = it,
                color = "negro black"
            )
        }.toMutableList(),
        isComplete = true,
        inProgress = true,
        isFinished = false,
        isPending = false,
    )
    OrderDetailBottomSheet(order)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailBottomSheet(order: OrderModel, onDismiss: () -> Unit = {}) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Estado local para los comentarios (se inicializa con los existentes)
    val comments = remember { mutableStateListOf(*order.comments.toTypedArray()) }
    var newComment by remember { mutableStateOf("") }

    ModalBottomSheet(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = {
            scope.launch { sheetState.hide() }
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = AtypicalTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 🔹 Cabecera
            Text(
                text = "Detalle de pedido",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Cliente: ${order.clientName}",
                style = MaterialTheme.typography.titleMedium
            )

            // 🔹 Estado del pedido
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(OrderStatus.Pending.state, order.isPending)
                StatusChip(OrderStatus.InProgress.state, order.inProgress)
                StatusChip(OrderStatus.Completed.state, order.isFinished)
            }

            HorizontalDivider(color = Color.Black)

            // 🔹 Información general
            Text(text = "Fecha: ${order.date}", style = MaterialTheme.typography.bodyMedium)


            // 🔹 Detalle de artículos
            Text(text = "Artículos:", style = MaterialTheme.typography.titleSmall)
            order.orderDetail.forEach { detail ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = detail.article, style = MaterialTheme.typography.titleMedium)
                        VerticalDivider(color = Color.Black, modifier = Modifier.height(15.dp))
                        Text(
                            text = "Color: ${detail.color}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        VerticalDivider(color = Color.Black, modifier = Modifier.height(15.dp))
                        Text(
                            text = "Módulos: ${detail.modules}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.Black)

            // 🔹 Comentarios
            Text(text = "Comentarios:", style = MaterialTheme.typography.titleSmall)
            if (comments.isEmpty()) {
                Text(
                    "Sin comentarios aún",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            } else {
                comments.forEach { comment ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• ${comment.text}", style = MaterialTheme.typography.bodyMedium)
                        Text(" - ${comment.date}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 🔹 Caja para agregar nuevo comentario
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = newComment,
                    onValueChange = { newComment = it },
                    placeholder = { Text("Escribe un comentario...") },
                    singleLine = true,
                )
                IconButton(
                    onClick = {
                        val formatDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(Date())
                        if (newComment.isNotBlank()) {
                            comments.add(CommentModel(newComment, formatDate))
                            newComment = ""
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar comentario"
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(text: String, isActive: Boolean) {
    AssistChip(
        onClick = {},
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
            labelColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    )
}
