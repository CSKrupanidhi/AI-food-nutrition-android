package com.krupanidhi.healthlensapp.ui.theme

import androidx.compose.ui.graphics.Color

val ScoreExcellent = Color(0xFF16A34A)
val ScoreGood = Color(0xFF059669)
val ScoreFair = Color(0xFFD97706)
val ScorePoor = Color(0xFFDC2626)

fun getScoreColor(score: Int): Color {
    return when {
        score >= 90 -> ScoreExcellent
        score >= 70 -> ScoreGood
        score >= 50 -> ScoreFair
        else -> ScorePoor
    }
}
