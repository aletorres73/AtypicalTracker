package com.example.atypicaltracker.ui.screens.user

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.viewmodels.UsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    userEmail: String,
    vm: UsersViewModel = hiltViewModel(),
    onNavigationBottomBar: (Any) -> Unit,
    onBackHandler: () -> Unit,
) {
    LaunchedEffect(Unit) {
        vm.init(userEmail)
    }
    BackHandler {
        onBackHandler()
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil de Usuario") },
            )
        },
        bottomBar = { NavigationBottomBar { result -> onNavigationBottomBar(result) } }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
        ) {
            LoadingIndicator(state.value.loading)
            DataUser(
                PaddingValues(16.dp),
                name,
                lastName,
                email,
                rol,
//                colorText = AtypicalTheme.colorScheme.surfaceVariant
            )
        }

    }
}

