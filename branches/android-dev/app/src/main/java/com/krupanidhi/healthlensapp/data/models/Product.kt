package com.krupanidhi.healthlensapp.data.models

// Our app's clean, internal representation of a product
data class Product(
    val name: String,
    val brand: String,
    val imageUrl: String?,
    val ingredients: String,
    val nutritionFacts: List<NutritionFact>
)

data class NutritionFact(
    val name: String,
    val value: String?,
    val unit: String
) {
    // A helper to format the value for the UI, handling missing data
    fun getFormattedValue(): String {
        return if (value != null) "$value $unit" else "N/A"
    }
}
