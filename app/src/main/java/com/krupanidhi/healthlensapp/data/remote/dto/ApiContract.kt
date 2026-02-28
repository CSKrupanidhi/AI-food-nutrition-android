package com.krupanidhi.healthlensapp.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// --- REQUEST DTO --- //

@JsonClass(generateAdapter = true)
data class AnalyzeBarcodeRequest(
    @Json(name = "barcode") val barcode: String
)

// --- RESPONSE DTOs --- //

@JsonClass(generateAdapter = true)
data class AnalyzeBarcodeResponse(
    @Json(name = "product") val product: ProductInfo?, // Matches the backend 'product' object
    @Json(name = "analysis") val analysis: AnalysisResult?
)

@JsonClass(generateAdapter = true)
data class ProductInfo(
    @Json(name = "name") val name: String?, // This is the actual product name
    @Json(name = "brand") val brand: String?
)

@JsonClass(generateAdapter = true)
data class AnalysisResult(
    @Json(name = "score") val score: Int?,
    @Json(name = "rating") val rating: String?,
    @Json(name = "warnings") val warnings: List<String>?
)
