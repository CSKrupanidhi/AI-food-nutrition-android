package com.krupanidhi.healthlensapp.data.repository

import android.util.Log
import com.krupanidhi.healthlensapp.data.models.Product
import com.krupanidhi.healthlensapp.data.remote.FoodFactsApiService
import com.krupanidhi.healthlensapp.data.remote.dto.toProduct
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository

class FoodRepositoryImpl(private val apiService: FoodFactsApiService) : FoodRepository {

    override suspend fun getProductByBarcode(barcode: String): Product? {
        return try {
            Log.d("FoodRepository", "Fetching product for barcode: $barcode")
            val response = apiService.getProduct(barcode)

            if (response.isSuccessful) {
                val responseBody = response.body()
                if (responseBody?.status == 1 && responseBody.product != null) {
                    Log.d("FoodRepository", "Product found: ${responseBody.product.productName}")
                    responseBody.product.toProduct()
                } else {
                    Log.w("FoodRepository", "Product not found for barcode: $barcode. Status: ${responseBody?.status}")
                    null // Explicitly return null for status 0 or null product
                }
            } else {
                Log.e("FoodRepository", "API call failed with code: ${response.code()}")
                null // API error
            }
        } catch (e: Exception) {
            Log.e("FoodRepository", "Network or parsing error", e)
            null // Network or other exception
        }
    }
}
