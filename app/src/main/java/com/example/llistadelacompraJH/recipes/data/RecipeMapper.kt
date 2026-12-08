package com.example.llistadelacompraJH.recipes.data

import com.example.llistadelacompraJH.recipes.model.Ingredient
import com.example.llistadelacompraJH.recipes.model.MealSummary
import com.example.llistadelacompraJH.recipes.model.Recipe

/**
 * Converteix la resposta de TheMealDB al nostre model propi.
 *
 * Ho fem així perquè la interfície i la lògica de l'app no hagin de saber
 * res dels noms estranys de l'API (strMeal, strIngredient1, strMeasure1...).
 */
fun MealDto.toRecipe(): Recipe? {
    val id = idMeal?.trim().orEmpty()
    val nom = strMeal?.trim().orEmpty()

    // Si falta l'id o el nom, la recepta no ens serveix.
    if (id.isEmpty() || nom.isEmpty()) return null

    return Recipe(
        id = id,
        name = nom,
        imageUrl = strMealThumb.orEmpty(),
        category = strCategory.orEmpty(),
        area = strArea.orEmpty(),
        instructions = strInstructions.orEmpty(),
        tags = strTags.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        ingredients = toIngredientPairs().map { (nomIngredient, mesura) ->
            Ingredient(
                name = nomIngredient,
                measure = mesura
                // quantity i unit es calcularan més endavant, quan fem el cost.
            )
        }
    )
}

/**
 * Converteix una resposta de filter.php o search.php en un resum.
 * Aquests endpoints no porten els ingredients ni les instruccions.
 */
fun MealDto.toSummary(): MealSummary? {
    val id = idMeal?.trim().orEmpty()
    val nom = strMeal?.trim().orEmpty()

    if (id.isEmpty() || nom.isEmpty()) return null

    return MealSummary(
        id = id,
        name = nom,
        imageUrl = strMealThumb.orEmpty()
    )
}
