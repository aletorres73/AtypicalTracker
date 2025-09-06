package com.example.atypicaltracker.ui.screens.stock.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.R
import com.example.atypicaltracker.ui.common.MainTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockTopBar(
    isSearchBarVisible: Boolean,
    query: TextFieldValue,
    scrollBehavior: TopAppBarScrollBehavior,
    onShowDialog: (Boolean) -> Unit,
    onCloseSearchBar: () -> Unit,
    onQueryChangeSearchBar: (TextFieldValue) -> Unit,
    onSaveSearchBarVisibility: () -> Unit,
    onCleanQuerySearchBar: () -> Unit,
    onPdfGeneratorClick: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var menuExpanded by remember { mutableStateOf(false) }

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
                    onQueryChangeSearchBar(newQuery)
                },
                onCleanQuery = { onCleanQuerySearchBar() },
                onClose = { onCloseSearchBar() },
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
                    IconButton(onClick = { onSaveSearchBarVisibility() })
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
                            onClick = {
                                onShowDialog(true)
                                menuExpanded = false
                            }
                        )
//                        DropdownMenuItem(
//                            leadingIcon = {
//                                Icon(
//                                    imageVector = Icons.AutoMirrored.Default.InsertDriveFile,
//                                    contentDescription = null
//                                )
//                            },
//                            text = { Text("Generar PDF") },
//                            onClick = { onPdfGeneratorClick() }
//                        )
                    }
                }
            )
        }
    }
}