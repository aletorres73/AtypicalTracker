package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.common.MainTopAppBar
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.viewmodels.StockDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailScreen(
    vm: StockDetailViewModel = hiltViewModel(),
    stockName: String,
    onBack: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Screen {
        Scaffold(
            topBar = {
                MainTopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = stockName,
                    onBack = { onBack() },
                    isNavigationOn = true
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        ) { padding ->
            val state = vm.state

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(padding)
            ) {
                ArticleInfo(state.articleInfo)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    items(state.stock, key = { it.idStock }) {
                        StockDetailItem(stock = it)
                    }
                }
            }
            LoadingIndicator(enabled = state.loading)
        }
    }
}

@Composable
fun ArticleInfo(articleInfo: StockModel) {
    val totalPairs = articleInfo.module.values.sum()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
//        Text(text = "Precio: $ ${articleInfo.price}")
        if (articleInfo.comments.isNotEmpty()) {
            StockInfoTitle(text = "Comentarios:")
            StockInfoValue(text = "@${articleInfo.comments}")
        }
        StockInfoTitle(text = "Disposición de la curva: $totalPairs pares")
        RowStockInfo(
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            for ((key, value) in articleInfo.module) {
                StockInfoTitle(text = "$key: ")
                StockInfoValue(text = "$value")
                Spacer(modifier = Modifier.size(8.dp))
            }
        }
    }
}

