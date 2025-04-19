package com.example.atypicaltracker.ui.screens.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.screens.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.preview.PdfScreen
import com.example.atypicaltracker.ui.screens.splash.SplashScreen
import com.example.atypicaltracker.ui.screens.stock.StockScreen
import kotlinx.coroutines.delay

@Composable
fun Navigation(activity: Activity, modifier: Modifier) {
    val navController = rememberNavController()
    var isOnSeason by rememberSaveable { mutableStateOf(false) }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NavSplash
    ) {
        composable<NavSplash> {
            SplashScreen {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LaunchedEffect(Unit) {
                        delay(900)
                        navController.popBackStack()
                        navController.navigate(NavLogin)
                    }
                }
            }
        }

        composable<NavStock> { backStackEntry ->
            val userEmail = backStackEntry.toRoute<NavStock>().emailUser
            HandleBackPress(navController, activity)
            StockScreen(
                onStockClick = { name -> navController.navigate(NavStockDetail(name)) },
                onLogOutConfirm = { navController.navigate((NavLogin)) },
                onPdfGeneratorClick = { seasonSelected ->
                    isOnSeason = seasonSelected
                    navController.navigate(PdfPreview)
                },
                email = userEmail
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

        composable<PdfPreview> {
            PdfScreen(isOnSeason) {
                navController.popBackStack()
            }
        }
    }

}


