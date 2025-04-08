package com.example.atypicaltracker.domain.entities

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.util.Log
import java.io.ByteArrayOutputStream
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfGenerator {

    fun generatePdf(pages: List<List<ItemPdf>>): ByteArrayOutputStream {
        val pdfDocument = PdfDocument()
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val headerPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        pages.forEachIndexed { pageIndex, items ->
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            var y = 50

            // Título
            canvas.drawText(
                "Reporte de stock - $date",
                pageInfo.pageWidth / 2f,
                y.toFloat(),
                titlePaint
            )
            y += 40

            // Encabezados de tabla
            val startX = 40
            val columnSpacing = 150
            canvas.drawText("Modelo", startX.toFloat(), y.toFloat(), headerPaint)
            canvas.drawText("Color", (startX + columnSpacing).toFloat(), y.toFloat(), headerPaint)
            canvas.drawText(
                "Stock",
                (startX + 2 * columnSpacing).toFloat(),
                y.toFloat(),
                headerPaint
            )
            canvas.drawText(
                "Imagen",
                (startX + 3 * columnSpacing).toFloat(),
                y.toFloat(),
                headerPaint
            )

            y += 30

            items.forEach { item ->
                canvas.drawText(item.name, startX.toFloat(), y.toFloat(), paint)
                canvas.drawText(item.color, (startX + columnSpacing).toFloat(), y.toFloat(), paint)
                canvas.drawText(
                    item.stock.toString(),
                    (startX + 2 * columnSpacing).toFloat(),
                    y.toFloat(),
                    paint
                )

                val bitmap = loadOptimizedBitmap(item.image)
                bitmap?.let {
                    val imageRect = Rect(
                        (startX + 3 * columnSpacing),
                        y - 20,
                        (startX + 3 * columnSpacing + 80),
                        y + 60
                    )
                    canvas.drawBitmap(it, null, imageRect, null)
                    it.recycle()
                }

                y += 80

                // Salto de página si se pasa del límite
                if (y > 780) {
                    pdfDocument.finishPage(page)
                    return@forEachIndexed
                }
            }

            pdfDocument.finishPage(page)
        }

        val outputStream = ByteArrayOutputStream()
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        return outputStream
    }

    private fun loadOptimizedBitmap(imageUrl: String): Bitmap? {
        return try {
            val input = URL(imageUrl).openStream()
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = false
                inPreferredConfig = Bitmap.Config.RGB_565
                inSampleSize = 4
            }
            Log.i("PdfGenerator", "Image URL: $imageUrl")
            BitmapFactory.decodeStream(input, null, options)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
