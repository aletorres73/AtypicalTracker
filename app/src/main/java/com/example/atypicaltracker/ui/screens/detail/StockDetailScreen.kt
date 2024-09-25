package com.example.atypicaltracker.ui.screens.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp

//@Preview(showBackground = true, widthDp = 200, heightDp = 100)
@Composable
fun StockDetailScreen(
    stockName: String,
    onBack: ()->Unit
){
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = stockName,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
            )
        )
    }

}