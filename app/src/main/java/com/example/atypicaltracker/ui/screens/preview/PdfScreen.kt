package com.example.atypicaltracker.ui.screens.preview

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ShareCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.entities.PdfGenerationStatus
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.common.MainTopAppBar
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.viewmodels.PdfGeneratorViewModel
import com.github.barteksc.pdfviewer.PDFView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfScreen(
    isOnSeaseon: Boolean,
    vm: PdfGeneratorViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state = vm.state.collectAsState()
    val pdfStatus = vm.pdfStatus.collectAsState()

    BackHandler {
        vm.resetPdfStatus()
    }

    LaunchedEffect(Unit) { vm.init(isOnSeaseon) }

    Screen {
        Scaffold(
            topBar = {
                MainTopAppBar(
                    title = "Generar Reporte Stock",
                    isNavigationOn = true,
                    onBack = { onBack() },
                    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { vm.generatePdf(context) },
                    enabled = state.value.stockDetails.isNotEmpty() && state.value.stockItems.isNotEmpty()
                ) {
                    Text("Generar pdf")
                }

                when (val status = pdfStatus.value) {
                    is PdfGenerationStatus.Generating -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Text("Generando PDF, por favor espere…")
                        }
                    }

                    is PdfGenerationStatus.Success -> {
                        val uri = status.uri
                        Box {
                            AndroidView(
                                factory = { ctx ->
                                    PDFView(ctx, null).apply {
                                        fromUri(uri)
                                            .enableSwipe(true)
                                            .load()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .align(Alignment.TopCenter)
                                    .padding(16.dp)
                            )
                            Button(
                                modifier = Modifier.align(Alignment.BottomCenter),
                                onClick = {
                                    val shareIntent = ShareCompat.IntentBuilder(context)
                                        .setType("application/pdf")
                                        .setStream(uri)
                                        .setChooserTitle("Compartir reporte de stock")
                                        .createChooserIntent()
                                        .apply {
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                    context.startActivity(shareIntent)
                                }
                            ) {
                                Text("Compartir pdf")
                            }
                        }
                    }

                    is PdfGenerationStatus.Error -> {
                        Text("Ocurrió un error: ${status.message}", color = Color.Red)
                    }

                    PdfGenerationStatus.Idle -> {
                        LoadingIndicator(state.value.isLoading)
                        LazyColumn {
                            items(items = state.value.itemsPdf, key = { it.id }) { item ->
                                StockItemRow(item.name, item.color, item.image, item.stock)
                            }
                        }
                    }
                }
            }
        }
    }
}
