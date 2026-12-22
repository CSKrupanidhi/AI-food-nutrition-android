package com.krupanidhi.healthlensapp.data.remote.dto.backend

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackendResponse(
    @Json(name = "analysis") val analysis: AnalysisPayload
)

@JsonClass(generateAdapter = true)
data class AnalysisPayload(
    @Json(name = "nutrition_alerts") val nutritionAlerts: List<String> = emptyList(),
    @Json(name = "ingredient_alerts") val ingredientAlerts: List<String> = emptyList(),
    @Json(name = "goal_messages") val goalMessages: List<String> = emptyList(),
    @Json(name = "age_note") val ageNote: String?,
    @Json(name = "disclaimer") val disclaimer: String?
)
