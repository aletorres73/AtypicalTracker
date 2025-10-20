package com.example.atypicaltracker.ui.screens.orders.home.setorderscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetArticlesBottomSheet(
    state: SetOrderViewModel.UiState,
    enabled: Boolean,
    onQueryChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
    onArticleSelected: (String) -> Unit,
    onSeasonSelected: (Boolean) -> Unit,
    setCurrentName: (String) -> Unit,
    updateOrderDetail: (OrderDetailModel) -> Unit
) {
    val contentPadding = 6.dp
    var input by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var articleSelected by remember { mutableIntStateOf(0) }
    var stockSelected by remember { mutableIntStateOf(0) }
    var idSelected by remember { mutableStateOf("") }

    val itemChips = state.filteredList.ifEmpty { state.articlesList }

    if (enabled) {
        ModalBottomSheet(
            modifier = Modifier.fillMaxSize(),
            containerColor = AtypicalTheme.colorScheme.surfaceVariant,
            onDismissRequest = {
                scope.launch {
                    sheetState.hide()
                    onDismissRequest()
                }
            },
            sheetState = sheetState
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it
                    onQueryChange(it)
                },
                label = { Text("Buscar artículo") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Find client",
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { onQueryChange(String()) }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear query",
                        )
                    }
                },
                singleLine = true,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = contentPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Artículos:", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                InputChip(
                    selected = state.onSeason,
                    onClick = { onSeasonSelected(!state.onSeason) },
                    label = { Text("Temporada actual") },
                    colors = InputChipDefaults.inputChipColors().copy(
                        selectedLabelColor = AtypicalTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = AtypicalTheme.colorScheme.onPrimary,
                        selectedContainerColor = AtypicalTheme.colorScheme.primary,
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Check season",
                        )
                    }
                )
            }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = contentPadding),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(itemChips, key = null) { index, item ->
                    InputChip(
                        selected = item.name == state.currentNameArticle,
                        onClick = {
                            onArticleSelected(item.id)
                            setCurrentName(item.name)
                            articleSelected = index
                        },
                        label = { Text(item.name) },
                        colors = InputChipDefaults.inputChipColors().copy(
                            selectedLabelColor = AtypicalTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = AtypicalTheme.colorScheme.onPrimary,
                            selectedContainerColor = AtypicalTheme.colorScheme.primary,
                        )
                    )
                }
            }
            val carouselState =
                rememberCarouselState(
                    itemCount = { state.detailList.size },
                    initialItem = 0
                )
            LoadingIndicator(state.isLoading)
            Spacer(Modifier.size(25.dp))
            AnimatedVisibility(state.detailList.isNotEmpty() && !state.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = contentPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalMultiBrowseCarousel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.8.dp,
                                color = AtypicalTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        state = carouselState,
                        preferredItemWidth = 150.dp,
                        itemSpacing = 6.dp
                    ) { page ->
                        state.detailList.getOrNull(page)?.let { item ->
                            InfoDetailStock(
                                stockSelected = { stockSelected = page },
                                item = item
                            )
                        }
                    }
                    if (itemChips.isNotEmpty() && stockSelected < state.detailList.size) {
                        val item = state.detailList[stockSelected]
                        Text(
                            item.color,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = contentPadding),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val color = InputChipDefaults.inputChipColors().copy(
                                disabledLabelColor = AtypicalTheme.colorScheme.onSurface,
                                disabledSelectedContainerColor = AtypicalTheme.colorScheme.onPrimaryContainer,
                            )
                            InputChip(
                                enabled = false,
                                selected = true,
                                onClick = { },
                                label = { Text(text = "Stock: ${item.stock}") },
                                colors = color
                            )
                            InputChip(
                                enabled = false,
                                selected = true,
                                onClick = { },
                                label = { Text(text = "En proceso: ${item.production}") },
                                colors = color
                            )
                            InputChip(
                                enabled = false,
                                selected = true,
                                onClick = { },
                                label = { Text(text = "A despachar: ${item.notDispatched}") },
                                colors = color
                            )
                        }

                        HorizontalDivider(
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 16.dp)
                        )
                        Text("CURVA:", style = MaterialTheme.typography.titleMedium)
                        if (state.articlesList.isNotEmpty() && articleSelected < state.articlesList.size) {
                            var articleName by remember { mutableStateOf("") }
                            var articleColor by remember { mutableStateOf("") }
                            var modulesSet by remember { mutableIntStateOf(0) }
                            var quantitySet by remember { mutableIntStateOf(0) }

                            var isExistingModules by remember { mutableStateOf(false) }
                            idSelected = state.detailList[stockSelected].idStock

                            SetModuleDetail(
                                state,
                                articleSelected,
                                colorSelected = state.detailList[stockSelected].color,
                                dataOrderDetail = { color, article, modules, quantity ->
                                    articleColor = color
                                    articleName = article
                                    modulesSet = modules
                                    quantitySet = quantity
                                },
                                isExistingModules = { isExistingModules = it },
                            )

                            Button(
                                onClick = {
                                    updateOrderDetail(
                                        OrderDetailModel(
                                            id = idSelected,
                                            article = articleName,
                                            modules = modulesSet,
                                            color = articleColor,
                                            quantity = quantitySet
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = contentPadding)
                            ) {
                                Text(
                                    if (!isExistingModules) "AGREGAR AL PEDIDO"
                                    else "EDITAR PEDIDO "
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
