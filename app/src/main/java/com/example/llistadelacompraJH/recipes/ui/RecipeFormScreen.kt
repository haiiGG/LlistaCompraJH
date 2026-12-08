package com.example.llistadelacompraJH.recipes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.llistadelacompraJH.recipes.model.Allergen
import com.example.llistadelacompraJH.recipes.model.DietPreference
import com.example.llistadelacompraJH.recipes.model.MaxTime
import com.example.llistadelacompraJH.recipes.model.MenuMode
import com.example.llistadelacompraJH.recipes.ui.components.FormSection
import com.example.llistadelacompraJH.recipes.ui.components.MultiChoiceChips
import com.example.llistadelacompraJH.recipes.ui.components.PersonsCounter
import com.example.llistadelacompraJH.recipes.ui.components.SimpleInput
import com.example.llistadelacompraJH.recipes.ui.components.SingleChoiceChips

/**
 * Formulari de personalització de les receptes.
 *
 * Tots els camps estan connectats al RecipeViewModel: la pantalla no guarda
 * estat propi, només pinta el que li diu el ViewModel.
 */
@Composable
fun RecipeFormScreen(
    viewModel: RecipeViewModel,
    modifier: Modifier = Modifier
) {
    val budgetLabel = when (viewModel.mode) {
        MenuMode.INDIVIDUAL -> "Presupuesto por receta (€)"
        MenuMode.DAILY -> "Presupuesto del día (€)"
        MenuMode.WEEKLY -> "Presupuesto de la semana (€)"
    }

    val budgetHint = when (viewModel.mode) {
        MenuMode.INDIVIDUAL -> "Dinero máximo que quieres gastar en una receta."
        MenuMode.DAILY -> "Dinero máximo para desayuno, comida y cena del día."
        MenuMode.WEEKLY -> "Dinero máximo para los 7 días completos."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Dinos qué necesitas y buscaremos recetas reales en TheMealDB.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1. Tipus de menú
        item {
            FormSection(title = "Tipo de menú") {
                SingleChoiceChips(
                    options = MenuMode.entries,
                    selected = viewModel.mode,
                    label = ::modeLabel,
                    onSelect = viewModel::onModeChange
                )
            }
        }

        // 2. Pressupost i persones
        item {
            FormSection(
                title = "Presupuesto y personas",
                subtitle = budgetHint
            ) {
                SimpleInput(
                    value = viewModel.budgetText,
                    onValueChange = viewModel::onBudgetChange,
                    label = budgetLabel,
                    placeholder = "Ej. 25",
                    keyboardType = KeyboardType.Decimal
                )

                Text(
                    text = "Número de personas",
                    style = MaterialTheme.typography.bodyMedium
                )
                PersonsCounter(
                    persons = viewModel.persons,
                    onChange = viewModel::onPersonsChange
                )
            }
        }

        // 3. Al·lèrgens (exclusió estricta)
        item {
            FormSection(
                title = "Alergias e intolerancias",
                subtitle = "Se tratarán como exclusiones estrictas. Puedes elegir varias."
            ) {
                MultiChoiceChips(
                    options = Allergen.entries,
                    selected = viewModel.selectedAllergies,
                    label = { it.label },
                    onToggle = viewModel::onAllergyToggle
                )

                if (Allergen.OTHER in viewModel.selectedAllergies) {
                    SimpleInput(
                        value = viewModel.otherAllergyText,
                        onValueChange = viewModel::onOtherAllergyChange,
                        label = "Otras alergias o intolerancias",
                        placeholder = "Sepáralas con comas",
                        singleLine = false,
                        minLines = 2
                    )
                }
            }
        }

        // 4. Aliments que no agraden
        item {
            FormSection(
                title = "Alimentos que no te gustan",
                subtitle = "Los evitaremos igual que las alergias, pero no son una alerta médica."
            ) {
                SimpleInput(
                    value = viewModel.dislikesText,
                    onValueChange = viewModel::onDislikesChange,
                    label = "Ingredientes o alimentos",
                    placeholder = "Ej. cebolla, cilantro",
                    singleLine = false,
                    minLines = 2
                )
            }
        }

        // 5. Preferències alimentàries
        item {
            FormSection(
                title = "Preferencia alimentaria",
                subtitle = "TheMealDB no tiene datos nutricionales: 'Saludable' y 'Alta en proteínas' serán orientativas."
            ) {
                SingleChoiceChips(
                    options = DietPreference.entries,
                    selected = viewModel.preference,
                    label = ::preferenceLabel,
                    onSelect = viewModel::onPreferenceChange
                )
            }
        }

        // 6. Temps de preparació
        item {
            FormSection(
                title = "Tiempo de preparación",
                subtitle = "TheMealDB no proporciona el tiempo de preparación, así que este filtro no se puede aplicar realmente."
            ) {
                SingleChoiceChips(
                    options = MaxTime.entries,
                    selected = viewModel.maxTime,
                    label = ::maxTimeLabel,
                    onSelect = viewModel::onMaxTimeChange
                )
            }
        }

        // Avís de seguretat alimentària
        item {
            Text(
                text = "Aviso: revisa siempre los ingredientes, las etiquetas y las posibles trazas. " +
                    "Esta aplicación no puede garantizar que una receta esté libre de alérgenos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Error de validació
        viewModel.formError?.let { error ->
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // Botó de generar
        item {
            Button(
                onClick = viewModel::generateRecipes,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Generar recetas")
            }
        }
    }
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

private fun maxTimeLabel(maxTime: MaxTime): String {
    return when (maxTime) {
        MaxTime.UNDER_15 -> "< 15 min"
        MaxTime.UNDER_30 -> "< 30 min"
        MaxTime.UNDER_45 -> "< 45 min"
        MaxTime.NO_LIMIT -> "Sin límite"
    }
}
