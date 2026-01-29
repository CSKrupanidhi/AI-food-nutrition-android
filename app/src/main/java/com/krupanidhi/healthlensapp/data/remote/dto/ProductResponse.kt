package com.krupanidhi.healthlensapp.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// Represents the top-level API response
@JsonClass(generateAdapter = true)
data class FoodFactsResponse(
    @Json(name = "product") val product: ProductDto?,
    @Json(name = "status") val status: Int
)

// Represents the nested "product" object in the JSON
@JsonClass(generateAdapter = true)
data class ProductDto(
    @Json(name = "product_name") val productName: String?,
    @Json(name = "brands") val brands: String?,
    @Json(name = "image_url") val imageUrl: String?,
    @Json(name = "ingredients_text") val ingredientsText: String?,
    @Json(name = "nutriments") val nutriments: NutrimentsDto?
)

// Represents the nested "nutriments" object
@JsonClass(generateAdapter = true)
data class NutrimentsDto(
    @Json(name = "energy-kcal_100g") val energyKcal: Double?,
    @Json(name = "fat_100g") val fat: Double?,
    @Json(name = "sugars_100g") val sugars: Double?,
    @Json(name = "salt_100g") val salt: Double?
)
