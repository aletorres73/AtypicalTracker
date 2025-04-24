package com.example.atypicaltracker.ui.screens.stock.detail

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import com.example.atypicaltracker.ui.common.MainTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SockDetailScreenTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    stockName: String,
    onBack: () -> Unit
) {
    MainTopAppBar(
        scrollBehavior = scrollBehavior,
        title = stockName,
        onBack = { onBack() },
        isNavigationOn = true
    )
}
