package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.R
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.common.MainTopAppBar
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.viewmodels.StockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onStockClick: (String) -> Unit,
    onPdfGeneratorClick: (Boolean) -> Unit,
    onLogOutConfirm: () -> Unit,
    email: String,
    vm: StockViewModel = hiltViewModel()
) {
    val query = vm.state.query
    val isSearchBarVisible = vm.state.isSearchBarVisible
    val focusRequester = remember { FocusRequester() }
    var menuExpanded by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) AlertDialogCommon(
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

    Screen {
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier.height(105.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    AnimatedVisibility(
                        visible = isSearchBarVisible,
                        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        SearchbarTopBar(
                            query = query,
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
                        visible = !isSearchBarVisible,
                        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                    ) {
                        MainTopAppBar(
                            title = stringResource(id = R.string.TitleStockScreen),
                            scrollBehavior = scrollBehavior,
                            onActions = {
                                IconButton(onClick = { vm.onSaveSearchBarVisibility(vm.isQueryEmpty()) })
                                {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = stringResource(R.string.iconContentSearch),
                                    )
                                }
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Menú")
                                }
                                DropdownMenu(
                                    containerColor = MaterialTheme.colorScheme.onSecondary,
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Default.Logout,
                                                contentDescription = null
                                            )
                                        },
                                        text = { Text("Cerrar Sesión") },
                                        onClick = { showDialog = true }
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Default.InsertDriveFile,
                                                contentDescription = null
                                            )
                                        },
                                        text = { Text("Generar PDF") },
                                        onClick = {
                                            onPdfGeneratorClick(
                                                when (vm.state.selectedTabIndex) {
                                                    0 -> true
                                                    1 -> false
                                                    else -> true
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        ) { padding ->
            val state = vm.state
            val tabs = listOf("New Season", "Preview Season")

            LaunchedEffect(state.selectedTabIndex, vm.state.isReadyListenerToRefresh) {
                if (state.selectedTabIndex == 0)
                    vm.init(true, email)
                else
                    vm.init(false, email)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                TabRow(selectedTabIndex = state.selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = state.selectedTabIndex == index,
                            onClick = { vm.setSelectedTabIndex(index) },
                            text = { Text(text = title) },
                        )
                    }
                }
                if (state.lastUpdate.isNotEmpty())
                    Text(
                        modifier = Modifier.padding(8.dp),
                        text = "Última actualización: ${state.lastUpdate}",
                        style = MaterialTheme.typography.bodySmall
                    )
                when (state.selectedTabIndex) {
                    0 -> {
                        ShowSeason(state) { name, id ->
                            vm.onSaveSearchBarVisibility(!vm.isQueryEmpty())
                            onStockClick(name)
                            vm.saveStockId(id)
                        }
                    }

                    1 -> {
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