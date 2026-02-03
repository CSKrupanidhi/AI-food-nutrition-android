package com.krupanidhi.healthlensapp.data.remote.dto.backend

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackendRequest(
    @Json(name = "product") val product: ProductPayload,
    @Json(name = "user_profile") val userProfile: UserProfilePayload
)

@JsonClass(generateAdapter = true)
data class ProductPayload(
    @Json(name = "nutrition_per_100g") val nutrition: NutritionPayload,
    @Json(name = "packet_weight_g") val weight: Double? = 0.0, // Defaulting to 0 if not available
    @Json(name = "ingredients") val ingredients: List<String>
)

@JsonClass(generateAdapter = true)
data class NutritionPayload(
    @Json(name = "sugar_g") val sugar: Double?,
    @Json(name = "fat_g") val fat: Double?,
    @Json(name = "salt_mg") val salt: Double?,
    @Json(name = "calories_kcal") val calories: Double?
)

@JsonClass(generateAdapter = true)
data class UserProfilePayload(
    @Json(name = "age") val age: Int,
    @Json(name = "conditions") val conditions: List<String>,
    @Json(name = "goals") val goals: List<String>
)
