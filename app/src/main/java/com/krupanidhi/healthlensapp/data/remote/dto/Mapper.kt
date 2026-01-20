package com.krupanidhi.healthlensapp.data.remote.dto

import com.krupanidhi.healthlensapp.data.models.Product

fun ProductDto.toProduct(): Product {
    return Product(
        name = this.productName ?: "Name not found",
        ingredients = "", // Placeholder - we will get this from the full API response later
        imageUrl = null // Placeholder
    )
}
