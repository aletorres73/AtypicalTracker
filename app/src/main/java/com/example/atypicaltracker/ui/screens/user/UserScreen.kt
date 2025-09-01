package com.example.atypicaltracker.ui.screens.user

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.UsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    userEmail: String,
    vm: UsersViewModel = hiltViewModel(),
    onNavigationBottomBar: (Any) -> Unit,
) {
    LaunchedEffect(Unit) {
        vm.init(userEmail)
    }

    val state = vm.state.collectAsState()
    val user = state.value.user

    var name by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("") }

    LaunchedEffect(user) {
        name = user.name
        lastName = user.lastName
        email = user.email
        rol = user.rol
    }

//    val isEditable = true

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil de Usuario") },
            )
        },
        bottomBar = { NavigationBottomBar { result -> onNavigationBottomBar(result) } }
    ) { paddingValues ->
        LoadingIndicator(state.value.loading)
        DataUser(paddingValues, name, lastName, email, rol)
    }
}

@Composable
fun DataUser(
    paddingValues: PaddingValues,
    name: String,
    lastName: String,
    email: String,
    rol: String,
    onNameChange: (String) -> Unit = {},
    onLastNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onRolChange: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val textColor = OutlinedTextFieldDefaults.colors().copy(
            focusedTextColor = AtypicalTheme.colorScheme.onSurface,
            unfocusedTextColor = AtypicalTheme.colorScheme.onSurface,
            unfocusedLeadingIconColor = AtypicalTheme.colorScheme.onSurface
        )
        val textColorLabel = AtypicalTheme.colorScheme.onSurface
        OutlinedTextField(
            value = name,
            onValueChange = { onNameChange(it) },
            label = { Text("Nombre", color = textColorLabel) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = { onLastNameChange(it) },
            label = { Text("Apellido", color = textColorLabel) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor
        )

        OutlinedTextField(
            value = email,
            onValueChange = { onEmailChange(it) },
            label = { Text("Email", color = textColorLabel) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textColor,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            enabled = false,
            value = if (rol == "user" || rol == "") "Vendedor" else rol,
            onValueChange = { },
            label = { Text("Rol", color = textColorLabel) },
            modifier = Modifier.fillMaxWidth(),
            colors = textColor,
            singleLine = true,
        )
    }
}