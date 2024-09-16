package com.example.atypicaltracker.ui.theme.screens.stock

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atypicaltracker.R
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.theme.common.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun StockScreen() {
    val vm: StockViewModel = viewModel()
    Screen {
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    scrollBehavior = scrollBehavior
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        ) { padding ->
            val state = vm.state
            LoadingIndicator(enabled = state.loading)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(state.stock, key = {it.id}) {
                    StockItem(stock = it )
                }
            }
        }
    }
}

@Composable
fun StockItem(stock: Stock, /*onStockClick: () -> Unit*/){
    Column(
        /*modifier = Modifier.clickable(onClick = onStockClick)*/
    ) {
        /*AsyncImage(
            model = ,
            contentDescription =
        )*/
    }
    Text(text = stock.name)
}
