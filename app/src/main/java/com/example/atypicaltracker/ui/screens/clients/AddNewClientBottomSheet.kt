package com.example.atypicaltracker.ui.screens.clients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.ui.theme.AtypicalTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFormBottomSheet(
    state: ClientBottomSheetState,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var clientName by remember { mutableStateOf(TextFieldValue("")) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(state) {
        focusRequester.requestFocus()
        clientName = when (state) {
            is ClientBottomSheetState.Add -> TextFieldValue("")
            is ClientBottomSheetState.Edit -> {
                val text = state.client.name
                TextFieldValue(
                    text = text,
                    selection = TextRange(text.length) // 👈 cursor al final
                )
            }

            else -> TextFieldValue("")
        }
    }

    val buttonText = when (state) {
        is ClientBottomSheetState.Add -> "Agregar nuevo cliente"
        is ClientBottomSheetState.Edit -> "Guardar cambios"
        else -> ""
    }

    val labelText = when (state) {
        is ClientBottomSheetState.Add -> "Razón Social"
        is ClientBottomSheetState.Edit -> "Editar Razón Social"
        else -> "Razón Social"
    }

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
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                value = clientName,
                onValueChange = { clientName = it },
                placeholder = { Text("Ingrese razón social") },
                label = { Text(labelText) },
                singleLine = true,
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onConfirm(clientName.text) },
                shape = CircleShape
            ) {
                Text(
                    buttonText,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}