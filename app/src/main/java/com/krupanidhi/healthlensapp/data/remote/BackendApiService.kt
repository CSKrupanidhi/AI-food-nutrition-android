package com.krupanidhi.healthlensapp.data.remote

import com.krupanidhi.healthlensapp.data.remote.dto.backend.BackendRequest
import com.krupanidhi.healthlensapp.data.remote.dto.backend.v2.BackendResponseV2
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface BackendApiService {
    @POST("analyze")
    suspend fun analyzeProduct(@Body request: BackendRequest): Response<BackendResponseV2>
}
