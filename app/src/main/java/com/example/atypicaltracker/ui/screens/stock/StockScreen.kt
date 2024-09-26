package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.atypicaltracker.R
import com.example.atypicaltracker.common.LoadingIndicator
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.ui.theme.DarkGreen
import com.example.atypicaltracker.ui.theme.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onStockClick: (Stock) -> Unit,
    vm: StockViewModel = hiltViewModel()
) {

    var query by remember { mutableStateOf(TextFieldValue("")) }
    var isSearchBarVisible by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    Screen {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            topBar = {
                Box(modifier = Modifier.height(100.dp)) {
                    AnimatedVisibility(
                        visible = isSearchBarVisible,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
                    ) {
                        SearchbarTopBar(
                            query = query,
                            onQueryChange = { newQuery ->
                                query = newQuery
                                vm.filterList(newQuery)
                            },
                            onCleanQuery = {
                                query = TextFieldValue("")
                                vm.filterList(query)
                            },
                            onClose = {
                                isSearchBarVisible = false
                                query = TextFieldValue("")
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
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
                    ) {
                        TopAppBarStock(
                            scrollBehavior = scrollBehavior,
                            onSearchIconClick = { isSearchBarVisible = true }
                        )
                    }
                }
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.secondary
        ) { padding ->
            val state = vm.state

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
                        onStockClick = { onStockClick(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchbarTopBar(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onCleanQuery: () -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester
) {
    Box(
        modifier = Modifier.background(DarkGreen),
        contentAlignment = Alignment.BottomCenter
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp)
                .background(DarkGreen)
                .focusRequester(focusRequester),
            placeholder = { Text(text = "Buscar por artículo...", fontSize = 14.sp) },
            singleLine = true,
            shape = RoundedCornerShape(4.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            trailingIcon = {
                IconButton(onClick = onCleanQuery) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear query")
                }
            },
            leadingIcon = {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to TopBar"
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarStock(
    scrollBehavior: TopAppBarScrollBehavior,
    onSearchIconClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "ATYPICAL: We walk Different",
                color = Color.LightGray,
                fontSize = 18.sp
            )
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(DarkGreen),
        actions = {
            IconButton(onClick = onSearchIconClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = Color.LightGray
                )
            }
        },
    )
}

@Composable
fun StockItem(stock: Stock, onStockClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onStockClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (stock.image.isNotEmpty()) {
            val imageUrl = "https://drive.google.com/uc?export=download&id=${stock.image}"
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(10 / 10f)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .border(3.5.dp, DarkGreen)
            )
        } else {
            LocalImage()
        }
        Text(
            text = stock.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            modifier = Modifier.padding(8.dp),
        )
    }
}

@Composable
fun LocalImage() {
    Image(
        painter = painterResource(id = R.drawable.empyt_image),
        contentDescription = "Empty Image",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .aspectRatio(10 / 10f)
            .clip(MaterialTheme.shapes.extraSmall)
            .border(3.5.dp, DarkGreen)
    )
}



