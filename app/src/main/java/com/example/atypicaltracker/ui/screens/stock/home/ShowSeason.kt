package com.example.atypicaltracker.ui.screens.stock.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.viewmodels.StockViewModel

@Composable
fun ShowSeason(
    state: StockViewModel.UiState,
    callback: (name: String, id: String) -> Unit
) {
    LoadingIndicator(enabled = state.loading)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(120.dp),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(state.stock, key = { it.id }) {
            StockItem(
                stock = it,
                onStockClick = { callback(it.name, it.id) }
            )
        }
    }
}