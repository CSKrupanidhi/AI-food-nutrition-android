package com.krupanidhi.healthlensapp.domain.repository

import com.krupanidhi.healthlensapp.data.models.Product

/**
 * A repository interface that defines how to get food product data.
 * This abstracts the data source from the ViewModel.
 */
interface FoodRepository {

    /**
     * Fetches product information for a given barcode.
     * @param barcode The product barcode.
     * @return A Product object or null if not found.
     */
    suspend fun getProductByBarcode(barcode: String): Product?
}
