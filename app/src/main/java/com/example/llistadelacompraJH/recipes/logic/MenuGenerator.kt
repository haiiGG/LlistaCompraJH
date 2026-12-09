package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.data.RecipeRepository
import com.example.llistadelacompraJH.recipes.model.CostEstimate
import com.example.llistadelacompraJH.recipes.model.DayMenu
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.GeneratedPlan
import com.example.llistadelacompraJH.recipes.model.MealSummary
import com.example.llistadelacompraJH.recipes.model.MenuMode
import com.example.llistadelacompraJH.recipes.model.Recipe
import com.example.llistadelacompraJH.recipes.model.RecipeFilters
import com.example.llistadelacompraJH.recipes.model.RecipeWithCost

/**
 * Genera el resultat final: una recepta, un menú d'un dia o un menú de 7 dies.
 *
 * TheMealDB només permet filtrar per categoria, àrea o ingredient. Per tant
 * primer triem un "pool" de receptes que encaixen amb la preferència i després
 * els filtres d'al·lèrgens, aliments no desitjats i cost acaben de decidir.
 */
class MenuGenerator(
    private val repository: RecipeRepository
) {

    // Percentatges del pressupost per a cada menjada.
    private val breakfastShare = 0.25
    private val lunchShare = 0.40
    private val dinnerShare = 0.35

    // Cada recepta es calcula una sola vegada per generació.
    private val costCache = HashMap<Pair<String, Int>, CostEstimate>()

    private fun estimate(recipe: Recipe, persons: Int): CostEstimate {
        return costCache.getOrPut(recipe.id to persons) {
            CostCalculator.estimate(recipe, persons)
        }
    }

    suspend fun generate(filters: RecipeFilters): GeneratedPlan? {
        return when (filters.mode) {
            MenuMode.INDIVIDUAL -> generateIndividual(filters)
            MenuMode.DAILY -> generateDaily(filters)
            MenuMode.WEEKLY -> generateWeekly(filters)
        }
    }

    // --- Menú individual ---

    private suspend fun generateIndividual(filters: RecipeFilters): GeneratedPlan? {
        val candidates = mainCandidates(filters, max = 14)
        val withCosts = candidates.map { it to estimate(it, filters.persons) }
        if (withCosts.isEmpty()) return null

        // 1. Preferim una recepta amb cost complet que càpiga al pressupost.
        val affordable = withCosts.filter { (_, cost) ->
            cost.isComplete && cost.total <= filters.budget
        }
        val chosen = affordable.randomOrNull()
            // 2. Si no n'hi ha, la més barata de les que tenen cost complet.
            ?: withCosts.filter { (_, cost) -> cost.isComplete }
                .minByOrNull { (_, cost) -> cost.total }
            // 3. Si cap té cost complet, mostrem la més barata (amb avís).
            ?: withCosts.minByOrNull { (_, cost) -> cost.total }
            ?: return null

        return GeneratedPlan.Single(chosen.first, chosen.second)
    }

    // --- Menú diari ---

    private suspend fun generateDaily(filters: RecipeFilters): GeneratedPlan? {
        val breakfasts = breakfastCandidates(filters, max = 12)
        val mains = mainCandidates(filters, max = 14)
        if (breakfasts.isEmpty() || mains.size < 2) return null

        val used = mutableSetOf<String>()
        val breakfast = pickForSlot(breakfasts, filters, filters.budget * breakfastShare, used)
            ?: return null
        val lunch = pickForSlot(mains, filters, filters.budget * lunchShare, used)
            ?: return null
        val dinner = pickForSlot(mains, filters, filters.budget * dinnerShare, used)
            ?: return null

        val menu = DayMenu(
            dayNumber = 1,
            breakfast = breakfast.recipe,
            lunch = lunch.recipe,
            dinner = dinner.recipe
        )
        val cost = CostCalculator.combine(
            listOf(breakfast.cost, lunch.cost, dinner.cost),
            filters.persons
        )

        return GeneratedPlan.Daily(menu, cost)
    }

    // --- Menú setmanal ---

    private suspend fun generateWeekly(filters: RecipeFilters): GeneratedPlan? {
        val breakfasts = breakfastCandidates(filters, max = 16)
        val mains = mainCandidates(filters, max = 26)
        if (breakfasts.isEmpty() || mains.size < 2) return null

        val used = mutableSetOf<String>()
        val dayBudget = filters.budget / 7.0
        val days = mutableListOf<DayMenu>()
        val dayCosts = mutableListOf<CostEstimate>()

        for (day in 1..7) {
            val breakfast = pickForSlot(breakfasts, filters, dayBudget * breakfastShare, used)
                ?: return null
            val lunch = pickForSlot(mains, filters, dayBudget * lunchShare, used)
                ?: return null
            val dinner = pickForSlot(mains, filters, dayBudget * dinnerShare, used)
                ?: return null

            days += DayMenu(day, breakfast.recipe, lunch.recipe, dinner.recipe)
            dayCosts += CostCalculator.combine(
                listOf(breakfast.cost, lunch.cost, dinner.cost),
                filters.persons
            )
        }

        val total = CostCalculator.combine(dayCosts, filters.persons)
        return GeneratedPlan.Weekly(days, total)
    }

    // --- Pools de receptes ---

    /**
     * Receptes per a dinar i sopar, segons la preferència.
     * Cada preferència es tradueix a una categoria o àrea de TheMealDB.
     */
    private suspend fun mainCandidates(filters: RecipeFilters, max: Int): List<Recipe> {
        val summaries = when (filters.preference) {
            DietPreference.NONE ->
                repository.summariesByCategory("Miscellaneous") +
                    repository.summariesByCategory("Pasta")

            DietPreference.MEDITERRANEAN -> repository.summariesByArea("Italian")
            DietPreference.VEGETARIAN -> repository.summariesByCategory("Vegetarian")
            DietPreference.VEGAN -> repository.summariesByCategory("Vegan")

            DietPreference.HEALTHY ->
                repository.summariesByCategory("Vegetarian") +
                    repository.summariesByCategory("Seafood")

            DietPreference.HIGH_PROTEIN ->
                repository.summariesByCategory("Chicken") +
                    repository.summariesByCategory("Beef")
        }

        val unique = summaries.distinctBy { it.id }.shuffled()
        return details(unique, max).filter { RecipeFilter.passes(it, filters) }
    }

    /**
     * Receptes d'esmorzar. Aquí no apliquem la preferència (mediterrània,
     * saludable...) perquè TheMealDB gairebé no té esmorzars amb aquestes
     * etiquetes; sí que hi apliquem al·lèrgens i aliments no desitjats.
     */
    private suspend fun breakfastCandidates(filters: RecipeFilters, max: Int): List<Recipe> {
        val summaries = repository.summariesByCategory("Breakfast").distinctBy { it.id }.shuffled()
        return details(summaries, max).filter {
            RecipeFilter.passes(it, filters, checkPreference = false)
        }
    }

    private suspend fun details(summaries: List<MealSummary>, max: Int): List<Recipe> {
        return repository.getRecipes(summaries.take(max).map { it.id })
    }

    // --- Tria de receptes per a cada menjada ---

    /**
     * Tria la millor recepta per a una menjada:
     * 1. Que no s'hagi fet servir i que càpiga al pressupost de la menjada.
     * 2. Que no s'hagi fet servir.
     * 3. Qualsevol, encara que es repeteixi.
     */
    private fun pickForSlot(
        candidates: List<Recipe>,
        filters: RecipeFilters,
        slotBudget: Double,
        used: MutableSet<String>
    ): RecipeWithCost? {
        if (candidates.isEmpty()) return null

        val withCosts = candidates.map {
            RecipeWithCost(it, estimate(it, filters.persons))
        }
        val unused = withCosts.filter { it.recipe.id !in used }
        val pool = if (unused.isNotEmpty()) unused else withCosts

        val chosen = pool.filter { it.cost.isComplete && it.cost.total <= slotBudget }.randomOrNull()
            ?: pool.filter { it.cost.isComplete }.minByOrNull { it.cost.total }
            ?: pool.minByOrNull { it.cost.total }

        if (chosen != null) used += chosen.recipe.id
        return chosen
    }
}
