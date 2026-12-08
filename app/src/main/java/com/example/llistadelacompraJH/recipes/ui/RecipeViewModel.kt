package com.example.llistadelacompraJH.recipes.ui

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.llistadelacompraJH.recipes.data.RecipeRepository
import com.example.llistadelacompraJH.recipes.model.Allergen
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.MaxTime
import com.example.llistadelacompraJH.recipes.model.MealSummary
import com.example.llistadelacompraJH.recipes.model.MenuMode
import com.example.llistadelacompraJH.recipes.model.RecipeFilters
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * Pas de navegació dins de la secció de receptes.
 *
 * No fem servir Navigation Compose: amb un simple "when" sobre aquest estat
 * ja tenim prou i és més fàcil d'entendre.
 */
sealed interface RecipesStep {
    data object Form : RecipesStep
    data object Results : RecipesStep
}

/**
 * Estat de la pantalla mentre genera les receptes.
 */
sealed interface RecipesUiState {
    data object Idle : RecipesUiState
    data object Loading : RecipesUiState
    data class Success(val recipes: List<MealSummary>, val filters: RecipeFilters) : RecipesUiState
    data class Error(val message: String) : RecipesUiState
}

/**
 * ViewModel de la secció "Recetas".
 *
 * Guarda les respostes del formulari i s'encarrega de demanar receptes
 * a TheMealDB. De moment (Fase 4) la generació és bàsica: agafa receptes
 * reals de l'API segons la preferència. A les fases 5 i 6 hi afegirem
 * els filtres complets, el cost i els menús diari/setmanal.
 */
class RecipeViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    // --- Camps del formulari ---

    var mode by mutableStateOf(MenuMode.INDIVIDUAL)
        private set

    var budgetText by mutableStateOf("")
        private set

    var persons by mutableStateOf(2)
        private set

    var selectedAllergies by mutableStateOf<Set<Allergen>>(emptySet())
        private set

    var otherAllergyText by mutableStateOf("")
        private set

    var dislikesText by mutableStateOf("")
        private set

    var preference by mutableStateOf(DietPreference.NONE)
        private set

    var maxTime by mutableStateOf(MaxTime.NO_LIMIT)
        private set

    var formError by mutableStateOf<String?>(null)
        private set

    // --- Navegació i resultat ---

    var step by mutableStateOf<RecipesStep>(RecipesStep.Form)
        private set

    var uiState by mutableStateOf<RecipesUiState>(RecipesUiState.Idle)
        private set

    fun onModeChange(value: MenuMode) {
        mode = value
        formError = null
    }

    fun onBudgetChange(value: String) {
        // Només deixem números i un punt o coma decimal.
        budgetText = value.filter { it.isDigit() || it == '.' || it == ',' }
        formError = null
    }

    fun onPersonsChange(value: Int) {
        // Com a mínim 1 persona i com a màxim 20 (un límit raonable).
        persons = value.coerceIn(1, 20)
    }

    fun onAllergyToggle(allergen: Allergen) {
        selectedAllergies = if (allergen in selectedAllergies) {
            selectedAllergies - allergen
        } else {
            selectedAllergies + allergen
        }
    }

    fun onOtherAllergyChange(value: String) {
        otherAllergyText = value
    }

    fun onDislikesChange(value: String) {
        dislikesText = value
    }

    fun onPreferenceChange(value: DietPreference) {
        preference = value
    }

    fun onMaxTimeChange(value: MaxTime) {
        maxTime = value
    }

    fun goToForm() {
        step = RecipesStep.Form
        uiState = RecipesUiState.Idle
    }

    /**
     * Valida el formulari i, si tot és correcte, demana receptes a l'API.
     */
    fun generateRecipes() {
        val budget = budgetText.replace(',', '.').toDoubleOrNull()
        if (budget == null || budget <= 0.0) {
            formError = "Introduce un presupuesto válido mayor que 0."
            return
        }

        // Separem els textos per comes i traiem els espais sobrants.
        val otherAllergies = otherAllergyText
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val dislikes = dislikesText
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val filters = RecipeFilters(
            mode = mode,
            budget = budget,
            persons = persons,
            allergies = selectedAllergies,
            otherAllergies = otherAllergies,
            dislikes = dislikes,
            preference = preference,
            maxTime = maxTime
        )

        formError = null
        step = RecipesStep.Results
        uiState = RecipesUiState.Loading

        viewModelScope.launch {
            try {
                val recipes = loadRecipesFor(filters)
                uiState = if (recipes.isEmpty()) {
                    RecipesUiState.Error("No se han encontrado recetas con esos criterios.")
                } else {
                    RecipesUiState.Success(recipes, filters)
                }
            } catch (failure: Exception) {
                Log.w("Recetas", "Error generando recetas", failure)
                uiState = RecipesUiState.Error(messageFor(failure))
            }
        }
    }

    /**
     * Carrega receptes segons la preferència.
     *
     * És una versió senzilla per a la Fase 4: triem la categoria o àrea que
     * millor encaixa. A la Fase 5 hi afegirem el filtratge real d'al·lèrgens,
     * aliments no desitjats i pressupost.
     */
    private suspend fun loadRecipesFor(filters: RecipeFilters): List<MealSummary> {
        val summaries = when (filters.preference) {
            DietPreference.VEGETARIAN -> repository.summariesByCategory("Vegetarian")
            DietPreference.VEGAN -> repository.summariesByCategory("Vegan")
            DietPreference.MEDITERRANEAN -> repository.summariesByArea("Italian")
            DietPreference.HIGH_PROTEIN -> repository.summariesByCategory("Chicken")
            DietPreference.HEALTHY -> repository.summariesByCategory("Seafood")
            DietPreference.NONE -> repository.summariesByCategory("Miscellaneous")
        }

        // Per al menú individual en mostrem poques; per als altres, una mica més.
        val limit = when (filters.mode) {
            MenuMode.INDIVIDUAL -> 4
            MenuMode.DAILY -> 6
            MenuMode.WEEKLY -> 12
        }
        return summaries.shuffled().take(limit)
    }

    private fun messageFor(failure: Exception): String {
        return when (failure) {
            is IOException -> "No hay conexión a internet. Revisa tu red."
            is HttpException -> "TheMealDB ha respondido con un error (${failure.code()})."
            else -> "No se han podido generar las recetas. Inténtalo de nuevo."
        }
    }
}
