package com.example.atypicaltracker.ui.screens.preview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavDeepLinkRequest.Builder.Companion.fromUri
import com.example.atypicaltracker.ui.theme.Screen
import com.pdfview.PDFView

@Composable
fun PdfScreen() {
    var isPdfButtonPressed by remember { mutableStateOf(false) }
    val pdfUri = null

    Screen {
        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(onClick = { isPdfButtonPressed = !isPdfButtonPressed }) {
                    Text("Generar pdf")
                }
                AnimatedVisibility(isPdfButtonPressed) {
                    pdfUri?.let { uri ->
                        AndroidView(
                            factory = { context ->
                                PDFView(context, null).apply {
                                    fromUri(uri).build()
                                    show()
                                }
                            }
                        )
                    } ?: run {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PdfScreenPreview() {
    PdfScreen()
}