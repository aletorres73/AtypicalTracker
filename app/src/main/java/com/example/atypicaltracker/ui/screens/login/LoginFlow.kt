package com.example.atypicaltracker.ui.screens.login

import android.util.Log
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.screens.navigation.NavStock
import com.example.atypicaltracker.ui.viewmodels.LoginViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginFlow(navigate: (NavStock) -> Unit) {
    val vm: LoginViewModel = hiltViewModel()
    val state = vm.state
    val event by vm.event.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showLogin by remember { mutableStateOf(false) }

    LaunchedEffect(event) {
        when (event) {
            LoginViewModel.UiEvent.CheckUserLogged -> {
                Log.i("LoginFlow", "CheckUserLogged")
                if (state.isLogged && !state.loading) {
                    Log.i("LoginFlow", "UserLogged")
                    navigate(NavStock(state.email))
                }
            }

            LoginViewModel.UiEvent.UserNotLogged -> {
                Log.i("LoginFlow", "UserNotLogged")
                scope.launch {
                    snackBarHostState.showSnackbar(
                        message = "Usuario o contraseña incorrecta",
                        duration = SnackbarDuration.Short
                    )
                    vm.eventUpdate(LoginViewModel.UiEvent.Login)
                }
            }

            LoginViewModel.UiEvent.Login -> {
                Log.i("LoginFlow", "Login")
                showLogin = true
            }

            LoginViewModel.UiEvent.CheckDataUser -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
    ) { padding ->
        if (showLogin) {
            LoginScreen(
                padding = padding,
                onLoginClickOk = { email, password -> vm.getUserData(email, password) }
            )
        }
    }
}
