package com.krupanidhi.healthlensapp.data.remote.dto.backend.v2

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackendResponseV2(
    @Json(name = "summary") val summary: SummaryDto,
    @Json(name = "nutrition_analysis") val nutritionAnalysis: NutritionAnalysisDto,
    @Json(name = "ingredient_analysis") val ingredientAnalysis: IngredientAnalysisDto,
    @Json(name = "recommendations") val recommendations: List<String> = emptyList(),
    @Json(name = "disclaimer") val disclaimer: String
)

@JsonClass(generateAdapter = true)
data class SummaryDto(
    @Json(name = "overall_verdict") val overallVerdict: String,
    @Json(name = "confidence") val confidence: String,
    @Json(name = "source") val source: List<String>
)

@JsonClass(generateAdapter = true)
data class NutritionAnalysisDto(
    @Json(name = "available") val available: Boolean,
    @Json(name = "alerts") val alerts: List<NutritionAlertDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class NutritionAlertDto(
    @Json(name = "nutrient") val nutrient: String,
    @Json(name = "level") val level: String,
    @Json(name = "message") val message: String
)

@JsonClass(generateAdapter = true)
data class IngredientAnalysisDto(
    @Json(name = "available") val available: Boolean,
    @Json(name = "alerts") val alerts: List<IngredientAlertDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class IngredientAlertDto(
    @Json(name = "type") val type: String,
    @Json(name = "message") val message: String
)
