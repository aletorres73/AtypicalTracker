package com.example.atypicaltracker.ui.screens.orders.home.orderscreen

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.entities.OrderStatus
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.viewmodels.OrdersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    vm: OrdersViewModel = hiltViewModel(),
    onNavigation: (Any) -> Unit = {},
    onSetNewOrderClick: () -> Unit = {},
    onBackHandler: () -> Unit,
) {
    val state by vm.state.collectAsState()
    var showOrderDetailBottomSheet by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    if (showOrderDetailBottomSheet) {
        OrderDetailBottomSheet(
            state.orderDetailSelected,
            onDismiss = { showOrderDetailBottomSheet = false },
            onAddComments = { comments -> vm.addComments(comments) }
        )
    }

    BackHandler { onBackHandler() }

    Scaffold(
        topBar = {
            OrdersTopBar(scrollBehavior)
        },
        bottomBar = { NavigationBottomBar { onNavigation(it) } },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { onSetNewOrderClick() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar pedido")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val tabs = listOf(
                OrderStatus.Pending.state,
                OrderStatus.InProgress.state,
                OrderStatus.Completed.state
            )
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                            when (selectedTabIndex) {
                                0 -> vm.getOrders(OrderStatus.Pending)
                                1 -> vm.getOrders(OrderStatus.InProgress)
                                2 -> vm.getOrders(OrderStatus.Completed)
                            }
                            Log.i("OrdersScreen", "On tab: $title")
                        }
                    )
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
                if (state.isLoading) {
                    LoadingIndicator(true, modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.orderList, key = { it.id }) {
                            OrderCard(order = it) {
                                vm.showOrderSelected(it)
                                showOrderDetailBottomSheet = true
                            }
                        }
                    }
                }
            }
        }
    }
}
