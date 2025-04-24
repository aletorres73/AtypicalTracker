package com.example.atypicaltracker.ui.screens.stock.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.domain.model.local.StockDetail

@Composable
fun StockInfo(
    stock: StockDetail,
) {
    val columnModifier = Modifier.padding(8.dp)
    ColumnStockInfo(
        modifier = columnModifier,
        stock = stock,
    )
}

@Composable
private fun ColumnStockInfo(
    modifier: Modifier = Modifier,
    stock: StockDetail,
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp)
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
            HorizontalDivider()
        }
        Spacer(modifier = Modifier.size(8.dp))
        SetLightTraffic(stockDetail = stock.stock)
    }
}

@Composable
fun IconLightTraffic(
    yellowColor: Boolean = false,
    greenColor: Boolean = false,
    redColor: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        TrafficLightCircle(color = Color.Red, isOn = redColor)
        TrafficLightCircle(color = Color.Yellow, isOn = yellowColor)
        TrafficLightCircle(color = Color.Green, isOn = greenColor)
    }
}

@Composable
fun TrafficLightCircle(color: Color, isOn: Boolean) {
    Box(
        modifier = Modifier
            .size(25.dp)
            .background(
                color = if (isOn) color else Color.Transparent,
                shape = CircleShape
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline, // Color del borde
                shape = CircleShape
            )
    )
}

@Composable
fun SetLightTraffic(stockDetail: Int) {
    when (stockDetail) {
        in 0..5 -> {
            IconLightTraffic(redColor = true)
        }

        in 5..10 -> {
            IconLightTraffic(yellowColor = true)
        }

        else -> {
            IconLightTraffic(greenColor = true)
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