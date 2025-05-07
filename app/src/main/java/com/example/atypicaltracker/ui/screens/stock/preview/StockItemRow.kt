package com.example.atypicaltracker.ui.screens.stock.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.atypicaltracker.ui.theme.AtypicalTheme

@Composable
fun StockItemRow(
    modifier: Modifier = Modifier,
    name: String,
    color: String = "",
    image: String,
    stock: Int = 0,
    production: Int = 0,
    notDispatched: Int = 0,
    contentScale: ContentScale = ContentScale.Crop,
    cardColor: CardColors = CardDefaults.cardColors(AtypicalTheme.colorScheme.surfaceVariant),
    imageModifier: Modifier = Modifier
        .size(120.dp)
        .clip(CircleShape),
    textStyle: TextStyle = MaterialTheme.typography.bodySmall,
    addContent: @Composable () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp),
        colors = cardColor,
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
                contentScale = contentScale,
                modifier = imageModifier
            )
            Spacer(Modifier.width(16.dp))
            // Contenido: nombre + tabla de módulos
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                // Nombre
                Row {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (color.isNotEmpty()) {
                        Spacer(Modifier.width(48.dp))
                        Text(
                            text = color,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                addContent()
                // Encabezado de tabla
                val rowModifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                Row(
                    modifier = rowModifier,
                ) {
                    val weight = 1f
                    if (stock != 0)
                        Column(modifier = Modifier.weight(weight)) {
                            Text("Stock", fontWeight = FontWeight.SemiBold, style = textStyle)
                            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
                            Text("$stock", fontWeight = FontWeight.Normal, style = textStyle)
                        }
                    if (production != 0)
                        Column(modifier = Modifier.weight(weight)) {
                            Text("Producción", fontWeight = FontWeight.SemiBold, style = textStyle)
                            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
                            Text(
                                "$production ",
                                fontWeight = FontWeight.Normal,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    if (notDispatched != 0)
                        Column(modifier = Modifier.weight(weight)) {
                            Text("A despachar", fontWeight = FontWeight.SemiBold, style = textStyle)
                            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
                            Text(
                                "$notDispatched",
                                fontWeight = FontWeight.Normal,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                }
            }
        }
    }
}
