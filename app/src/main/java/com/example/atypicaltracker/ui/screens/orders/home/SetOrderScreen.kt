package com.example.atypicaltracker.ui.screens.orders.home

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.atypicaltracker.domain.entities.Images
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetOrderScreen(
    vm: SetOrderViewModel = hiltViewModel(),
    onBackPressed: () -> Unit = {},
) {
    val state = vm.state.collectAsState()

    var comments by remember { mutableStateOf("") }
    var isSetClient by remember { mutableStateOf(false) }
    var isSetArticles by remember { mutableStateOf(true) }

    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Nuevo pedido", fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { onBackPressed(/*todo: verification dialog*/) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to order screen",
                        )
                    }
                },
                actions = {
                    Text(
                        "Enviar",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        vm.checkOrder()
                        if (state.value.newOrder.isComplete) {
                            scope.launch {
                                snackBarHostState.showSnackbar(
                                    message = "Pedido enviado",
                                    withDismissAction = true
                                )
                                Log.i("SetOrderScreen", "order complete: ${state.value.newOrder}")
                            }
                        } else {
                            scope.launch {
                                snackBarHostState.showSnackbar(
                                    message = "Pedido incompleto",
                                    withDismissAction = true
                                )
                                Log.w(
                                    "SetOrderScreen",
                                    "order not complete: ${state.value.newOrder}"
                                )
                            }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send order"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SetClientBottomSheet(isSetClient) { isSetClient = false }
            SetArticlesBottomSheet(
                state,
                isSetArticles,
                onQueryChange = { vm.filterArticleList(it) },
                onDismissRequest = { isSetArticles = false },
                onArticleSelected = { vm.getStockById(it) },
                onSeasonSelected = { vm.setOnSeason(it) },
                setCurrentName = { vm.setCurrentName(it) },
                updateOrderDetail = { vm.upsertOrder(it, false) }
            )

            val paddingComponent = 6.dp
            // Fecha de carga
            Text(
                text = "Fecha de carga:  ${state.value.newOrder.date}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(paddingComponent)
            )
            // Seleccionar Cliente
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingComponent),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Razón Social:")
                Text(state.value.newOrder.clientName, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { isSetClient = true }) {
                    Icon(
                        imageVector = Icons.Filled.AddCircleOutline,
                        contentDescription = "add client"
                    )
                }
            }
            HorizontalDivider(color = AtypicalTheme.colorScheme.surfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingComponent),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Articulos:")
                IconButton(onClick = { isSetArticles = true }) {
                    Icon(
                        imageVector = Icons.Filled.AddCircleOutline,
                        contentDescription = "add client"
                    )
                }
            }
            //todo Listado de articulos seleccionados
            LazyColumn(
                modifier = Modifier
                    .padding(horizontal = paddingComponent)
            ) {
                items(items = state.value.newOrder.orderDetail, key = { it.id }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(it.article)
                            Text("| ${it.color}")
                            Text("| (${it.modules})")
                        }
                        IconButton(onClick = { vm.upsertOrder(it, true) }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = "clear")
                        }

                    }
                }
            }


            HorizontalDivider(color = AtypicalTheme.colorScheme.surfaceVariant)
            // Comentarios
            OutlinedTextField(
                value = comments,
                onValueChange = { comments = it },
                label = { Text("Comentarios") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingComponent),
                singleLine = false,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors().copy(
                    focusedTextColor = AtypicalTheme.colorScheme.onPrimary,
                    focusedLabelColor = AtypicalTheme.colorScheme.surface,
                    unfocusedTextColor = AtypicalTheme.colorScheme.surfaceVariant,
                    unfocusedLabelColor = AtypicalTheme.colorScheme.surfaceVariant,
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetClientBottomSheet(enabled: Boolean, onDismissRequest: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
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
            var input by remember { mutableStateOf("") }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Razón Social") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Find client",
                    )
                }

            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetArticlesBottomSheet(
    state: State<SetOrderViewModel.UiState>,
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
                    selected = state.value.onSeason,
                    onClick = { onSeasonSelected(!state.value.onSeason) },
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
                itemsIndexed(state.value.articlesList, key = null) { index, item ->
                    InputChip(
                        selected = item.name == state.value.currentNameArticle,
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
                    itemCount = { state.value.detailList.size },
                    initialItem = 0
                )
            LoadingIndicator(state.value.isLoading)
            Spacer(Modifier.size(25.dp))
            AnimatedVisibility(state.value.detailList.isNotEmpty() && !state.value.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = contentPadding),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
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
                        itemSpacing = 3.dp
                    ) { page ->
                        InfoDetailStock(stockSelected = { stockSelected = page }, page, state)
                    }
                    if (state.value.detailList.isNotEmpty() || stockSelected < state.value.detailList.size) {
                        Text(
                            state.value.detailList[stockSelected].color,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider(
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 16.dp)
                        )
                        Text("CURVA:", style = MaterialTheme.typography.titleMedium)
                        if (state.value.articlesList.isNotEmpty() && articleSelected < state.value.articlesList.size) {
                            var articleName by remember { mutableStateOf("") }
                            var articleColor by remember { mutableStateOf("") }
                            var modulesSet by remember { mutableIntStateOf(0) }
                            var isExistingModules by remember { mutableStateOf(false) }
                            idSelected = state.value.detailList[stockSelected].idStock

                            SetModuleDetail(
                                state,
                                articleSelected,
                                colorSelected = state.value.detailList[stockSelected].color,
                                dataOrderDetail = { color, article, modules ->
                                    articleColor = color
                                    articleName = article
                                    modulesSet = modules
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
                                            color = articleColor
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

@Composable
private fun InfoDetailStock(
    stockSelected: () -> Unit,
    page: Int,
    state: State<SetOrderViewModel.UiState>
) {
    Column(
        modifier = Modifier
            .clickable(onClick = { stockSelected() }),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(150.dp), // Reducido para que entre en 100.dp de alto
            contentAlignment = Alignment.Center
        ) {
            val image = state.value.detailList[page].image
            val imageItem =
                if (image == "Sin imagen") Images.Empty.url else image
            AsyncImage(
                model = imageItem,
                contentDescription = "set order detail image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = state.value.detailList[page].color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SetModuleDetail(
    state: State<SetOrderViewModel.UiState>,
    articleSelected: Int,
    colorSelected: String,
    dataOrderDetail: (color: String, article: String, modules: Int) -> Unit,
    isExistingModules: (Boolean) -> Unit
) {
    val articleList = state.value.articlesList[articleSelected]

    // Estado mutable para módulos
    var modules by remember { mutableIntStateOf(0) }
    var existingModules by remember { mutableIntStateOf(0) }
    val checkArticle =
        state.value.newOrder.orderDetail.find { it.article == articleList.name && it.color == colorSelected }
    // Buscamos módulos existentes de manera segura
    LaunchedEffect(checkArticle, state.value.newOrder) {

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
        dataOrderDetail(colorSelected, articleList.name, modules)
    }
}
