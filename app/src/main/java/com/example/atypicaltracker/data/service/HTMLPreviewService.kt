package com.example.atypicaltracker.data.service

import com.example.atypicaltracker.domain.model.remote.HTMLApiModel
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface HTMLPreviewService {
    @POST("/preview-html-pdf")
    suspend fun generateHtmlPreview(
        @Body items: List<HTMLApiModel>
    ): Response<ResponseBody>
}