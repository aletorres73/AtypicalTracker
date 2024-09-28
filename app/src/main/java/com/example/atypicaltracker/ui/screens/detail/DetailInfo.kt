package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.data.model.StockDetail

@Composable
fun StockInfo(stock: StockDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
    ) {
        RowStockInfo(
            stock = stock,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
        )
    }
}

@Composable
private fun RowStockInfo(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    stock: StockDetail
) {
    Row(
        modifier = modifier,
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement
    ) {
        StockInfoTitle(text = "Color: ")
        StockInfoValue(text = stock.color.uppercase())
    }
    Row(
        modifier = modifier,
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement
    ) {
        StockInfoTitle(text = "Stock disponible: ")
        StockInfoValue(text = stock.stock.toString())
    }
    Row(
        modifier = modifier,
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement
    ) {
        StockInfoTitle(text = "En producción: ")
        StockInfoValue(text = stock.production.toString())

    }
    Row(
        modifier = modifier,
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement
    ) {
        StockInfoTitle(text = "A despachar: ")
        StockInfoValue(text = stock.notDispatched.toString())
    }
}

@Composable
fun StockInfoTitle(text: String = String()) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = Color.LightGray
    )
}

@Composable
fun StockInfoValue(text: String = String()) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = Color.LightGray
    )
}