package com.example.llistadelacompraJH.recipes.model

/**
 * Resultat del càlcul de cost aproximat d'una recepta o d'un menú.
 *
 * [isComplete] serà false quan algun ingredient no sigui al catàleg de preus
 * o quan la seva mesura no es pugui interpretar. En aquest cas NO podem dir
 * que la recepta compleixi el pressupost: només podem mostrar l'avís.
 */
data class CostEstimate(
    val total: Double,
    val isComplete: Boolean,
    val unknownIngredients: List<String>,
    val persons: Int,
    // Indica si hem hagut d'estimar alguna quantitat (per exemple "al gusto").
    val usedEstimates: Boolean = false
)
