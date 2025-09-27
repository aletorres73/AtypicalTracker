package com.example.atypicaltracker.ui.screens.orders.home.setorderscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel

@Composable
fun SetModuleDetail(
    state: SetOrderViewModel.UiState,
    articleSelected: Int,
    colorSelected: String,
    dataOrderDetail: (color: String, article: String, modules: Int, quantitty: Int) -> Unit,
    isExistingModules: (Boolean) -> Unit
) {
    val articleList = state.articlesList[articleSelected]

    // Estado mutable para módulos
    var modules by remember { mutableIntStateOf(0) }
    var existingModules by remember { mutableIntStateOf(0) }
    val checkArticle =
        state.newOrder.orderDetail.find { it.article == articleList.name && it.color == colorSelected }
    // Buscamos módulos existentes de manera segura
    LaunchedEffect(checkArticle, state.newOrder) {

        existingModules = checkArticle?.modules ?: 0
        modules = existingModules
        isExistingModules(existingModules > 0)
    }

    // Cálculo reactivo de pares totales
    val totalPairs = articleList.module.values.sumOf { it * modules }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            articleList.module.forEach { (size, count) ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(35.dp)
                            .border(
                                2.dp,
                                AtypicalTheme.colorScheme.primary,
                                RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(size, fontWeight = FontWeight.Bold)
                    }
                    Text((count * modules).toString())
                }
            }
        }

        Text("TOTAL PARES: $totalPairs", style = MaterialTheme.typography.titleMedium)
        Text("MÓDULOS:", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { if (modules > 0) modules-- }
            ) {
                Text("-", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            Text(
                modules.toString(),
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .weight(4f)
                    .background(AtypicalTheme.colorScheme.onPrimary, RoundedCornerShape(8.dp)),
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold
            )
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { modules++ }
            ) {
                Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
    }

    // Llamada segura y eficiente
    LaunchedEffect(modules) {
        dataOrderDetail(colorSelected, articleList.name, modules, totalPairs)
    }
}
