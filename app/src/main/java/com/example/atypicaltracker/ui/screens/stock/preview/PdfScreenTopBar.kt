package com.example.atypicaltracker.ui.screens.stock.preview

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.example.atypicaltracker.ui.common.MainTopAppBar

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PdfScreenTopBar(onBack: () -> Unit) {
    MainTopAppBar(
        title = "Generar Reporte Stock",
        isNavigationOn = true,
        onBack = { onBack() },
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
    )
}