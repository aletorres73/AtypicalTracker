package com.example.atypicaltracker.ui.screens.preview

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.atypicaltracker.domain.entities.PdfGenerator
import com.example.atypicaltracker.ui.common.LoadingIndicator
import com.example.atypicaltracker.ui.theme.Screen
import com.example.atypicaltracker.ui.viewmodels.PdfGeneratorViewModel
import com.github.barteksc.pdfviewer.PDFView
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PdfScreen(
    vm: PdfGeneratorViewModel = hiltViewModel()
) {
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var pdfUri by remember { mutableStateOf<Uri?>(null) }

    val state = vm.state.collectAsState()

    fun generateAndShowPdf() {
        isLoading = true
        scope.launch {
            try {
                val pdfStream = PdfGenerator(context).generatePdf(
                    state.value.stockItems,
                    state.value.stockDetails
                )
                val file =
                    File(
                        context.cacheDir,
                        "stock_preview_${System.currentTimeMillis()}.pdf"
                    ).apply {
                        writeBytes(pdfStream.toByteArray())
                    }
                pdfUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
            } catch (e: Exception) {
                Log.e("PDF_ERROR", "Error al generar PDF", e)
            } finally {
                isLoading = false
            }
        }
    }

    fun sharePdf() {
        pdfUri?.let { uri ->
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
    }

    BackHandler {
        isLoading = false
        pdfUri = null
    }

    Screen {
        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { generateAndShowPdf() },
                    enabled = state.value.stockDetails.isNotEmpty() && state.value.stockItems.isNotEmpty()
                ) {
                    Text("Generar pdf")
                }
                LoadingIndicator(enabled = isLoading)
                AnimatedVisibility(visible = !isLoading && pdfUri != null) {
                    Box {
                        AndroidView(
                            factory = { ctx ->
                                PDFView(ctx, null).apply {
                                    fromUri(pdfUri!!)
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
                            onClick = { sharePdf() }
                        ) {
                            Text("Compartir pdf")
                        }
                    }
                }
                AnimatedVisibility(visible = !isLoading && pdfUri == null) {
                    LazyColumn {
                        items(items = state.value.itemPdf) { item ->
                            StockItemRow(item.name, item.color, item.image, item.stock)
                        }
                    }
                }
            }
        }
    }
}