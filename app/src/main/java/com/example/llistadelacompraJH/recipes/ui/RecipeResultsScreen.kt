package com.example.llistadelacompraJH.recipes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.llistadelacompraJH.recipes.logic.CostCalculator
import com.example.llistadelacompraJH.recipes.model.CostEstimate
import com.example.llistadelacompraJH.recipes.model.DayMenu
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.GeneratedPlan
import com.example.llistadelacompraJH.recipes.model.MenuMode
import com.example.llistadelacompraJH.recipes.model.Recipe
import com.example.llistadelacompraJH.recipes.model.RecipeFilters
import com.example.llistadelacompraJH.recipes.ui.components.RecipeResultCard

/**
 * Pantalla de resultats.
 *
 * Mostra una recepta, un menú d'un dia o un menú de 7 dies, sempre amb el
 * cost orientatiu i amb un avís clar quan el cost no és complet.
 */
@Composable
fun RecipeResultsScreen(
    viewModel: RecipeViewModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (val state = viewModel.uiState) {
            RecipesUiState.Idle -> Unit

            RecipesUiState.Loading -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text("Buscando recetas y calculando el coste…")
            }

            is RecipesUiState.Error -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(state.message)
                Button(onClick = viewModel::generateRecipes) {
                    Text("Reintentar")
                }
                TextButton(onClick = viewModel::goToForm) {
                    Text("Cambiar filtros")
                }
            }

            is RecipesUiState.Success -> PlanContent(
                plan = state.plan,
                filters = state.filters,
                onRecipeClick = viewModel::openDetail,
                onEditFilters = viewModel::goToForm
            )
        }
    }
}

@Composable
private fun PlanContent(
    plan: GeneratedPlan,
    filters: RecipeFilters,
    onRecipeClick: (Recipe, CostEstimate) -> Unit,
    onEditFilters: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SummaryCard(filters)
        }

        item {
            CostStatusCard(plan.cost(), filters.budget)
        }

        when (plan) {
            is GeneratedPlan.Single -> {
                item {
                    RecipeResultCard(
                        recipe = plan.recipe,
                        cost = plan.cost,
                        onClick = { onRecipeClick(plan.recipe, plan.cost) }
                    )
                }
            }

            is GeneratedPlan.Daily -> {
                item {
                    DayBlock(
                        day = plan.menu,
                        persons = filters.persons,
                        showTitle = false,
                        onRecipeClick = onRecipeClick
                    )
                }
            }

            is GeneratedPlan.Weekly -> {
                plan.days.forEach { day ->
                    item(key = "day-${day.dayNumber}") {
                        DayBlock(
                            day = day,
                            persons = filters.persons,
                            showTitle = true,
                            onRecipeClick = onRecipeClick
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Los precios son orientativos y no incluyen ofertas ni tiendas concretas. " +
                    "Revisa siempre los ingredientes y las etiquetas si tienes alguna alergia.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Button(
                onClick = onEditFilters,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar filtros")
            }
        }
    }
}

@Composable
private fun DayBlock(
    day: DayMenu,
    persons: Int,
    showTitle: Boolean,
    onRecipeClick: (Recipe, CostEstimate) -> Unit
) {
    // Guardem els costs per no recalcular-los a cada recomposició.
    val breakfast = remember(day.breakfast.id, persons) {
        CostCalculator.estimate(day.breakfast, persons)
    }
    val lunch = remember(day.lunch.id, persons) {
        CostCalculator.estimate(day.lunch, persons)
    }
    val dinner = remember(day.dinner.id, persons) {
        CostCalculator.estimate(day.dinner, persons)
    }
    val dayCost = remember(breakfast, lunch, dinner, persons) {
        CostCalculator.combine(listOf(breakfast, lunch, dinner), persons)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showTitle) {
            Text(
                text = "Día ${day.dayNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = "Menú del día",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Coste estimado del día: " + costLabel(dayCost),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )

        MealSlot("Desayuno", day.breakfast, breakfast, onRecipeClick)
        MealSlot("Comida", day.lunch, lunch, onRecipeClick)
        MealSlot("Cena", day.dinner, dinner, onRecipeClick)
    }
}

@Composable
private fun MealSlot(
    label: String,
    recipe: Recipe,
    cost: CostEstimate,
    onRecipeClick: (Recipe, CostEstimate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        RecipeResultCard(
            recipe = recipe,
            cost = cost,
            onClick = { onRecipeClick(recipe, cost) }
        )
    }
}

@Composable
private fun SummaryCard(filters: RecipeFilters) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = modeLabel(filters.mode),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("Personas: ${filters.persons}")
            Text("Presupuesto: ${euros(filters.budget)} €")
            Text("Preferencia: ${preferenceLabel(filters.preference)}")

            val allergies = filters.allergies.map { it.label } + filters.otherAllergies
            Text(
                text = if (allergies.isEmpty()) {
                    "Alergias: ninguna indicada"
                } else {
                    "Alergias: " + allergies.joinToString(", ")
                }
            )

            if (filters.dislikes.isNotEmpty()) {
                Text("Evitamos: " + filters.dislikes.joinToString(", "))
            }
        }
    }
}

