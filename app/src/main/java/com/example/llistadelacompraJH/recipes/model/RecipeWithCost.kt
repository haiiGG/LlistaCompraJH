package com.example.llistadelacompraJH.recipes.model

/**
 * Una recepta juntament amb el seu cost estimat.
 * És el que retornarà el filtre quan una recepta passi tots els requisits.
 */
data class RecipeWithCost(
    val recipe: Recipe,
    val cost: CostEstimate
)
