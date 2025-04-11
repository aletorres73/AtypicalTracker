package com.example.atypicaltracker.data.service

import androidx.annotation.Keep
import com.example.atypicaltracker.domain.entities.ItemPdf
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

@Keep
interface PdfApiService {
    @POST("generate-pdf")
    suspend fun generatePdf(
        @Body items: List<ItemPdf>
    ): Response<ResponseBody>
}
