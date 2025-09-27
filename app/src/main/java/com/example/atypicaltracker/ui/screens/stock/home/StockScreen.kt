package com.example.atypicaltracker.ui.screens.stock.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.model.mappers.usersmappers.isIncomplete
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.viewmodels.StockViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onStockClick: (String) -> Unit,
    onLogOutConfirm: () -> Unit,
    email: String,
    blockBottomBarNavigation: (Boolean) -> Unit,
    onNavigation: (Any) -> Unit,
    vm: StockViewModel = hiltViewModel(),
    onBackHandler: () -> Unit
) {
    val state = vm.state
    val event by vm.event.collectAsState()
    val query = state.query
    val isSearchBarVisible = state.isSearchBarVisible
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var completeDataUser by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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

    BackHandler { onBackHandler() }

    CompleteDataUserBottomSheet(
        lastId = state.lastId,
        completeDataUser = completeDataUser,
        userEmail = email,
        onDismissRequest = { completeDataUser = false },
        onDataUpdated = { user ->
            vm.updateDataUser(user)
            completeDataUser = false
        }
    )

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
//                        onPdfGeneratorClick(vm.state.selectedTabIndex == 0)
                    }
                )
            },
            bottomBar = { NavigationBottomBar { route -> onNavigation(route) } },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        )
        { paddingValues ->
            when (event) {
                StockViewModel.UiEvent.Init -> {
                    vm.checkUser(email)
                }

                is StockViewModel.UiEvent.ShowError -> {}
                is StockViewModel.UiEvent.Stock -> {
                    blockBottomBarNavigation(false)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        LaunchedEffect(Unit) {
                            vm.loadStock(
                                state.selectedTabIndex == 0,
                                state.selectedTabIndex,
                            )
                        }

                        val tabs = listOf("New Season", "Preview Season")

                        TabRow(selectedTabIndex = state.selectedTabIndex) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = state.selectedTabIndex == index,
                                    onClick = { vm.setSelectedTabIndex(index) },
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

                is StockViewModel.UiEvent.CheckUser -> {
                    if (state.user.isIncomplete() && state.loadingUser) {
                        blockBottomBarNavigation(true)
                        ShowOverlay(updatingData = state.updatingDataUser) { onClick ->
                            scope.launch {
                                completeDataUser = onClick
                                vm.getLastUserId()
                            }
                        }
                    }
                }

                is StockViewModel.UiEvent.LoadingUser -> {
                    LoadingIndicator(!state.loadingUser)
                }

            }
        }
    }
}



