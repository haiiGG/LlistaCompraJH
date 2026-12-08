package com.example.llistadelacompraJH.recipes.data

/**
 * Resposta genèrica de TheMealDB.
 *
 * Quan no hi ha resultats, l'API no retorna una llista buida: retorna
 * literalment "meals": null. Per això el camp és nullable.
 */
data class MealsResponse(
    val meals: List<MealDto>? = null
)

/**
 * Recepta tal com arriba de TheMealDB.
 *
 * La mateixa classe ens serveix per a search.php, filter.php, lookup.php i
 * random.php, però cada endpoint omple uns camps diferents. Per això tot és
 * nullable: Gson no respecta la null-safety de Kotlin i, si algun camp falta,
 * ens arribaria un null encara que l'haguéssim declarat com a String.
 *
 * TheMealDB no retorna els ingredients en una llista: retorna 20 camps
 * numerats (strIngredient1..20) amb les seves 20 mesures (strMeasure1..20).
 * Els ajuntarem amb la funció toIngredientPairs() del final del fitxer.
 */
data class MealDto(
    val idMeal: String? = null,
    val strMeal: String? = null,
    val strCategory: String? = null,
    val strArea: String? = null,
    val strInstructions: String? = null,
    val strMealThumb: String? = null,
    val strTags: String? = null,
    val strYoutube: String? = null,

    val strIngredient1: String? = null,
    val strIngredient2: String? = null,
    val strIngredient3: String? = null,
    val strIngredient4: String? = null,
    val strIngredient5: String? = null,
    val strIngredient6: String? = null,
    val strIngredient7: String? = null,
    val strIngredient8: String? = null,
    val strIngredient9: String? = null,
    val strIngredient10: String? = null,
    val strIngredient11: String? = null,
    val strIngredient12: String? = null,
    val strIngredient13: String? = null,
    val strIngredient14: String? = null,
    val strIngredient15: String? = null,
    val strIngredient16: String? = null,
    val strIngredient17: String? = null,
    val strIngredient18: String? = null,
    val strIngredient19: String? = null,
    val strIngredient20: String? = null,

    val strMeasure1: String? = null,
    val strMeasure2: String? = null,
    val strMeasure3: String? = null,
    val strMeasure4: String? = null,
    val strMeasure5: String? = null,
    val strMeasure6: String? = null,
    val strMeasure7: String? = null,
    val strMeasure8: String? = null,
    val strMeasure9: String? = null,
    val strMeasure10: String? = null,
    val strMeasure11: String? = null,
    val strMeasure12: String? = null,
    val strMeasure13: String? = null,
    val strMeasure14: String? = null,
    val strMeasure15: String? = null,
    val strMeasure16: String? = null,
    val strMeasure17: String? = null,
    val strMeasure18: String? = null,
    val strMeasure19: String? = null,
    val strMeasure20: String? = null
)

/**
 * Converteix els 20 camps numerats en una llista de parells (nom, mesura).
 * Els camps buits o nuls es descarten perquè l'API sempre envia els 20.
 */
fun MealDto.toIngredientPairs(): List<Pair<String, String>> {
    val raw = listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20
    )

    return raw.mapNotNull { (name, measure) ->
        val nom = name?.trim().orEmpty()
        if (nom.isEmpty()) {
            null
        } else {
            // Si la mesura és null, la deixem buida en lloc de posar "null".
            nom to measure?.trim().orEmpty()
        }
    }
}
