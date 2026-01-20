package com.krupanidhi.healthlensapp.data.repository

import com.krupanidhi.healthlensapp.data.models.Product
import com.krupanidhi.healthlensapp.data.remote.FoodFactsApiService
import com.krupanidhi.healthlensapp.data.remote.dto.toProduct
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository

class FoodRepositoryImpl(private val apiService: FoodFactsApiService) : FoodRepository {

    override suspend fun getProductByBarcode(barcode: String): Product? {
        return try {
            val response = apiService.getProduct(barcode)
            if (response.isSuccessful && response.body()?.status == 1) {
                // Use the mapper function to convert the DTO to our domain model
                response.body()?.product?.toProduct()
            } else {
                null // Product not found or API error
            }
        } catch (e: Exception) {
            // Handle exceptions like no internet connection gracefully
            null
        }
    }
}