/**
 * Targeta que diu si el cost és complet i si cap dins del pressupost.
 * Mai afirmem que es compleix el pressupost si falta algun preu.
 */
@Composable
private fun CostStatusCard(cost: CostEstimate, budget: Double) {
    val complete = cost.isComplete
    val within = complete && cost.total <= budget
    val container = when {
        !complete -> MaterialTheme.colorScheme.errorContainer
        within -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val textColor = when {
        !complete -> MaterialTheme.colorScheme.onErrorContainer
        within -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Coste estimado: " + costLabel(cost),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            when {
                !complete -> Text(
                    text = "No se puede confirmar el presupuesto: faltan datos de " +
                        "${cost.unknownIngredients.size} ingrediente(s).",
                    color = textColor
                )

                within -> Text(
                    text = "Dentro del presupuesto indicado. Es una estimación, no una garantía.",
                    color = textColor
                )

                else -> Text(
                    text = "Supera el presupuesto en ${euros(cost.total - budget)} €.",
                    color = textColor
                )
            }

            if (cost.usedEstimates) {
                Text(
                    text = "Hay cantidades estimadas (cucharadas, tazas o unidades).",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor
                )
            }
        }
    }
}

/**
 * Cost total del pla, vingui d'una recepta, d'un dia o d'una setmana.
 */
private fun GeneratedPlan.cost(): CostEstimate {
    return when (this) {
        is GeneratedPlan.Single -> cost
        is GeneratedPlan.Daily -> cost
        is GeneratedPlan.Weekly -> cost
    }
}

private fun costLabel(cost: CostEstimate): String {
    return if (cost.isComplete) {
        euros(cost.total) + " €"
    } else {
        "parcial " + euros(cost.total) + " €"
    }
}

private fun euros(value: Double): String {
    return String.format("%.2f", value).replace('.', ',')
}

private fun modeLabel(mode: MenuMode): String {
    return when (mode) {
        MenuMode.INDIVIDUAL -> "Receta individual"
        MenuMode.DAILY -> "Menú diario"
        MenuMode.WEEKLY -> "Menú semanal (7 días)"
    }
}

private fun preferenceLabel(preference: DietPreference): String {
    return when (preference) {
        DietPreference.NONE -> "Sin preferencias"
        DietPreference.MEDITERRANEAN -> "Mediterránea"
        DietPreference.VEGETARIAN -> "Vegetariana"
        DietPreference.VEGAN -> "Vegana"
        DietPreference.HEALTHY -> "Saludable (orientativo)"
        DietPreference.HIGH_PROTEIN -> "Alta en proteínas (orientativo)"
    }
}
