package com.krupanidhi.healthlensapp.data.models

/**
 * A simple data class to hold the product information we care about.
 * This model is a subset of the full Open Food Facts API response.
 */
data class Product(
    val name: String,
    val ingredients: String,
    val imageUrl: String?
)
