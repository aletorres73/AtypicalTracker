package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    modifier: Modifier = Modifier,
) {
    val columnModifier = Modifier.padding(8.dp)
    ColumnStockInfo(
        modifier = modifier,
        columnModifier = columnModifier,
        moduleInfo = stock.module,
        stock = stock,
    )
}

@Composable
private fun ColumnStockInfo(
    modifier: Modifier = Modifier,
    columnModifier: Modifier = Modifier,
    stock: StockDetail,
    moduleInfo: Map<String, Int>,
) {
    Column(
        modifier = columnModifier.fillMaxWidth()
    ) {
        val stockInfo = mapOf(
//            Pair("Color: ", stock.color.uppercase()),
            Pair("Stock disponible: ", stock.stock.toString()),
            Pair("En producción: ", stock.production.toString()),
            Pair("A despachar: ", stock.notDispatched.toString()),
            Pair("Precio : $", stock.price.toString())
        )
        for ((key, value) in stockInfo) {
            RowStockInfo {
                StockInfoTitle(text = key)
                Spacer(modifier = Modifier.size(3.dp))
                StockInfoValue(text = value)
            }
        }
        StockInfoTitle(text = "Disposición de la curva")
        RowStockInfo {
            for ((key, value) in moduleInfo) {
                StockInfoTitle(text = "$key:")
                Spacer(modifier = Modifier.size(0.5.dp))
                StockInfoValue(text = "$value")
                Spacer(modifier = Modifier.size(8.dp))
            }
        }
    }
}

@Composable
private fun RowStockInfo(
    modifier: Modifier = Modifier,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.padding(vertical = 0.5.dp),
        verticalAlignment = verticalAlignment,
        content = content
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