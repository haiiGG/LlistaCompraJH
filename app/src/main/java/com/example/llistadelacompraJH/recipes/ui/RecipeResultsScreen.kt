package com.example.llistadelacompraJH.recipes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.MenuMode
import com.example.llistadelacompraJH.recipes.model.RecipeFilters
import com.example.llistadelacompraJH.recipes.ui.components.RecipePreviewCard

/**
 * Pantalla de resultats de la Fase 4.
 *
 * De moment mostra la llista de receptes que ha tornat l'API.
 * A les fases 5 i 6 hi afegirem el cost, els filtres aplicats, el detall
 * i l'organització per dies i menjades.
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
                Text("Buscando recetas…")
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

            is RecipesUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SummaryCard(state.filters)
                }

                item {
                    Text(
                        text = "Versión de prueba: el filtrado completo (alérgenos, alimentos no deseados y coste) " +
                            "y la organización por días se aplicarán en las siguientes fases.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.recipes, key = { it.id }) { recipe ->
                    RecipePreviewCard(recipe)
                }

                item {
                    Button(
                        onClick = viewModel::goToForm,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cambiar filtros")
                    }
                }
            }
        }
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
                style = MaterialTheme.typography.titleMedium
            )
            Text("Personas: ${filters.persons}")
            Text("Presupuesto: ${formatBudget(filters.budget)} €")
            Text("Preferencia: ${preferenceLabel(filters.preference)}")
        }
    }
}

private fun formatBudget(value: Double): String {
    // Mostrem dos decimals amb coma, com fem servir habitualment en castellà.
    return String.format("%.2f", value).replace('.', ',')
}

private fun modeLabel(mode: MenuMode): String {
    return when (mode) {
        MenuMode.INDIVIDUAL -> "Receta individual"
        MenuMode.DAILY -> "Menú diario"
        MenuMode.WEEKLY -> "Menú semanal"
    }
}

private fun preferenceLabel(preference: DietPreference): String {
    return when (preference) {
        DietPreference.NONE -> "Sin preferencias"
        DietPreference.MEDITERRANEAN -> "Mediterránea"
        DietPreference.VEGETARIAN -> "Vegetariana"
        DietPreference.VEGAN -> "Vegana"
        DietPreference.HEALTHY -> "Saludable"
        DietPreference.HIGH_PROTEIN -> "Alta en proteínas"
    }
}
