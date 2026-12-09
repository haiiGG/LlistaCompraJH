package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.model.Allergen
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.Recipe
import com.example.llistadelacompraJH.recipes.model.RecipeFilters

/**
 * Decideix si una recepta es pot mostrar segons els filtres de l'usuari.
 *
 * Les al·lèrgies i els aliments que no agraden són exclusions estrictes:
 * si un ingredient coincideix, la recepta no es mostra.
 *
 * Les preferències (vegetarià, saludable...) són orientatives perquè
 * TheMealDB no té dades nutricionals ni etiquetes fiables.
 */
object RecipeFilter {

    private val MEAT_RAW = listOf(
        "chicken", "beef", "pork", "lamb", "turkey", "duck", "bacon", "ham",
        "sausage", "chorizo", "prosciutto", "pancetta", "mince", "minced",
        "veal", "goat", "rabbit", "meat", "steak", "ribs", "liver", "kidney",
        "hamburger"
    )

    private val MEDITERRANEAN_AREAS = setOf(
        "italian", "greek", "spanish", "french", "moroccan", "turkish",
        "egyptian", "lebanese", "syrian", "tunisian", "algerian",
        "portuguese", "cypriot"
    )

    private val VEGETABLES_RAW = listOf(
        "tomato", "onion", "garlic", "carrot", "courgette", "zucchini",
        "aubergine", "eggplant", "pepper", "spinach", "broccoli", "lettuce",
        "cucumber", "celery", "mushroom", "leek", "cabbage", "cauliflower",
        "pea", "peas", "bean", "beans", "lentil", "lentils", "chickpea",
        "chickpeas", "avocado", "beetroot", "pumpkin", "squash", "corn",
        "sweetcorn", "salad", "fruit", "apple", "banana", "orange", "lemon",
        "berries", "strawberry"
    )

    private val PROTEIN_RAW = listOf(
        "chicken", "beef", "pork", "lamb", "turkey", "fish", "salmon", "tuna",
        "cod", "prawn", "prawns", "shrimp", "egg", "eggs", "cheese", "yoghurt",
        "yogurt", "milk", "lentil", "lentils", "chickpea", "chickpeas", "bean",
        "beans", "tofu", "tempeh", "nuts", "almond", "almonds", "walnuts",
        "peanut", "seeds", "quinoa", "steak", "bacon", "ham"
    )

    // Aquestes llistes es normalitzen una sola vegada per anar més de pressa.
    private val MEAT = MEAT_RAW.map { TextTools.normalize(it) }
    private val VEGETABLES = VEGETABLES_RAW.map { TextTools.normalize(it) }
    private val PROTEIN = PROTEIN_RAW.map { TextTools.normalize(it) }
    private val ANIMAL_EXTRAS = listOf("honey", "gelatine", "gelatin", "lard", "suet")
        .map { TextTools.normalize(it) }

    /**
     * [checkPreference] es posa a false per als esmorzars: si algú tria
     * "mediterrània", no volem quedar-nos sense cap esmorzar només perquè
     * l'àrea de la recepta no és mediterrània.
     */
    fun passes(
        recipe: Recipe,
        filters: RecipeFilters,
        checkPreference: Boolean = true
    ): Boolean {
        // 1. Al·lèrgens: exclusió estricta.
        val hasAllergen = filters.allergies
            .filter { it != Allergen.OTHER }
            .any { allergen ->
                recipe.ingredients.any { AllergenRules.isExcluded(allergen, it.name) }
            }
        if (hasAllergen) return false

        // 2. Altres al·lèrgies i aliments que no agraden.
        val terms = filters.otherAllergies + filters.dislikes
        if (terms.isNotEmpty()) {
            val hasTerm = recipe.ingredients.any { IngredientMatcher.matchesAny(it.name, terms) }
            if (hasTerm) return false
        }

        // 3. Preferència alimentària.
        return !checkPreference || matchesPreference(recipe, filters.preference)
    }

    fun matchesPreference(recipe: Recipe, preference: DietPreference): Boolean {
        return when (preference) {
            DietPreference.NONE -> true
            DietPreference.VEGETARIAN -> !hasMeatOrFish(recipe)
            DietPreference.VEGAN -> !hasAnimalProduct(recipe)
            DietPreference.MEDITERRANEAN -> recipe.area.lowercase() in MEDITERRANEAN_AREAS
            DietPreference.HEALTHY -> hasVegetables(recipe)
            DietPreference.HIGH_PROTEIN -> hasProtein(recipe)
        }
    }

    private fun hasMeatOrFish(recipe: Recipe): Boolean {
        return recipe.ingredients.any { ingredient ->
            val normalized = TextTools.normalize(ingredient.name)
            TextTools.containsAnyNormalized(normalized, MEAT) ||
                AllergenRules.isExcluded(Allergen.FISH, ingredient.name) ||
                AllergenRules.isExcluded(Allergen.SEAFOOD, ingredient.name)
        }
    }

    private fun hasAnimalProduct(recipe: Recipe): Boolean {
        return recipe.ingredients.any { ingredient ->
            val normalized = TextTools.normalize(ingredient.name)
            TextTools.containsAnyNormalized(normalized, MEAT) ||
                TextTools.containsAnyNormalized(normalized, ANIMAL_EXTRAS) ||
                AllergenRules.isExcluded(Allergen.FISH, ingredient.name) ||
                AllergenRules.isExcluded(Allergen.SEAFOOD, ingredient.name) ||
                AllergenRules.isExcluded(Allergen.LACTOSE, ingredient.name) ||
                AllergenRules.isExcluded(Allergen.EGG, ingredient.name)
        }
    }

    private fun hasVegetables(recipe: Recipe): Boolean {
        return recipe.ingredients.any { ingredient ->
            TextTools.containsAnyNormalized(
                TextTools.normalize(ingredient.name),
                VEGETABLES
            )
        }
    }

    private fun hasProtein(recipe: Recipe): Boolean {
        return recipe.ingredients.any { ingredient ->
            TextTools.containsAnyNormalized(
                TextTools.normalize(ingredient.name),
                PROTEIN
            )
        }
    }
}
