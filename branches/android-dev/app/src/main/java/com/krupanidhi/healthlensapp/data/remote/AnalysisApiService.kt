package com.krupanidhi.healthlensapp.data.remote

import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeRequest
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AnalysisApiService {
    @POST("analyze-barcode")
    suspend fun analyzeBarcode(@Body request: AnalyzeBarcodeRequest): Response<AnalyzeBarcodeResponse>
}
