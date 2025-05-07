package com.example.atypicaltracker.ui.screens.orders.home

import android.util.Log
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.atypicaltracker.domain.entities.Images
import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.ui.theme.AtypicalTheme
import com.example.atypicaltracker.ui.theme.AtypicalTrackerTheme
import com.example.atypicaltracker.ui.theme.Screen
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetOrderScreen(
//    vm : StockViewModel= hiltViewModel(),
    onBackPressed: () -> Unit = {},
    onSaveOrder: (OrderModel) -> Unit = {},
) {
    val newOrder by remember {
        mutableStateOf(
            OrderModel(
                id = "001",
                clientId = "C01",
                name = "Nombre cliente",
                comments = listOf(),
                userId = "U01",
                deliveryTime = "01/05/2025",
                date = "25/04/2025",
                orderDetail = emptyList(),
                isEmpty = false,
                inProgress = false,
                isFinished = false,
                isPending = true
            )
        )
    }

    val selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var comments by remember { mutableStateOf("") }
    var isSetClient by remember { mutableStateOf(false) }
    var isSetArticles by remember { mutableStateOf(false) }

    Scaffold(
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
                    IconButton(onClick = { onSaveOrder(newOrder) }) {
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
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SetClientBottomSheet(isSetClient) { isSetClient = false }
            SetArticlesBottomSheet(isSetArticles) { isSetArticles = false }

            val paddingComponent = 6.dp
            // Fecha de carga
            Text(
                text = "Fecha de carga:  ${selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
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
                Text(newOrder.name, fontWeight = FontWeight.SemiBold)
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


@Preview
@Composable
fun SetOrderBottomSheetPreview() {
    AtypicalTrackerTheme {
        Screen {
            SetOrderScreen(
                onSaveOrder = { Log.i("SetOrderBottomSheetPreview", "onSaveOrder $it") }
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
fun SetArticlesBottomSheet(enabled: Boolean, onDismissRequest: () -> Unit) {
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
            val contentPadding = 6.dp
            var input by remember { mutableStateOf("") }
            var onSeason by remember { mutableStateOf(false) }
            val articleList = emptyList<OrderDetailModel>()

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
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
                    IconButton(onClick = { /*TODO limpiar busqueda*/ }) {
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
                Text("Modelos:", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                InputChip(
                    selected = onSeason,
                    onClick = { onSeason = !onSeason },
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
            val list = (1..5).map {
                StockModel(
                    id = "S0$it",
                    name = "Articulo $it",
                    image = Images.Empty.url,
                )
            }
            val carouselState =
                rememberCarouselState(itemCount = { list.size }, initialItem = 0)

            HorizontalMultiBrowseCarousel(
                modifier = Modifier
                    .padding(vertical = 16.dp, horizontal = 2.dp),
                state = carouselState,
                preferredItemWidth = 150.dp,
                itemSpacing = 2.dp
            ) { page ->
                Column(
                    modifier = Modifier
                        .clickable(onClick = {/*todo mostrar dialog para colores*/ }),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(150.dp), // 🔁 Reducido para que entre en 100.dp de alto
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = list[page].image,
                            contentDescription = list[page].id,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = list[page].name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}