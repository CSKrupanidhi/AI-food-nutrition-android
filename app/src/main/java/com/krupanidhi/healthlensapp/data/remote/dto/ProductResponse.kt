package com.krupanidhi.healthlensapp.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FoodFactsResponse(
    @Json(name = "product") val product: ProductDto?,
    @Json(name = "status") val status: Int
)

@JsonClass(generateAdapter = true)
data class ProductDto(
    @Json(name = "product_name") val productName: String?
)
