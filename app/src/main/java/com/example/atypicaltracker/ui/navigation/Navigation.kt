package com.example.atypicaltracker.ui.navigation

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.stock.StockScreen

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Navigation(activity: Activity) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavLogin) {
        composable<NavStock> {
            HandleBackPress(navController, activity)
            StockScreen(
                onStockClick = { stock -> navController.navigate(NavStockDetail(stock.name)) },
                onLogOutConfirm = { navController.navigate((NavLogin)) }
            )
        }
        composable<NavStockDetail> { backStackEntry ->
            val stockDetail = backStackEntry.toRoute<NavStockDetail>()
            StockDetailScreen(
                stockName = stockDetail.stockName,
                onBack = { navController.popBackStack() }
            )
        }
        composable<NavLogin> {
            LoginFlow(navController)
        }
    }
}


