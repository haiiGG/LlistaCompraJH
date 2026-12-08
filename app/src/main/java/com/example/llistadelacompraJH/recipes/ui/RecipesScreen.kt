package com.example.llistadelacompraJH.recipes.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.llistadelacompraJH.recipes.data.RecipeRepository
import com.example.llistadelacompraJH.recipes.model.MealSummary
import retrofit2.HttpException
import java.io.IOException

/**
 * PANTALLA TEMPORAL DE LA FASE 3.
 *
 * L'objectiu d'aquesta pantalla és comprovar que la connexió amb TheMealDB
 * funciona de veritat: carrega unes quantes receptes de la categoria Pasta
 * i les mostra amb la seva imatge.
 *
 * A la Fase 4 aquesta pantalla es convertirà en el formulari de debò.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    modifier: Modifier = Modifier,
    repository: RecipeRepository = remember { RecipeRepository() }
) {
    var recipes by remember { mutableStateOf<List<MealSummary>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Si l'usuari prem "Reintentar", incrementem aquest comptador i el
    // LaunchedEffect es torna a executar.
    var attempt by remember { mutableStateOf(0) }

    LaunchedEffect(repository, attempt) {
        isLoading = true
        errorMessage = null

        try {
            // Fase 3: demanem una categoria coneguda per provar la connexió.
            recipes = repository.summariesByCategory("Pasta").take(6)
            Log.d("Recetas", "TheMealDB ha devuelto ${recipes.size} recetas de Pasta")
        } catch (failure: Exception) {
            // Traduïm els errors més habituals a missatges entenedors.
            errorMessage = when (failure) {
                is IOException -> "No hay conexión a internet. Revisa tu red."
                is HttpException -> "TheMealDB ha respondido con un error (${failure.code()})."
                else -> "No se han podido cargar las recetas."
            }
            Log.w("Recetas", "Error al cargar recetas", failure)
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Recetas",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val error = errorMessage

            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                error != null -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(error)
                    Button(onClick = { attempt++ }) {
                        Text("Reintentar")
                    }
                }

                recipes.isEmpty() -> Text(
                    text = "No se han encontrado recetas.",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Fase 3: conexión real con TheMealDB",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(recipes, key = { it.id }) { recipe ->
                        RecipePreviewCard(recipe)
                    }
                }
            }
        }
    }
}

/**
 * Targeta senzilla per comprovar que arriben el nom i la imatge.
 * A la Fase 6 la substituirem per la targeta definitiva.
 */
@Composable
private fun RecipePreviewCard(recipe: MealSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Text(
                text = recipe.name,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
