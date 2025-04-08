package com.example.atypicaltracker.domain.entities

import android.net.Uri

sealed class PdfGenerationStatus {
    object Idle : PdfGenerationStatus()
    object Generating : PdfGenerationStatus()
    data class Success(val uri: Uri) : PdfGenerationStatus()
    data class Error(val message: String) : PdfGenerationStatus()
}
