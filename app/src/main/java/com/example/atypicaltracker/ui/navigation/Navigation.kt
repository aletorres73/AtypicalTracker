package com.example.atypicaltracker.ui.navigation

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.login.LoginScreen
import com.example.atypicaltracker.ui.screens.login.LoginViewModel
import com.example.atypicaltracker.ui.screens.stock.StockScreen

@Composable
fun Navigation(activity: Activity) {
    val vm: LoginViewModel = hiltViewModel()
    val navController = rememberNavController()

    val navStockRoute = "com.example.atypicaltracker.ui.navigation.NavStock"
    /*
        val NavLoginRoute = "NavLogin"
        val NavStockDetailRoute = "NavStockDetail"
    */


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
            val user = vm.user
            val state = vm.state
            val context = LocalContext.current
            LoadingIndicator(enabled = state.loading)
            if (user.isLogged) {
                navController.navigate(NavStock)
            } else {
                LoginScreen(
                    vm = vm,
                    onLoginClick = {
                        if (user.isLogged) {
                            navController.navigate(NavStock)
                        } else {
                            Toast.makeText(
                                context,
                                "Correo electrónico o contraseña incorrecta",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }
    }
}

