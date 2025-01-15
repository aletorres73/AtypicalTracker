package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.data.model.StockDetail

@Composable
fun StockInfo(
    stock: StockDetail,
) {
    val columnModifier = Modifier.padding(8.dp)
    ColumnStockInfo(
        columnModifier = columnModifier,
        stock = stock,
    )
}

@Composable
private fun ColumnStockInfo(
    columnModifier: Modifier = Modifier,
    stock: StockDetail,
) {
    Column(
        modifier = columnModifier.padding(horizontal = 8.dp)
    ) {
        val stockInfo = mapOf(
            Pair("Stock disponible: ", stock.stock.toString()),
            Pair("En producción: ", stock.production.toString()),
            Pair("A despachar: ", stock.notDispatched.toString()),
        )
        for ((key, value) in stockInfo) {
            RowStockInfo(modifier = Modifier.padding(vertical = 2.dp)) {
                StockInfoTitle(text = key)
                StockInfoValue(text = value)
            }
            Divider()
        }
    }
}

@Composable
fun RowStockInfo(
    modifier: Modifier = Modifier,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Absolute.SpaceBetween,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement,
        content = content,
        modifier = modifier
            .fillMaxWidth()
    )
}

@Composable
fun StockInfoTitle(text: String = String()) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
fun StockInfoValue(text: String = String()) {
    Text(
        text = text,
        fontSize = 15.sp,
    )
}