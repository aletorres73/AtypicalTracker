package com.example.atypicaltracker.domain.entities

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.layout.properties.VerticalAlignment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date

class PdfGenerator(private val context: Context) {
    // Usamos CoroutineScope para manejar operaciones asíncronas
    private val scope = CoroutineScope(Dispatchers.IO + Job())

    suspend fun generatePdf(
        stockItems: List<StockModel>,
        details: List<StockDetail>
    ): ByteArrayOutputStream = withContext(Dispatchers.IO) {
        val outputStream = ByteArrayOutputStream()
        val writer = PdfWriter(outputStream)
        val pdf = PdfDocument(writer)
        val document = Document(pdf).apply {
            setMargins(20f, 20f, 20f, 20f)
        }

        // Cabecera
        document.add(
            Paragraph("Reporte de Stock")
                .setFontSize(18f)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
        )

        document.add(
            Paragraph("Fecha: ${SimpleDateFormat("dd/MM/yyyy").format(Date())}")
                .setTextAlignment(TextAlignment.CENTER)
        )

        // Tabla principal
        val table = Table(UnitValue.createPercentArray(floatArrayOf(25f, 15f, 15f, 30f)))
//            .setWidth(UnitValue.createPercentValue(100f))
//            .setHeight(UnitValue.createPercentValue(100f))

        // Encabezados de tabla
        table.addHeaderCell("Articulo").setBold()
        table.addHeaderCell("Color").setBold()
        table.addHeaderCell("Stock").setBold()
        table.addHeaderCell("Imagen").setBold()

        // Llenar datos
        stockItems.forEach { item ->
            addItemToTable(item, details, table)
        }

        document.add(table)

        document.close()


        return@withContext outputStream
    }

    private suspend fun addItemToTable(
        item: StockModel,
        details: List<StockDetail>,
        table: Table
    ) {
        val itemDetails = details.filter { it.id == item.id }

        itemDetails.forEach { detail ->
            // Procesamiento en paralelo para imágenes
            val imageJob = scope.async {
                loadImageFromUrl(context)?.let { createPdfImage(it) }
            }

            // Configuración común para celdas de texto
            fun createCenteredCell(content: String): Cell {
                return Cell().add(Paragraph(content).setTextAlignment(TextAlignment.CENTER))
                    .setVerticalAlignment(VerticalAlignment.MIDDLE)
                    .setHorizontalAlignment(HorizontalAlignment.CENTER)
            }

            // Añadir celdas con alineación central
            table.addCell(createCenteredCell(item.name))
            table.addCell(createCenteredCell(detail.color))
            table.addCell(createCenteredCell(detail.stock.toString()))

            // Celda de imagen con alineación central
            val imageCell = Cell()
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)

            imageJob.await()?.let {
                imageCell.add(it.setHorizontalAlignment(HorizontalAlignment.CENTER))
            } ?: imageCell.add(Paragraph("Sin imagen").setTextAlignment(TextAlignment.CENTER))

            table.addCell(imageCell)
        }
    }


    private suspend fun loadImageFromUrl(/*url: String, */context: Context): ImageBitmap? {
        val url =
            "https://firebasestorage.googleapis.com/v0/b/atypicaltracker.appspot.com/o/Common%2Fempyt_image.png?alt=media&token=eb0f4df3-b34b-4b7d-8358-65006a46c1b1"

        return try {
            val imageLoader = ImageLoader(context)
            imageLoader.execute(
                ImageRequest.Builder(context)
                    .data(url)
                    .build()
            ).drawable?.toBitmap()?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    private fun createPdfImage(
        bitmap: ImageBitmap,
        quality: Int = 90
    ): Image? {
        return try {
            val stream = ByteArrayOutputStream().use { bos ->
                // 1. Convertir ImageBitmap a Bitmap y comprimir
                bitmap.asAndroidBitmap().compress(
                    Bitmap.CompressFormat.JPEG, // Mejor rendimiento que PNG
                    quality.coerceIn(1, 100),
                    bos
                )
                bos.toByteArray()
            }

            // 2. Crear imagen PDF con manejo de recursos
            ImageDataFactory
                .create(stream)
                .let { imageData ->
                    Image(imageData).apply {
                        setWidth(UnitValue.createPercentValue(70f))
                        setHeight(UnitValue.createPercentValue(70f))
                    }
                }
        } catch (e: Exception) {
            Log.e("PDF_IMAGE", "Error al procesar imagen", e)
            null // Devuelve null para manejar el fallo elegantemente
        }
    }
}