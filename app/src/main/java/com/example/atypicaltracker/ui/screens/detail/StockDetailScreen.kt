package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.common.MainTopAppBar
import com.example.atypicaltracker.ui.theme.Screen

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
//            containerColor = MaterialTheme.colorScheme.secondary
        ) { padding ->
            val state = vm.state
//            var showImageDialog by remember{ mutableStateOf(false) }
            LoadingIndicator(enabled = state.loading)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
//            verticalArrangement = Arrangement.SpaceEvenly
            ) {
                items(state.stock, key = { it.id }) {
                    StockDetailItem(stock = it)/*{ showImageDialog = true}*/
                }
            }
        }
    }
}

