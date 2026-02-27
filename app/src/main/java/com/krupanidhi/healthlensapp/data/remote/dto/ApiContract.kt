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
    @Json(name = "product_name") val productName: String?,
    @Json(name = "barcode") val barcode: String?,
    @Json(name = "analysis") val analysis: AnalysisResult?
)

@JsonClass(generateAdapter = true)
data class AnalysisResult(
    @Json(name = "score") val score: Int?,
    @Json(name = "rating") val rating: String?,
    @Json(name = "warnings") val warnings: List<String>?
)
