package com.example.atypicaltracker.ui.screens.stock.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.ui.theme.DetailStockWhite
import com.example.atypicaltracker.ui.theme.LightGreen200
import com.example.atypicaltracker.ui.theme.LightGreen25
import com.example.atypicaltracker.ui.theme.LightGreen300

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailItem(stock: StockDetail/*,  onClickImage: () -> Unit*/) {
    val brushCardBackground = remember {
        Brush.verticalGradient(
            colors = listOf(LightGreen200, LightGreen200, LightGreen200, LightGreen300)
        )
    }
    var showImageDialog by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                vertical = 2.dp,
                horizontal = 8.dp
            ),
    ) {
        Column(
//        modifier = Modifier.clickable(onClick = onStockClick),
            modifier = Modifier
                .fillMaxSize()
                .background(brush = brushCardBackground),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.BottomStart,
                modifier = Modifier.background(DetailStockWhite)
            ) {
                SetImageStockDetail(
                    image = stock.image,
                    onClickImage = { showImageDialog = true }
                )
                Box(
                    modifier = Modifier
                        .wrapContentHeight()
                        .fillMaxWidth()
                        .background(LightGreen25),
                ) {
                    Text(
                        text = stock.color.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 48.dp, vertical = 4.dp)
                    )
                }

            }
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            ) {
                StockInfo(stock = stock)
            }
            /*
                        Button(
                            onClick = { },
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Add order",
                            )
                        }
            */
        }
        if (showImageDialog && stock.image.isNotEmpty()) {
            BasicAlertDialog(
                onDismissRequest = { showImageDialog = false },
                content = { ZoomableImage(imageUrl = stock.image) }
            )
        }
    }
}

@Preview
@Composable
fun StockDetailItemPreview() {
    val stock = StockDetail(
        id = "A01",
        idStock = "10",
        color = "Verde",
        production = 10,
        stock = 10,
        image = "",
        notDispatched = 0
    )
    StockDetailItem(stock)
}

