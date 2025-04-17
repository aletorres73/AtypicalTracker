package com.example.atypicaltracker.ui.screens.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

@Composable
fun HandleBackPress(
    navController: NavHostController,
    activity: Activity
) {
    val navStockRoute = "com.example.atypicaltracker.ui.navigation.NavStock"
    BackHandler {
        if (navController.currentDestination?.route == navStockRoute) {
            activity.finish()
        } else {
            navController.popBackStack()
        }
    }
}