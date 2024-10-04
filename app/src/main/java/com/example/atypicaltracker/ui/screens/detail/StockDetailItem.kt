package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.data.model.StockDetail

@Composable
fun StockDetailItem(stock: StockDetail /*onStockClick: () -> Unit*/) {
    Column(
//        modifier = Modifier.clickable(onClick = onStockClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SetImageStockDetail(stock.image)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StockInfo(
                stock = stock,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { },
                modifier = Modifier.padding(8.dp),
//                colors = ButtonDefaults.buttonColors()
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Add order",
//                    tint = Color.LightGray,
                )
            }
        }
    }
}
