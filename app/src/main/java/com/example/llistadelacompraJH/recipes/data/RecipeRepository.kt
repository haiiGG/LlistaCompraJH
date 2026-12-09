package com.example.llistadelacompraJH.recipes.data

import com.example.llistadelacompraJH.recipes.model.MealSummary
import com.example.llistadelacompraJH.recipes.model.Recipe
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

/**
 * Punt únic d'accés a les receptes.
 *
 * Guardem les respostes en memòria durant la sessió per no demanar el mateix
 * a l'API una vegada i una altra. Per exemple, si generem un menú setmanal i
 * dues receptes comparteixen un ingredient, no cal tornar a descarregar-les.
 *
 * Fem servir ConcurrentHashMap perquè més endavant demanarem diversos detalls
 * alhora (en paral·lel) i no volem que dues coroutines es trepitgin.
 */
class RecipeRepository(
    private val api: MealDbApi = MealDbClient.api
) {

    // Cache de resums (filter.php / search.php).
    private val summaryCache = ConcurrentHashMap<String, List<MealSummary>>()

    // Cache de receptes completes (lookup.php / random.php).
    private val recipeCache = ConcurrentHashMap<String, Recipe>()

    /**
     * Cerca receptes pel nom. Ens pot anar bé per provar la connexió.
     */
    suspend fun searchSummaries(name: String): List<MealSummary> {
        val key = "search:$name"
        summaryCache[key]?.let { return it }

        val resultat = api.searchByName(name)
            .meals
            .orEmpty()
            .mapNotNull { it.toSummary() }

        summaryCache[key] = resultat
        return resultat
    }

    /**
     * Receptes d'una categoria concreta.
     */
    suspend fun summariesByCategory(category: String): List<MealSummary> {
        val key = "category:$category"
        summaryCache[key]?.let { return it }

        val resultat = api.filterByCategory(category)
            .meals
            .orEmpty()
            .mapNotNull { it.toSummary() }

        summaryCache[key] = resultat
        return resultat
    }

    /**
     * Receptes d'una cuina o país (Italian, Greek...).
     */
    suspend fun summariesByArea(area: String): List<MealSummary> {
        val key = "area:$area"
        summaryCache[key]?.let { return it }

        val resultat = api.filterByArea(area)
            .meals
            .orEmpty()
            .mapNotNull { it.toSummary() }

        summaryCache[key] = resultat
        return resultat
    }

    /**
     * Detall complet d'una recepta.
     * Primer mira la cache; si no hi és, la demana a l'API.
     */
    suspend fun getRecipeById(id: String): Recipe? {
        recipeCache[id]?.let { return it }

        val dto = api.lookupById(id).meals?.firstOrNull() ?: return null
        val recipe = dto.toRecipe() ?: return null

        recipeCache[id] = recipe
        return recipe
    }

    /**
     * Retorna els detalls de diverses receptes.
     * Treiem els ids repetits per no demanar el mateix dues vegades.
     *
     * Les demanem en grups petits i en paral·lel: així un menú setmanal no
     * triga massa, però tampoc enviem 30 peticions de cop a l'API gratuïta.
     */
    suspend fun getRecipes(ids: List<String>): List<Recipe> = coroutineScope {
        val resultat = mutableListOf<Recipe>()

        for (chunk in ids.distinct().chunked(8)) {
            val receptes = chunk
                .map { id -> async { getRecipeById(id) } }
                .awaitAll()
            resultat += receptes.filterNotNull()
        }

        resultat
    }

    /**
     * Una recepta aleatòria de l'API.
     * La guardem a la cache per si la tornem a necessitar.
     */
    suspend fun randomRecipe(): Recipe? {
        val dto = api.random().meals?.firstOrNull() ?: return null
        val recipe = dto.toRecipe() ?: return null

        recipeCache[recipe.id] = recipe
        return recipe
    }
}
