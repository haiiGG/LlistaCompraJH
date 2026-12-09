package com.example.llistadelacompraJH.recipes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.llistadelacompraJH.recipes.model.CostEstimate
import com.example.llistadelacompraJH.recipes.model.Recipe
import com.example.llistadelacompraJH.ui.theme.data.Llista
import com.example.llistadelacompraJH.ui.theme.data.LlistaRepository
import com.example.llistadelacompraJH.ui.theme.data.ProducteNou

/**
 * Pantalla de detall d'una recepta.
 *
 * Mostra la imatge, els ingredients complets, l'elaboració pas a pas i el cost
 * orientatiu. Des d'aquí també podem afegir els ingredients a una llista.
 */
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    cost: CostEstimate,
    userId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repository = remember { LlistaRepository() }
    val listesFlow = remember(userId) { repository.getLlistesUsuari(userId) }
    val listes by listesFlow.collectAsState(initial = emptyList())

    var showListDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val steps = remember(recipe.id) { parseSteps(recipe.instructions) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                val etiquetes = listOf(recipe.category, recipe.area)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (etiquetes.isNotEmpty()) {
                    Text(
                        text = etiquetes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            CostCard(cost)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showListDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Añadir ingredientes a una lista")
                }

                message?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ingredientes (${recipe.ingredients.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (recipe.ingredients.isEmpty()) {
                    Text(
                        text = "La API no ha devuelto ingredientes para esta receta.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        itemsIndexed(recipe.ingredients) { index, ingredient ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = ingredient.measure.ifBlank { "al gusto" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Elaboración",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (steps.isEmpty()) {
                    Text(
                        text = "La API no ha devuelto instrucciones para esta receta.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        itemsIndexed(steps) { index, step ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "Aviso: revisa siempre los ingredientes, las etiquetas y las posibles " +
                        "trazas. Esta aplicación no puede garantizar que una receta esté libre de " +
                        "alérgenos, aunque hayamos aplicado tus filtros.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        item {
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver a los resultados")
            }
        }
    }

    if (showListDialog) {
        AddToListDialog(
            recipe = recipe,
            listes = listes,
            repository = repository,
            onDismiss = { showListDialog = false },
            onResult = { result ->
                showListDialog = false
                message = result
            }
        )
    }
}

@Composable
private fun CostCard(cost: CostEstimate) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Coste estimado: ${costLabel(cost)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Para ${cost.persons} persona(s).")

            if (!cost.isComplete) {
                Text(
                    text = "No podemos calcular el coste completo. Nos faltan datos de: " +
                        cost.unknownIngredients.take(6).joinToString(", ") +
                        if (cost.unknownIngredients.size > 6) "…" else "",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (cost.usedEstimates) {
                Text(
                    text = "Algunas cantidades se han estimado (cucharadas, tazas o unidades).",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "Precio orientativo: no incluye ofertas ni tiendas concretas.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AddToListDialog(
    recipe: Recipe,
    listes: List<Llista>,
    repository: LlistaRepository,
    onDismiss: () -> Unit,
    onResult: (String) -> Unit
) {
    var selectedId by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Añadir ingredientes") },
        text = {
            if (listes.isEmpty()) {
                Text(
                    "No tienes ninguna lista de la compra. Crea una desde la pestaña " +
                        "Home y vuelve a intentarlo."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Elige la lista donde quieres añadir los ingredientes de " +
                            "\"${recipe.name}\":",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    listes.forEach { list ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !saving) { selectedId = list.id }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedId == list.id,
                                onClick = { selectedId = list.id },
                                enabled = !saving
                            )
                            Text(list.nombre)
                        }
                    }

                    Text(
                        text = "Los productos nuevos se guardarán en la categoría «Recetas».",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (saving) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            Text("Añadiendo ingredientes…")
                        }
                    }

                    error?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (listes.isNotEmpty()) {
                Button(
                    enabled = selectedId != null && !saving,
                    onClick = {
                        val listId = selectedId ?: return@Button
                        saving = true
                        error = null

                        val productes = recipe.ingredients.map {
                            ProducteNou(nom = it.name, mesura = it.measure)
                        }

                        repository.afegirProductes(
                            listId = listId,
                            productes = productes,
                            onSuccess = { afegits, omesos ->
                                saving = false
                                val result = when {
                                    afegits == 0 ->
                                        "No se ha añadido nada: los ingredientes ya estaban en la lista."

                                    omesos == 0 ->
                                        "Se han añadido $afegits ingredientes a la lista."

                                    else ->
                                        "Se han añadido $afegits ingredientes ($omesos ya estaban en la lista)."
                                }
                                onResult(result)
                            },
                            onFailure = {
                                saving = false
                                error = "No se han podido añadir los ingredientes. Inténtalo de nuevo."
                            }
                        )
                    }
                ) {
                    Text("Añadir")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * TheMealDB no sempre separa els passos amb el mateix format. Tallem pels
 * salts de línia i traiem els fragments buits o massa curts.
 */
private fun parseSteps(instructions: String): List<String> {
    if (instructions.isBlank()) return emptyList()

    return instructions
        .replace("\r\n", "\n")
        .split(Regex("\\n+"))
        .map { it.trim() }
        .filter { it.length > 2 }
}

private fun costLabel(cost: CostEstimate): String {
    val price = String.format("%.2f", cost.total).replace('.', ',')
    return if (cost.isComplete) "$price €" else "parcial $price €"
}
