package com.krupanidhi.healthlensapp.data.models

/**
 * A unified data class to hold the final analysis result.
 * This model is used by the ResultScreen, regardless of the data source.
 */
data class AnalysisResult(
    val productName: String,
    val riskLevel: String, // e.g., "Low", "Medium", "High"
    val warnings: List<String>,
    val explanation: String,
    val suggestions: List<String>
)
