// Pantalla de recetas semanales: permite anotar comidas por día y guardarlas localmente.
package com.example.llistadelacompraJH.recipes.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Pantalla simple per apuntar les receptes de cada dia de la setmana.
// Es guarda al movil amb SharedPreferences, aixi no es perd quan es tanca l'app.
// Muestra un formulario semanal y persiste cada campo en SharedPreferences por usuario.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    userId: String,
    modifier: Modifier = Modifier
) {
    // Contexto y almacenamiento local asociado al usuario actual.
    val context = LocalContext.current
    val prefs = remember(userId) {
        context.getSharedPreferences("recetas_semanales_" + userId, Context.MODE_PRIVATE)
    }

    // Datos fijos de la UI: días de la semana y comidas de cada día.
    val dies = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    val menjars = listOf("Desayuno", "Comida", "Cena")

    // Estructura general de la pantalla con barra superior.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            // Barra superior con el título de la sección.
            TopAppBar(
                title = { Text("Recetas semanales", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        // Lista desplazable con la introducción y una tarjeta por día.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Texto introductorio de la pantalla.
            item {
                Text(
                    text = "Apunta aquí las recetas o comidas que quieres hacer cada día.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Genera una tarjeta por cada día de la semana.
            items(dies) { dia ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Título del día dentro de la tarjeta.
                        Text(
                            text = dia,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        // Campos de texto para desayuno, comida y cena de ese día.
                        menjars.forEach { menjar ->
                            val clau = dia + "_" + menjar
                            // Estado local del campo, inicializado desde el valor guardado.
                            var text by remember(clau) {
                                mutableStateOf(prefs.getString(clau, "") ?: "")
                            }

                            // Campo editable: actualiza el estado y guarda el cambio al instante.
                            OutlinedTextField(
                                value = text,
                                onValueChange = {
                                    text = it
                                    prefs.edit().putString(clau, it).apply()
                                },
                                label = { Text(menjar) },
                                placeholder = { Text("Escribe una receta...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }
            }
        }
    }
}
