package com.example.atypicaltracker.ui.screens.stock.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.model.local.isIncomplete
import com.example.atypicaltracker.ui.common.AlertDialogCommon
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.screens.navigation.NavigationBottomBar
import com.example.atypicaltracker.ui.screens.user.DataUser
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.StockViewModel
import kotlinx.coroutines.launch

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
    var completeDataUser by remember { mutableStateOf(false) }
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

    CompleteDataUserBottomSheet(completeDataUser, email) { completeDataUser = false }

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
        ShowOverlay(showOverlay) { completeDataUser = true }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteDataUserBottomSheet(
    completeDataUser: Boolean,
    userEmail: String,
    onDismissRequest: () -> Unit
) {
    if (completeDataUser) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        )
        val scope = rememberCoroutineScope()

        var name by remember { mutableStateOf("") }
        var lastName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf(userEmail) }
        var rol by remember { mutableStateOf("") }

        ModalBottomSheet(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 1200.dp),
            containerColor = AtypicalTheme.colorScheme.surfaceVariant,
            sheetState = sheetState,
            onDismissRequest = {
                scope.launch { sheetState.hide() }
                onDismissRequest()
            },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Completar datos de usuario:",
                    style = MaterialTheme.typography.titleMedium,
                )
                DataUser(
                    paddingValues = PaddingValues(horizontal = 8.dp),
                    name = name,
                    lastName = lastName,
                    email = email,
                    rol = rol,
                    onNameChange = { name = it },
                    onLastNameChange = { lastName = it },
                    onEmailChange = { email = it },
                    onRolChange = { rol = it },
                )
                Button(
                    onClick = {
/*                        scope.launch { sheetState.hide() }
                        onDismissRequest()*/
                    },
                ) {
                    Text("Actualizar información")
                }
            }

        }
    }
}


