package com.example.llistadelacompraJH.recipes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.llistadelacompraJH.recipes.model.CostEstimate
import com.example.llistadelacompraJH.recipes.model.Recipe

/**
 * Targeta d'una recepta amb la informació principal i el cost estimat.
 *
 * Si el cost és incomplet ho diem clarament: no volem fer creure a l'usuari
 * que sabem el preu exacte quan ens falta informació.
 */
@Composable
fun RecipeResultCard(
    recipe: Recipe,
    cost: CostEstimate,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val cardModifier = if (onClick != null) {
        modifier.fillMaxWidth().clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(MaterialTheme.colorScheme.surface)
            )

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (recipe.ingredients.isNotEmpty()) {
                    Text(
                        text = "Ingredientes: " + mainIngredients(recipe),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${cost.persons} persona(s)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = costLabel(cost),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!cost.isComplete) {
                    Text(
                        text = "Coste incompleto: no podemos calcular " +
                            cost.unknownIngredients.take(4).joinToString(", ") +
                            if (cost.unknownIngredients.size > 4) "…" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (cost.usedEstimates) {
                    Text(
                        text = "Algunas cantidades se han estimado (cucharadas, tazas, unidades).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (onClick != null) {
                    Text(
                        text = "Toca para ver la receta completa",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun mainIngredients(recipe: Recipe): String {
    val names = recipe.ingredients.take(4).map { it.name }
    val extra = if (recipe.ingredients.size > 4) "…" else ""
    return names.joinToString(", ") + extra
}

private fun costLabel(cost: CostEstimate): String {
    val price = String.format("%.2f", cost.total).replace('.', ',')
    return if (cost.isComplete) "$price €" else "parcial: $price €"
}
