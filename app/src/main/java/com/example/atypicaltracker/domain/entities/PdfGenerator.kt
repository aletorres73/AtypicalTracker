package com.example.atypicaltracker.domain.entities

import com.example.atypicaltracker.domain.model.local.StockDetail
import com.example.atypicaltracker.domain.model.local.StockModel
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date

class PdfGenerator {

    fun generatePdf(
        stockItems: List<StockModel>,
        details: List<StockDetail>
    ): ByteArrayOutputStream {
        val outputStream = ByteArrayOutputStream()
        val writer = PdfWriter(outputStream)
        val pdf = PdfDocument(writer)
        val document = Document(pdf)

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
        val table = Table(UnitValue.createPercentArray(floatArrayOf(25f, 15f, 15f, 15f, 30f)))
            .setWidth(UnitValue.createPercentValue(100f))

        // Encabezados de tabla
        table.addHeaderCell("Nombre")
        table.addHeaderCell("Color")
        table.addHeaderCell("Precio")
        table.addHeaderCell("Stock")
        table.addHeaderCell("Imagen")

        // Llenar datos
        stockItems.forEach { item ->
            val itemDetails = details.filter { it.id == item.id }
            itemDetails.forEach { detail ->
                table.addCell(item.name)
                table.addCell(detail.color)
                table.addCell("$${item.price}")
                table.addCell(detail.stock.toString())
                table.addCell(if (detail.image.isNotEmpty()) "✓" else "✗")
            }
        }

        document.add(table)
        document.close()
        return outputStream
    }
}