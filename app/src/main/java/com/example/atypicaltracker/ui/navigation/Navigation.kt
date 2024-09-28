package com.example.atypicaltracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.stock.StockScreen

@Composable
fun Navigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = NavStock) {
        composable<NavStock> {
            StockScreen(
                onStockClick = { stock ->
                    navController.navigate(NavStockDetail(stock.name/*, stockPrice*/))
                }
            )
        }
        composable<NavStockDetail>(
        ) { backStackEntry ->
            val stockDetail = backStackEntry.toRoute<NavStockDetail>()
            StockDetailScreen(
                stockName = stockDetail.stockName,
                /*stockPrice = stockDetail.stockPrice*/
                onBack = { navController.popBackStack(/*route = NavStock, inclusive = true*/) }
            )
        }
    }
}