package com.example.atypicaltracker.ui.theme.screens.stock

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.atypicaltracker.R
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.ui.theme.DarkGreen
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.theme.common.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen() {
    val vm: StockViewModel = viewModel()
    Screen(
    ) {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(
                                text = "ATYPICAL: ",
                                style = styleText()
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = "We walk different",
                                style = styleText()
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(DarkGreen)
                )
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
                items(state.stock, key = { it.id }) {
                    StockItem(stock = it)
                }
            }
        }
    }
}

@Composable
fun StockItem(stock: Stock /*onStockClick: () -> Unit*/) {
    Column(
        /*modifier = Modifier.clickable(onClick = onStockClick)*/
    ) {
        if (stock.image.isNotEmpty()) {
            /*AsyncImage(
                model = ,
                contentDescription =
            )*/
        } else { LocalImage() }
        Text(
            text = stock.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            modifier = Modifier.padding(8.dp)
        )
        Text(
            text = stock.color,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            modifier = Modifier.padding(8.dp)
        )
        Text(
            text = "Stock: ${stock.stock}",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            modifier = Modifier.padding(8.dp)
        )
        Text(
            text = "En producción: ${stock.production}",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            modifier = Modifier.padding(8.dp)
        )
    }
}

/*@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview(showBackground = true)
fun StockScreenPreview() {
    Screen {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = styleText()
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = "We walk different",
                                style = styleText()
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(DarkGreen)
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.secondary
        ) { padding ->
            LoadingIndicator(enabled = false)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(padding)
            ) {

            }
        }
    }
}*/
@Composable
fun LocalImage() {
    Image(
        painter = painterResource(id = R.drawable.empyt_image),
        contentDescription = "Empty Image",
        contentScale = ContentScale.Inside,
        modifier = Modifier
            .fillMaxSize()
            .aspectRatio(10 / 10f)
            .clip(MaterialTheme.shapes.small)
    )
}

@Composable
private fun styleText() = TextStyle(
    color = Color.LightGray,
    fontSize = 18.sp
    /*    shadow = Shadow(
            color = Color.Gray,
            offset = Offset(10f, 15f),
            blurRadius = 8f
        )*/
)

@Composable
@Preview
fun ImagePreview() {
    LocalImage()
}

