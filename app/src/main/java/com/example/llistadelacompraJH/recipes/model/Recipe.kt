package com.example.llistadelacompraJH.recipes.model

/**
 * Recepta transformada a partir de la resposta de TheMealDB.
 *
 * No guardem el DTO de l'API directament perquè així la resta de l'aplicació
 * no depèn de com està organitzat el JSON de TheMealDB.
 */
data class Recipe(
    val id: String,
    val name: String,
    val imageUrl: String,
    val category: String,
    val area: String,
    val instructions: String,
    val ingredients: List<Ingredient>,
    val tags: List<String> = emptyList()
)

/**
 * Un ingredient de la recepta.
 *
 * [measure] és el text original que retorna l'API ("200g", "1/4 cup", "to taste"...).
 * [quantity] i [unit] els omplirà més endavant el calculador de costos:
 * de moment els deixem buits per no inventar dades.
 */
data class Ingredient(
    val name: String,
    val measure: String,
    val quantity: Double? = null,
    val unit: MeasureUnit = MeasureUnit.UNKNOWN
)

/**
 * Unitats que sabrem interpretar quan calcularem el cost aproximat.
 * Si no sabem interpretar una mesura, la deixarem com a UNKNOWN.
 */
enum class MeasureUnit {
    GRAMS,
    MILLILITRES,
    UNITS,
    UNKNOWN
}

/**
 * Versió resumida d'una recepta.
 *
 * Els endpoints filter.php i search.php només retornen l'id, el nom i la imatge.
 * Amb aquesta classe podem pintar les targetes abans de demanar el detall complet.
 */
data class MealSummary(
    val id: String,
    val name: String,
    val imageUrl: String
)
