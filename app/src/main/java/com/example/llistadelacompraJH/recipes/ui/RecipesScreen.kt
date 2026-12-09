package com.example.llistadelacompraJH.recipes.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Contenidor de la secció "Recetas".
 *
 * S'encarrega de la navegació interna entre el formulari i els resultats.
 * Ho fem amb un estat del ViewModel i un BackHandler, sense Navigation Compose,
 * per seguir el mateix estil que la resta de l'aplicació.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    userId: String,
    modifier: Modifier = Modifier,
    viewModel: RecipeViewModel = viewModel()
) {
    BackHandler(enabled = viewModel.step != RecipesStep.Form) {
        if (viewModel.step is RecipesStep.Detail) {
            viewModel.closeDetail()
        } else {
            viewModel.goToForm()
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
                navigationIcon = {
                    when (viewModel.step) {
                        RecipesStep.Form -> Unit

                        RecipesStep.Results -> IconButton(onClick = viewModel::goToForm) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }

                        is RecipesStep.Detail -> IconButton(onClick = viewModel::closeDetail) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver a los resultados"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        when (val step = viewModel.step) {
            RecipesStep.Form -> RecipeFormScreen(
                viewModel = viewModel,
                modifier = contentModifier
            )

            RecipesStep.Results -> RecipeResultsScreen(
                viewModel = viewModel,
                modifier = contentModifier
            )

            is RecipesStep.Detail -> RecipeDetailScreen(
                recipe = step.recipe,
                cost = step.cost,
                userId = userId,
                onBack = viewModel::closeDetail,
                modifier = contentModifier
            )
        }
    }
}
