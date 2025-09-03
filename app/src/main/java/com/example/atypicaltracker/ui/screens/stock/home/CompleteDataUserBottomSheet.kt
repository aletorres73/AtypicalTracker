package com.example.atypicaltracker.ui.screens.stock.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.Users
import com.example.atypicaltracker.ui.screens.user.DataUser
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteDataUserBottomSheet(
    lastId: String,
    completeDataUser: Boolean,
    userEmail: String,
    onDismissRequest: () -> Unit,
    onDataUpdated: (Users) -> Unit
) {
    if (completeDataUser) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
        val scope = rememberCoroutineScope()

        var name by remember { mutableStateOf("") }
        var lastName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf(userEmail) }
        var rol by remember { mutableStateOf("") }

        ModalBottomSheet(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 1200.dp),
            containerColor = AtypicalTheme.colorScheme.surfaceVariant,
            sheetState = sheetState,
            onDismissRequest = {
                scope.launch {
                    sheetState.hide()
                    onDismissRequest()
                }
            },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Completar datos de usuario:",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.size(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Id usuario:",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        lastId,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                DataUser(
                    paddingValues = PaddingValues(horizontal = 8.dp),
                    name = name,
                    lastName = lastName,
                    email = email,
                    rol = rol,
                    onNameChange = { name = it },
                    onLastNameChange = { lastName = it },
                    onEmailChange = { email = it },
                    onRolChange = { rol = it },
                )
                Button(
                    enabled = name.isNotBlank() && lastName.isNotBlank(),
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            onDataUpdated(
                                Users(
                                    userId = lastId,
                                    name = name,
                                    lastName = lastName,
                                    email = email,
                                    rol = rol.ifEmpty { "vendedor" })
                            )
                        }
                    },
                ) {
                    Text("Actualizar información")
                }
            }

        }
    }
}
