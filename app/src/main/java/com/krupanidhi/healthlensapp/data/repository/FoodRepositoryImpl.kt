package com.krupanidhi.healthlensapp.data.repository

import android.util.Log
import com.krupanidhi.healthlensapp.data.models.Product
import com.krupanidhi.healthlensapp.data.remote.FoodFactsApiService
import com.krupanidhi.healthlensapp.data.remote.dto.toProduct
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository

class FoodRepositoryImpl(private val apiService: FoodFactsApiService) : FoodRepository {

    // Simple in-memory cache. In a larger app, this might be a database (Room).
    private val productCache = mutableMapOf<String, Product>()

    override suspend fun getProductByBarcode(barcode: String): Product? {
        // First, check if the product is already in our cache.
        if (productCache.containsKey(barcode)) {
            Log.d("FoodRepository", "Returning cached product for barcode: $barcode")
            return productCache[barcode]
        }

        // If not in cache, fetch from the network.
        return try {
            Log.d("FoodRepository", "Fetching product from network for barcode: $barcode")
            val response = apiService.getProduct(barcode)

            if (response.isSuccessful) {
                val responseBody = response.body()
                if (responseBody?.status == 1 && responseBody.product != null) {
                    val product = responseBody.product.toProduct()
                    Log.d("FoodRepository", "Product found: ${product.name}")
                    // Save the successful result to the cache before returning.
                    productCache[barcode] = product
                    product
                } else {
                    Log.w("FoodRepository", "Product not found via API for barcode: $barcode. Status: ${responseBody?.status}")
                    null
                }
            } else {
                Log.e("FoodRepository", "API call failed with code: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("FoodRepository", "Network or parsing error", e)
            null
        }
    }
}
