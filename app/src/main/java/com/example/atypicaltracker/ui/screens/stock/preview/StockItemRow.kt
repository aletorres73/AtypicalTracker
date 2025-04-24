package com.example.atypicaltracker.ui.screens.stock.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun StockItemRow(
    name: String,
    color: String,
    image: String,
    stock: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen
            AsyncImage(
                model = image,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )

            Spacer(Modifier.width(16.dp))

            // Contenido: nombre + tabla de módulos
            Column(modifier = Modifier.weight(1f)) {
                // Nombre
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                // Encabezado de tabla
                val rowModifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                val horizontalArrangement = Arrangement.SpaceBetween
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = horizontalArrangement
                ) {
                    Text("Color", fontWeight = FontWeight.SemiBold)
                    Text("Stock", fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = horizontalArrangement
                ) {
                    Text(color, fontWeight = FontWeight.Normal)
                    Text("$stock", fontWeight = FontWeight.Normal)
                }
            }
        }
    }
}
