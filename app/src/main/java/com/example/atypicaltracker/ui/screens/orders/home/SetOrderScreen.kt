package com.example.atypicaltracker.ui.screens.orders.home

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.theme.AtypicalTrackerTheme
import com.example.atypicaltracker.ui.theme.Screen
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetOrderScreen(
    onClientSelect: () -> Unit = {},
    onArticleSelect: () -> Unit = {},
    onBackPressed: () -> Unit = {},
    onSaveOrder: (OrderModel) -> Unit = {}
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var comments by remember { mutableStateOf("") }
    var selectedClient by remember { mutableStateOf<String?>(null) }
    var selectedArticles by remember { mutableStateOf<List<String>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo pedido", fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { onBackPressed(/*todo: verification dialog*/) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to order screen",
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val paddingComponent = 6.dp
            // Fecha de carga
            Text(
                text = "Fecha de carga:  ${selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = paddingComponent)
            )
            // Seleccionar Cliente
            val modifierOutlinedButton = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingComponent)
            val colorOutlinedButton = ButtonDefaults.outlinedButtonColors().copy(
                contentColor = AtypicalTheme.colorScheme.onSurface,
                containerColor = AtypicalTheme.colorScheme.surface
            )
            OutlinedButton(
                onClick = onClientSelect,
                modifier = modifierOutlinedButton,
                colors = colorOutlinedButton
            ) {
                Text(selectedClient ?: "Seleccionar cliente")
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.Filled.AddCircleOutline,
                    contentDescription = "add client"
                )
            }
            // Seleccionar Artículos
            OutlinedButton(
                onClick = onArticleSelect,
                modifier = modifierOutlinedButton,
                colors = colorOutlinedButton
            ) {
                val text = if (selectedArticles.isEmpty()) {
                    "Agregar artículos"
                } else {
                    "Artículos seleccionados: ${selectedArticles.size}"
                }
                Text(text)
                Spacer(modifier = Modifier.height(8.dp))
                Icon(imageVector = Icons.Filled.AddCircleOutline, contentDescription = "add client")
            }
            // Comentarios
            OutlinedTextField(
                value = comments,
                onValueChange = { comments = it },
                label = { Text("Comentarios") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingComponent),
                singleLine = false,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors().copy(
                    focusedTextColor = AtypicalTheme.colorScheme.onPrimary,
                    unfocusedTextColor = AtypicalTheme.colorScheme.surfaceVariant,
                    unfocusedLabelColor = AtypicalTheme.colorScheme.surfaceVariant,
                )
            )
            // Botón de guardar
            Button(
                onClick = {
                    onSaveOrder(
                        OrderModel(
                            id = "001",
                            clientId = "C01",
                            comments = listOf(),
                            userId = "U01",
                            deliveryTime = "01/05/2025",
                            date = "25/04/2025",
                            orderDetail = emptyList(),
                            isEmpty = false,
                            inProgress = false,
                            isFinished = false,
                            isPending = true
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingComponent)
            ) {
                Text("Enviar pedido")
            }
        }
    }
}


@Preview
@Composable
fun SetOrderBottomSheetPreview() {
    AtypicalTrackerTheme {
        Screen {
            SetOrderScreen(
                onSaveOrder = { Log.i("SetOrderBottomSheetPreview", "onSaveOrder $it") }
            )
        }
    }
}