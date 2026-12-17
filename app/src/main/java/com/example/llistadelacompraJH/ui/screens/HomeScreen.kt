// Pantalla principal de la app: muestra las listas de la compra del usuario,
// permite recargarlas desde Firestore y crear nuevas listas mediante un diálogo.
package com.example.llistadelacompraJH.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.llistadelacompraJH.ui.theme.LlistaDeLaCompraJHTheme
import com.example.llistadelacompraJH.ui.theme.data.Llista
import com.example.llistadelacompraJH.ui.theme.data.LlistaRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.catch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Composable principal de "Mis listas": carga datos del usuario y pinta la UI según el estado.
fun HomeScreen(
    userId: String,
    modifier: Modifier = Modifier,
    onLlistaClick: ((Llista) -> Unit)? = null,
    repository: LlistaRepository = remember { LlistaRepository() }
) {
    // Estado en memoria de las listas recibidas desde Firestore.
    var llistes by remember { mutableStateOf<List<Llista>>(emptyList()) }
    // Indica si la carga inicial/recarga está en curso.
    var isLoading by remember { mutableStateOf(true) }
    // Controla la visibilidad del diálogo de creación de lista.
    var showCreateDialog by remember { mutableStateOf(false) }
    // Mensaje de error de carga; null cuando no hay fallo.
    var loadError by remember { mutableStateOf<String?>(null) }
    // Contador usado para forzar un reintento de carga.
    var loadAttempt by remember { mutableStateOf(0) }
    // Indica si se está guardando una lista nueva.
    var isCreating by remember { mutableStateOf(false) }
    // Mensaje de error al crear una lista; null cuando no hay fallo.
    var createError by remember { mutableStateOf<String?>(null) }

    // Carga/observa las listas del usuario cada vez que cambian repositorio, usuario o intento.
    LaunchedEffect(repository, userId, loadAttempt) {
        isLoading = true
        loadError = null
        repository.getLlistesUsuari(userId)
            // Captura errores del Flow y los transforma en un mensaje para la UI.
            .catch { error ->
                Log.w("ShoppingLists", "List loading failed", error)
                loadError = firestoreError(error, "No se han podido cargar las listas.")
                isLoading = false
            }
            // Recoge las listas emitidas y actualiza el estado de pantalla.
            .collect { llistesObtingudes ->
                llistes = llistesObtingudes
                isLoading = false
            }
    }

    // Estructura base de la pantalla con barra superior y botón flotante.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            // Barra superior con título y subtítulo de la sección.
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mis listas",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Organiza tu compra fácilmente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            // FAB que abre el diálogo para crear una nueva lista.
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Crear lista"
                )
            }
        }
    ) { innerPadding ->
        // Contenedor principal del contenido, con padding del Scaffold.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            val screenError = loadError
            when {
                // Estado de error: muestra mensaje y acción para reintentar la carga.
                screenError != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(screenError, color = MaterialTheme.colorScheme.onBackground)
                        TextButton(onClick = { loadAttempt++ }) {
                            Text("Reintentar")
                        }
                    }
                }

                // Estado de carga: muestra indicador circular centrado.
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Estado vacío: no hay listas y se invita a crear la primera.
                llistes.isEmpty() -> {
                    EmptyStateContent(
                        onCrearClick = { showCreateDialog = true }
                    )
                }

                // Estado con datos: lista desplazable de tarjetas de compra.
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(4.dp)) }

                        // Cabecera con el recuento total de listas.
                        item {
                            Text(
                                text = if (llistes.size == 1) "1 lista" else "${llistes.size} listas",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Renderiza una tarjeta por cada lista; la clave evita recomposiciones innecesarias.
                        items(llistes, key = { it.id }) { llista ->
                            LlistaCard(
                                llista = llista,
                                onClick = onLlistaClick?.let { callback -> { callback(llista) } }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }

            // Muestra el diálogo de creación cuando el usuario lo solicita.
            if (showCreateDialog) {
                CrearLlistaDialog(
                    isCreating = isCreating,
                    createError = createError,
                    onDismiss = {
                        // Cierra el diálogo y limpia el error de creación.
                        showCreateDialog = false
                        createError = null
                    },
                    onConfirm = { nomLlista ->
                        // Lanza la creación en Firestore y actualiza estados según resultado.
                        isCreating = true
                        createError = null
                        repository.crearLlista(
                            nombre = nomLlista,
                            usuariId = userId,
                            onSuccess = {
                                isCreating = false
                                showCreateDialog = false
                            },
                            onFailure = { error ->
                                Log.w("ShoppingLists", "List creation failed", error)
                                isCreating = false
                                createError = firestoreError(
                                    error,
                                    "No se ha podido guardar la lista. Inténtalo de nuevo."
                                )
                            }
                        )
                    }
                )
            }
        }
    }
}

// Convierte errores de Firestore en mensajes legibles para la interfaz.
internal fun firestoreError(error: Throwable, fallback: String): String {
    return if ((error as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        "Firestore ha denegado el acceso. Revisa los permisos del proyecto."
    } else {
        fallback
    }
}

@Composable
// Tarjeta clickable que resume una lista: nombre, número de miembros y acceso al detalle.
fun LlistaCard(
    llista: Llista,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono decorativo que identifica visualmente la lista.
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Texto principal: nombre de la lista y cantidad de miembros.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = llista.nombre.ifBlank { "Sin nombre" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (llista.members.size == 1) "1 miembro" else "${llista.members.size} miembros",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Indicador visual de navegación al detalle.
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
// Contenido mostrado cuando el usuario aún no tiene listas creadas.
fun EmptyStateContent(
    onCrearClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Ilustración simple con icono para el estado vacío.
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Todavía no tienes listas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Crea tu primera lista y empieza a organizar la compra.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        // Botón principal para iniciar la creación de la primera lista.
        Button(onClick = onCrearClick) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Crear nueva lista")
        }
    }
}

@Composable
// Diálogo para introducir el nombre y confirmar la creación de una lista nueva.
fun CrearLlistaDialog(
    isCreating: Boolean,
    createError: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // Estado local del campo de texto del nombre de la lista.
    var nomLlista by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isCreating) onDismiss() },
        title = {
            Text(text = "Nueva lista de la compra")
        },
        text = {
            Column {
                Text(
                    text = "Pon un nombre para identificar tu lista.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                // Campo de entrada del nombre; se deshabilita mientras se guarda.
                OutlinedTextField(
                    value = nomLlista,
                    onValueChange = { nomLlista = it },
                    label = { Text("Nombre de la lista") },
                    placeholder = { Text("Ej. Compra semanal") },
                    enabled = !isCreating,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Mensaje de error de creación, visible solo si existe.
                if (createError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = createError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            // Confirma la creación; evita dobles envíos y nombres vacíos.
            TextButton(
                onClick = { onConfirm(nomLlista.trim()) },
                enabled = !isCreating && nomLlista.isNotBlank()
            ) {
                Text(if (isCreating) "Guardando..." else "Crear")
            }
        },
        dismissButton = {
            // Cancela y cierra el diálogo si no hay una creación en curso.
            TextButton(onClick = onDismiss, enabled = !isCreating) {
                Text("Cancelar")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
// Vista previa de diseño para inspeccionar una tarjeta de lista en el editor.
fun HomeScreenPreview() {
    LlistaDeLaCompraJHTheme {
        LlistaCard(
            llista = Llista(
                id = "1",
                nombre = "Compra de la semana",
                members = listOf("user1", "user2")
            )
        )
    }
}
