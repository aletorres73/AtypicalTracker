package com.example.atypicaltracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.stock.StockScreen

@Composable
fun Navigation(){
    val navController = rememberNavController()
    NavHost(navController= navController, startDestination= "home") {
        composable("home") {
            StockScreen(
                onStockClick = {stock->
                    navController.navigate("details/${stock.name}")
                }
            )
        }
        composable(
            route= "details/{stockName}",
            arguments= listOf(navArgument("stockName"){ type = NavType.StringType})
        ) {backStackEntry ->
            val stockName = requireNotNull(backStackEntry.arguments?.getString("stockName"))
            StockDetailScreen(
                stockName = stockName,
                onBack = { navController.popBackStack() }
            )
        }
    }
}