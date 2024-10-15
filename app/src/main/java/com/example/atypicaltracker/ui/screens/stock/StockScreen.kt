package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.R
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.common.MainTopAppBar
import com.example.atypicaltracker.ui.theme.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onStockClick: (Stock) -> Unit,
    onLogOutConfirm: () -> Unit,
    vm: StockViewModel = hiltViewModel()
) {
    val query = vm.query
    var isSearchBarVisible = vm.searchBarVisible
    val focusRequester = remember { FocusRequester() }
    Screen {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        var showDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier.height(105.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    AnimatedVisibility(
                        visible = isSearchBarVisible.value /*&& !vm.isQueryEmpty()*/,
                        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        SearchbarTopBar(
                            query = query.value,
                            onQueryChange = { newQuery ->
                                vm.saveQuery(newQuery)
                                vm.filterList(newQuery)
                            },
                            onCleanQuery = { vm.onCleanQuery() },
                            onClose = {
                                vm.onSaveSearchBarVisibility(false)
                                vm.onCleanQuery()
                                vm.getCompleteList()
                            },
                            focusRequester = focusRequester
                        )
                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }
                    }
                    AnimatedVisibility(
                        visible = !isSearchBarVisible.value /*|| vm.isQueryEmpty()*/,
                        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        MainTopAppBar(
                            title = stringResource(id = R.string.TitleStockScreen),
                            scrollBehavior = scrollBehavior,
                            onSearchIconClick = {
                                vm.onSaveSearchBarVisibility(vm.isQueryEmpty())
                            },
                            onSignOutUser = { showDialog = true }
                        )
                    }
                }
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        ) { padding ->
            val state = vm.state

            if (showDialog) AlertDialogCommon(
                dialogTitle = "Cerrar Sesión",
                dialogText = "¿Desea salir de Atypical Tracker?",
                onDismissRequest = { showDialog = false },
                onConfirmation = {
                    vm.signOut()
                    onLogOutConfirm()
                    showDialog = false
                },
                icon = Icons.Default.Logout
            )

            LoadingIndicator(enabled = state.loading)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(state.stock, key = { it.name }) {
                    StockItem(
                        stock = it,
                        onStockClick = {
                            vm.onSaveSearchBarVisibility(!vm.isQueryEmpty())
                            onStockClick(it)
                            vm.saveStockName(it.name)
                        }
                    )
                }
            }
        }
    }
}
