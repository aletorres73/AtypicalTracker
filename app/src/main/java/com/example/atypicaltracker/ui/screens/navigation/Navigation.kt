package com.example.atypicaltracker.ui.screens.navigation

import android.app.Activity
import android.util.Log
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.atypicaltracker.ui.screens.clients.ClientsScreen
import com.example.atypicaltracker.ui.screens.login.LoginFlow
import com.example.atypicaltracker.ui.screens.orders.home.orderscreen.OrdersScreen
import com.example.atypicaltracker.ui.screens.orders.home.setorderscreen.SetOrderScreen
import com.example.atypicaltracker.ui.screens.splash.SplashScreen
import com.example.atypicaltracker.ui.screens.stock.detail.StockDetailScreen
import com.example.atypicaltracker.ui.screens.stock.home.StockScreen
import com.example.atypicaltracker.ui.screens.user.UserScreen
import kotlinx.coroutines.delay

@Composable
fun Navigation(activity: Activity, modifier: Modifier) {
    val navController = rememberNavController()
    var userEmail by rememberSaveable { mutableStateOf("") }
    var isShowingOverlay by rememberSaveable { mutableStateOf(false) }
    var isBackHandlePressed by rememberSaveable { mutableStateOf(false) }

    if (isBackHandlePressed) {
        isBackHandlePressed = false
        activity.finish()
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NavSplash/*NavSetOrder*/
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
            Log.i("Navigation", "Enter to Stock")
            userEmail = backStackEntry.toRoute<NavStock>().emailUser
            HandleBackPress(navController, activity)
            StockScreen(
                onStockClick = { name -> navController.navigate(NavStockDetail(name)) },
                onLogOutConfirm = { navController.navigate((NavLogin)) },
                /*                onPdfGeneratorClick = { seasonSelected ->
                                    isOnSeason = seasonSelected
                                    navController.navigate(PdfPreview)
                                },*/
                email = userEmail,
                blockBottomBarNavigation = { isShowingOverlay = it },
                onNavigation = { route ->
                    navigationBottomBar(
                        route, navController, userEmail,
                        isShowingOverlay
                    )
                },
                onBackHandler = { isBackHandlePressed = true }
            )
        }

        composable<NavUser> { backStackEntry ->
            userEmail = backStackEntry.toRoute<NavUser>().emailUser
            UserScreen(
                userEmail = userEmail,
                onNavigationBottomBar = { route ->
                    navigationBottomBar(
                        route,
                        navController,
                        userEmail,
                    )
                },
                onBackHandler = { isBackHandlePressed = true }
            )
        }

        composable<NavClients> {
            ClientsScreen(
                onNavigationBottomBar = { route ->
                    navigationBottomBar(route, navController, userEmail)
                },
                onBackHandler = { isBackHandlePressed = true }
            )
        }

        composable<NavStockDetail> { backStackEntry ->
            val stockDetail = backStackEntry.toRoute<NavStockDetail>()
            StockDetailScreen(
                stockName = stockDetail.stockName,
                onBack = { navController.popBackStack() },
                onNavigation = { route ->
                    navigationBottomBar(route, navController, userEmail)
                }
            )
        }

        composable<NavOrders> {
            OrdersScreen(
                onSetNewOrderClick = { navController.navigate(NavSetOrder) },
                onNavigation = { route ->
                    navigationBottomBar(route, navController, userEmail)
                },
                onBackHandler = { isBackHandlePressed = true }
            )
        }

        composable<NavSetOrder> {
            SetOrderScreen(
                onBackPressed = { navController.navigate(NavOrders) },
            )
        }

        composable<NavLogin> {
            Log.i("Navigation", "Enter to Login")
            LoginFlow { onResult ->
                Log.i("Navigation", "OnResult: $onResult")
                navController.navigate(onResult) {
                    popUpTo(NavLogin) { inclusive = true }
                }
            }
        }

    }
}

private fun navigationBottomBar(
    route: Any,
    navController: NavHostController,
    userEmail: String,
    disable: Boolean = false,
) {
    if (!disable) {
        when (route) {
            NavStock -> navController.navigate(NavStock(userEmail))
            NavUser -> navController.navigate(NavUser(userEmail))
            NavOrders -> navController.navigate(NavOrders)
            NavClients -> navController.navigate(NavClients)
        }
    }
}


