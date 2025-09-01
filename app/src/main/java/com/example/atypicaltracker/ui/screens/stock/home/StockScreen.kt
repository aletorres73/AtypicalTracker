package com.example.atypicaltracker.ui.screens.stock.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.model.local.isIncomplete
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.viewmodels.StockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onStockClick: (String) -> Unit,
    onPdfGeneratorClick: (Boolean) -> Unit,
    onLogOutConfirm: () -> Unit,
    email: String,
    onNavigation: (Any) -> Unit,
    vm: StockViewModel = hiltViewModel()
) {
    val state = vm.state
    val query = state.query
    val isSearchBarVisible = state.isSearchBarVisible
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var showOverlay by remember { mutableStateOf(false) }

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialogCommon(
            dialogTitle = "Cerrar Sesión",
            dialogText = "¿Desea salir de Atypical Tracker?",
            onDismissRequest = { showDialog = false },
            onConfirmation = {
                vm.signOut()
                onLogOutConfirm()
                showDialog = false
            },
            icon = Icons.AutoMirrored.Filled.Logout
        )
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                StockTopBar(
                    isSearchBarVisible = isSearchBarVisible,
                    query = query,
                    scrollBehavior = scrollBehavior,
                    onShowDialog = { showDialog = it },
                    onCloseSearchBar = {
                        vm.onSaveSearchBarVisibility(false)
                        vm.onCleanQuery()
                        vm.getCompleteList()
                    },
                    onQueryChangeSearchBar = { newQuery ->
                        vm.saveQuery(newQuery)
                        vm.filterList(newQuery)
                    },
                    onSaveSearchBarVisibility = { vm.onSaveSearchBarVisibility(vm.isQueryEmpty()) },
                    onCleanQuerySearchBar = { vm.onCleanQuery() },
                    onPdfGeneratorClick = {
                        onPdfGeneratorClick(vm.state.selectedTabIndex == 0)
                    }
                )
            },
            bottomBar = { NavigationBottomBar { route -> onNavigation(route) } },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        )
        { paddingValues ->

            LaunchedEffect(Unit) {
                if (state.user.isIncomplete())
                    showOverlay = true
                vm.init(
                    state.selectedTabIndex == 0,
                    email,
                    state.selectedTabIndex,
                    enable = !showOverlay
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                val tabs = listOf("New Season", "Preview Season")
                TabRow(selectedTabIndex = state.selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = state.selectedTabIndex == index,
                            onClick = { vm.setSelectedTabIndex(index, email) },
                            text = { Text(text = title) }
                        )
                    }
                }

                if (state.lastUpdate.isNotEmpty()) {
                    Text(
                        text = "Última actualización: ${state.lastUpdate}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                AnimatedContent(
                    targetState = Pair(state.selectedTabIndex, state.loading),
                    label = "TabContentTransition",
                ) { (selectedTab, loading) ->
                    LoadingIndicator(enabled = loading)
                    if (!loading) {
                        when (selectedTab) {
                            0, 1 -> {
                                ShowSeason(state) { name, id ->
                                    vm.onSaveSearchBarVisibility(!vm.isQueryEmpty())
                                    onStockClick(name)
                                    vm.saveStockId(id)
                                }
                            }
                        }
                    }
                }
            }
        }
        // ✅ Overlay que bloquea interacción
        if (showOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(enabled = false) { }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Datos de usuario incompletos:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Para continuar, debes completar tus datos.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        showOverlay = false
                        onNavigation("ProfileScreen")
                    }) {
                        Text("Completar ahora")
                    }
                }
            }
        }
    }
}

