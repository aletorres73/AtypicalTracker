package com.example.atypicaltracker.ui.screens.orders.home.orderscreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import com.example.atypicaltracker.ui.common.MainTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersTopBar(scrollBehavior: TopAppBarScrollBehavior) {
    MainTopAppBar(
        title = "Pedidos",
        scrollBehavior = scrollBehavior,
    )
}
