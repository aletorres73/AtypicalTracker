package com.example.atypicaltracker.ui.navigation

import android.annotation.SuppressLint
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.login.LoginScreen
import com.example.atypicaltracker.ui.screens.login.LoginViewModel
import com.example.atypicaltracker.ui.screens.stock.StockScreen
import kotlinx.coroutines.launch

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Navigation(activity: Activity) {

    val navController = rememberNavController()
    val navStockRoute = "com.example.atypicaltracker.ui.navigation.NavStock"

    NavHost(navController = navController, startDestination = NavLogin) {
        composable<NavStock> {
            BackHandler {
                if (navController.currentDestination?.route == navStockRoute) {
                    activity.finish()
                } else {
                    navController.popBackStack()
                }
            }

            StockScreen(
                onStockClick = { stock ->
                    navController.navigate(NavStockDetail(stock.name/*, stockPrice*/))
                },
                onLogOutConfirm = {
                    navController.navigate((NavLogin))
                }
            )
        }
        composable<NavStockDetail> { backStackEntry ->
            val stockDetail = backStackEntry.toRoute<NavStockDetail>()
            StockDetailScreen(
                stockName = stockDetail.stockName,
                /*stockPrice = stockDetail.stockPrice*/
                onBack = { navController.popBackStack(/*route = NavStock, inclusive = true*/) }
            )
        }
        composable<NavLogin> {
            val vm: LoginViewModel = hiltViewModel()
            val state = vm.state
            val snackBarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            var count by remember { mutableIntStateOf(0) }

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
            ) {
                if (state.isLogged and !state.loading && (count < 1)) {
                    count += 1
                    navController.navigate(NavStock)
                } else {
                    LoginScreen(
                        vm = vm,
                        onLoginClickFail = {
                            if (!state.isLogged && !state.loading) {
                                scope.launch {
                                    snackBarHostState
                                        .showSnackbar(
                                            message = "Usuario o contraseña incorrecta",
                                            duration = SnackbarDuration.Short
                                        )
                                }
                            }
                        },
                        onLoginClickOk = { count = 0 }
                    )
                }
            }
        }
    }
}

