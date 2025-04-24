package com.example.atypicaltracker.ui.screens.login

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.atypicaltracker.ui.screens.navigation.NavLogin
import com.example.atypicaltracker.ui.screens.navigation.NavStock
import com.example.atypicaltracker.ui.viewmodels.LoginViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginFlow(navController: NavHostController) {
    val vm: LoginViewModel = hiltViewModel()
    val state = vm.state
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.isLogged) {
        if (state.isLogged && !state.loading) {
            navController.navigate(NavStock(state.email)) {
                popUpTo(NavLogin) { inclusive = true }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
    ) { padding ->
        if (!state.isLogged || state.loading) {
            LoginScreen(
                padding = padding,
                vm = vm,
                onLoginClickFail = {
                    if (!state.isLogged && !state.loading) {
                        scope.launch {
                            snackBarHostState.showSnackbar(
                                message = "Usuario o contraseña incorrecta",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                },
                onLoginClickOk = {}
            )
        }
    }
}
