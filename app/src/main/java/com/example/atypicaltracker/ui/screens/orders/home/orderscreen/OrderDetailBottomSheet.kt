package com.example.atypicaltracker.ui.screens.orders.home.orderscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.domain.model.local.CommentModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailBottomSheet(
    order: OrderModel,
    onDismiss: () -> Unit = {},
    onAddComments: (List<CommentModel>) -> Unit = {}
) {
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
                .padding(6.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(7.dp)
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
            Spacer(Modifier.height(8.dp))

            // Encabezados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray, RoundedCornerShape(8.dp))
                    .padding(vertical = 6.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val headerStyle = MaterialTheme.typography.bodyMedium
                Text(
                    "Artículo", Modifier.weight(1f), Color.White,
                    style = headerStyle,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Color", Modifier.weight(1f), Color.White,
                    style = headerStyle,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Módulos", Modifier.weight(1f), Color.White,
                    style = headerStyle,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Pares", Modifier.weight(1f), Color.White,
                    style = headerStyle,
                    textAlign = TextAlign.Center
                )
            }


            // Filas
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val cellStyle = MaterialTheme.typography.bodyMedium
                        Text(detail.article, style = cellStyle, modifier = Modifier.weight(1f))
                        Text(detail.color, style = cellStyle, modifier = Modifier.weight(1f))
                        Text(
                            detail.modules.toString(),
                            style = cellStyle,
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                        )
                        Text(
                            detail.quantity.toString(),
                            style = cellStyle,
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center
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
                            onAddComments(comments)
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