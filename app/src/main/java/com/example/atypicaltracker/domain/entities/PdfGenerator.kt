package com.example.atypicaltracker.domain.entities

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.Log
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date

class PdfGenerator(private val context: Context) {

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
        stockItems.forEach { stock ->
            details.forEach { detail ->
                if (stock.id == detail.id)
                    addItemToTable(stock, detail, table)
            }
        }

        document.add(table)

        document.close()


        return@withContext outputStream
    }

    // Configuración común para celdas de texto
    private fun createCenteredCell(content: String): Cell {
        return Cell().add(Paragraph(content).setTextAlignment(TextAlignment.CENTER))
            .setVerticalAlignment(VerticalAlignment.MIDDLE)
            .setHorizontalAlignment(HorizontalAlignment.CENTER)
    }

    private suspend fun addItemToTable(
        item: StockModel,
        detail: StockDetail,
        table: Table
    ) = coroutineScope {
        val deferredImage = async {
            loadImageFromUrl(context, detail.image)?.let { createPdfImage(it) }
        }

        table.addCell(createCenteredCell(item.name))
        table.addCell(createCenteredCell(detail.color))
        table.addCell(createCenteredCell(detail.stock.toString()))

        val imageCell = Cell()
            .setVerticalAlignment(VerticalAlignment.MIDDLE)
            .setHorizontalAlignment(HorizontalAlignment.CENTER)

        deferredImage.await()?.let {
            imageCell.add(it)
        } ?: imageCell.add(Paragraph("Sin imagen").setTextAlignment(TextAlignment.CENTER))

        table.addCell(imageCell)
    }


    private suspend fun loadImageFromUrl(context: Context, imageURl: String): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val url = if (imageURl.isEmpty() || imageURl == "Sin Imagen")
                    "https://firebasestorage.googleapis.com/v0/b/atypicaltracker.appspot.com/o/Common%2Fempyt_image.png?alt=media&token=eb0f4df3-b34b-4b7d-8358-65006a46c1b1"
                else imageURl

                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .build()

                val result = imageLoader.execute(request).drawable
                Log.i("PDF_IMAGE", "Imagen cargada")
                (result as? BitmapDrawable)?.bitmap
            } catch (e: Exception) {
                Log.e("PDF_IMAGE", "Error cargando imagen", e)
                null
            }
        }

    private fun createPdfImage(
        bitmap: Bitmap,
        quality: Int = 50 // Reducimos calidad
    ): Image? {
        return try {
            val stream = ByteArrayOutputStream().use { bos ->
                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    quality,
                    bos
                ) // WebP tiene mejor compresión
                bos.toByteArray()
            }

            ImageDataFactory.create(stream).let { imageData ->
                Image(imageData).apply {
                    setWidth(UnitValue.createPercentValue(50f)) // Reducimos tamaño en el PDF
                    setHeight(UnitValue.createPercentValue(50f))
                }
            }
        } catch (e: Exception) {
            Log.e("PDF_IMAGE", "Error al procesar imagen", e)
            null
        }
    }
}