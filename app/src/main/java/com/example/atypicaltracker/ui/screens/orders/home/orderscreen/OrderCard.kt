package com.example.atypicaltracker.ui.screens.orders.home.orderscreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.OrderModel

@Composable
fun OrderCard(order: OrderModel, onClickListener: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable { onClickListener() }
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            InfoText(text = "Pedido:", value = order.id.toString())
            InfoText(text = "Fecha:", value = order.date)
        }
        InfoText(text = "Cliente:", value = order.clientName)
    }
    HorizontalDivider()
}
