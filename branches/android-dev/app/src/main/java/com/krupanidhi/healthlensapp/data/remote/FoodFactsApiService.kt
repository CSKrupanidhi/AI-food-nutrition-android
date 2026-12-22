package com.krupanidhi.healthlensapp.data.remote

import com.krupanidhi.healthlensapp.data.remote.dto.FoodFactsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface FoodFactsApiService {
    @GET("product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String
    ): Response<FoodFactsResponse>
}
