package com.example.llistadelacompraJH.recipes.model

/**
 * Un dia del menú diari o setmanal.
 * Cada dia té les tres menjades que demana l'enunciat.
 */
data class DayMenu(
    val dayNumber: Int,
    val breakfast: Recipe,
    val lunch: Recipe,
    val dinner: Recipe
)

/**
 * Resultat de generar un menú.
 *
 * Fem servir una interfície segellada perquè la pantalla de resultats pugui
 * saber fàcilment si ha de pintar una recepta, un dia o una setmana.
 */
sealed interface GeneratedPlan {
    data class Single(
        val recipe: Recipe,
        val cost: CostEstimate
    ) : GeneratedPlan

    data class Daily(
        val menu: DayMenu,
        val cost: CostEstimate
    ) : GeneratedPlan

    data class Weekly(
        val days: List<DayMenu>,
        val cost: CostEstimate
    ) : GeneratedPlan
}
