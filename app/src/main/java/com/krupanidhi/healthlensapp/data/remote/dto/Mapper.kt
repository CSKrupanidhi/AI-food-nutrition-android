package com.krupanidhi.healthlensapp.data.remote.dto

import com.krupanidhi.healthlensapp.data.models.NutritionFact
import com.krupanidhi.healthlensapp.data.models.Product

// Extension function to map the DTO to our app's internal model
fun ProductDto.toProduct(): Product {
    return Product(
        name = this.productName ?: "Unnamed Product",
        brand = this.brands?.split(",")?.firstOrNull()?.trim() ?: "Unknown Brand",
        imageUrl = this.imageUrl,
        ingredients = this.ingredientsText ?: "No ingredients list available.",
        nutritionFacts = listOf(
            NutritionFact("Energy", this.nutriments?.energyKcal?.toString(), "kcal"),
            NutritionFact("Fat", this.nutriments?.fat?.toString(), "g"),
            NutritionFact("Sugar", this.nutriments?.sugars?.toString(), "g"),
            NutritionFact("Salt", this.nutriments?.salt?.toString(), "g")
        )
    )
}
