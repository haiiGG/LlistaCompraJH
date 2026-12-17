// Pantalla principal de una lista de la compra: muestra productos, permite añadirlos,
// marcarlos como comprados, moverlos de categoría, compartir la lista y adjuntar fotos.
package com.example.llistadelacompraJH.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.llistadelacompraJH.ui.theme.data.Llista
import com.example.llistadelacompraJH.ui.theme.data.LlistaRepository
import com.example.llistadelacompraJH.ui.theme.model.Categoria
import com.example.llistadelacompraJH.ui.theme.model.Producte
import kotlinx.coroutines.flow.catch
import java.io.ByteArrayOutputStream

// Composable principal: pinta la lista y coordina la carga reactiva y las acciones del usuario.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    listId: String,
    listName: String,
    userId: String,
    onBack: () -> Unit
) {
    // Contexto Android necesario para resolver URIs y mostrar Toasts.
    val context = LocalContext.current
    // Repositorio de Firestore; se recuerda para no recrearlo en recomposiciones.
    val repository = remember { LlistaRepository() }
    // Estado de la lista (nombre, owner, miembros) cargado en tiempo real.
    var list by remember(listId) { mutableStateOf<Llista?>(null) }
    // Controla si el menú de opciones de la barra superior está abierto.
    var showListMenu by remember(listId) { mutableStateOf(false) }
    // Diálogo activo (crear categoría, compartir o renombrar).
    var listDialog by rememberSaveable(listId) { mutableStateOf<ListDialog?>(null) }
    // Lista de productos observada desde Firestore.
    var products by remember(listId) { mutableStateOf(emptyList<Producte>()) }
    // Texto del campo para añadir un nuevo producto.
    var productName by rememberSaveable(listId) { mutableStateOf("") }
    // Contador para forzar reintentos manuales de carga.
    var loadAttempt by remember(listId) { mutableStateOf(0) }
    // Indicadores de carga y de operación de alta en curso.
    var isLoading by remember(listId) { mutableStateOf(true) }
    var isAdding by remember(listId) { mutableStateOf(false) }
    // Errores de lectura y de escritura para mostrarlos en la UI.
    var loadError by remember(listId) { mutableStateOf<String?>(null) }
    var writeError by remember(listId) { mutableStateOf<String?>(null) }
    // Categorías disponibles y su estado de error/reintento.
    var categories by remember(listId) { mutableStateOf(emptyList<Categoria>()) }
    var categoriesError by remember(listId) { mutableStateOf<String?>(null) }
    var categoriesAttempt by remember(listId) { mutableStateOf(0) }
    // Categoría seleccionada para el siguiente producto a crear.
    var selectedCategoryId by rememberSaveable(listId) { mutableStateOf("") }

    // Per saber a quin producte li volem posar foto
    // Guarda el producto al que se asociará la foto elegida en el selector.
    var productePerFoto by remember(listId) { mutableStateOf<Producte?>(null) }
    // Selector de imagen del sistema: lee la URI, la convierte a Base64 y actualiza Firestore.
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val producte = productePerFoto ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val input = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(input)
            input?.close()
            if (bitmap != null) {
                val fotoBase64 = bitmapToBase64(bitmap)
                repository.actualitzarFotoProducte(listId, producte.id, fotoBase64) { failure ->
                    writeError = firestoreError(failure, "No se ha podido guardar la foto.")
                }
            }
        } catch (_: Exception) {
            writeError = "No se ha podido cargar la foto."
        }
    }

    // Efecto: observa los metadatos de la lista (nombre/miembros) en tiempo real.
    LaunchedEffect(repository, listId, loadAttempt) {
        repository.getLlista(listId)
            .catch { failure ->
                list = null
                writeError = firestoreError(failure, "No se han podido cargar los datos de la lista.")
            }
            .collect { list = it }
    }

    // Efecto: carga/observa categorías y las ordena alfabéticamente para la UI.
    LaunchedEffect(repository, listId, categoriesAttempt) {
        categoriesError = null
        repository.getCategories(listId)
            .catch { error ->
                categoriesError = firestoreError(error, "No se han podido cargar las categorías.")
            }
            .collect { categories = it.sortedBy { category -> category.nom.lowercase() } }
    }

    // Efecto: carga/observa productos y controla el estado de carga y errores.
    LaunchedEffect(repository, listId, loadAttempt) {
        isLoading = true
        loadError = null
        repository.getProductes(listId)
            .catch { error ->
                loadError = firestoreError(error, "No se han podido cargar los productos.")
                isLoading = false
            }
            .collect {
                products = it.sortedBy { p -> p.nom.lowercase() }
                isLoading = false
            }
    }

    // Estructura visual principal con barra superior y contenido.
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            // Barra superior: título, volver, y acciones de categoría/compartir/renombrar.
            TopAppBar(
                title = { Text((list?.nombre ?: listName).ifBlank { "Lista de la compra" }, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = { listDialog = ListDialog.CATEGORY }) {
                        Text("Nueva categoría")
                    }
                    val currentList = list
                    if (currentList != null) {
                        // Solo el propietario puede compartir la lista con otros usuarios.
                        if (currentList.ownerId == userId) {
                            IconButton(onClick = { listDialog = ListDialog.SHARE }) {
                                Icon(Icons.Default.Share, contentDescription = "Compartir lista")
                            }
                        }
                        // Menú contextual de opciones de la lista.
                        Box {
                            IconButton(onClick = { showListMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Opciones de la lista")
                            }
                            DropdownMenu(
                                expanded = showListMenu,
                                onDismissRequest = { showListMenu = false }
                            ) {
                                DropdownMenuItem(text = { Text("Cambiar nombre") }, onClick = {
                                    showListMenu = false
                                    listDialog = ListDialog.RENAME
                                })
                                if (currentList.ownerId == userId) {
                                    DropdownMenuItem(
                                        text = { Text("Eliminar lista", color = MaterialTheme.colorScheme.error) },
                                        onClick = {
                                            showListMenu = false
                                            listDialog = ListDialog.DELETE
                                        }
                                    )
                                }
                            }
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
        // Contenido: formulario de alta, errores y listado agrupado por categorías.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Afegir producte nou
            // Tarjeta con el formulario para crear un producto en la lista actual.
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Añadir producto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Campo de nombre del producto; se deshabilita mientras se guarda.
                        OutlinedTextField(
                            value = productName,
                            onValueChange = { productName = it },
                            label = { Text("Nombre del producto") },
                            placeholder = { Text("Ej. Leche") },
                            singleLine = true,
                            enabled = !isAdding,
                            modifier = Modifier.weight(1f)
                        )
                        // Botón de alta: valida estado y llama al repositorio para añadir el producto.
                        Button(
                            enabled = productName.isNotBlank() && !isAdding && !isLoading && loadError == null,
                            onClick = {
                                isAdding = true
                                writeError = null
                                repository.afegirProducte(
                                    listId = listId,
                                    nom = productName.trim(),
                                    categoryId = selectedCategoryId,
                                    onSuccess = {
                                        productName = ""
                                        isAdding = false
                                    },
                                    onFailure = { error ->
                                        writeError = firestoreError(error, "No se ha podido añadir el producto.")
                                        isAdding = false
                                    }
                                )
                            }
                        ) {
                            Text(if (isAdding) "..." else "Añadir")
                        }
                    }

                    // Selector opcional de categoría para el producto nuevo.
                    if (categories.isNotEmpty()) {
                        val selectedName = categories.firstOrNull { it.id == selectedCategoryId }?.nom
                        CategoryMenu(categories, onSelect = { selectedCategoryId = it }) { open ->
                            TextButton(onClick = open, enabled = !isAdding) {
                                Text(selectedName?.let { "Categoría: $it" } ?: "Elegir categoría")
                            }
                        }
                    }
                }
            }

            // Mensajes de error de categorías y de escritura con acción de reintento.
            categoriesError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { categoriesAttempt++ }) { Text("Reintentar categorías") }
            }
            writeError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            // Renderizado condicional: cargando, error, vacío o listado de productos.
            val error = loadError
            when {
                isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                error != null -> {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { loadAttempt++ }) { Text("Reintentar") }
                }
                products.isEmpty() && categories.isEmpty() ->
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("Todavía no hay productos en esta lista.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Agrupa productos por categoría válida; los huérfanos van a "Sin categoría".
                    val categoryIds = categories.mapTo(mutableSetOf()) { it.id }
                    val grouped = products.groupBy { product ->
                        product.categoryId.takeIf { it in categoryIds }.orEmpty()
                    }
                    // Secciones visibles: categorías reales + sección "Sin categoría" si aplica.
                    val sections = categories + listOfNotNull(
                        if ((grouped[""].orEmpty()).isNotEmpty()) Categoria(nom = "Sin categoría") else null
                    )
                    // Pinta cada sección con su cabecera y sus filas de producto.
                    for (category in sections) {
                        val sectionProducts = grouped[category.id].orEmpty()
                        if (sectionProducts.isEmpty()) continue
                        item(key = "category:${category.id}") {
                            CategoryHeader(category.nom, sectionProducts.size)
                        }
                        items(sectionProducts, key = { "product:${it.id}" }) { product ->
                            // Fila interactiva de producto: check, foto, mover de categoría y editar imagen.
                            ProductRow(
                                product = product,
                                categoryName = category.nom,
                                categories = categories,
                                onChecked = { checked ->
                                    writeError = null
                                    repository.marcarProducte(listId, product.id, checked) { failure ->
                                        writeError = firestoreError(failure, "No se ha podido actualizar el producto.")
                                    }
                                },
                                onCategorySelected = { categoryId ->
                                    if (product.categoryId != categoryId) {
                                        writeError = null
                                        repository.canviarCategoria(listId, product.id, categoryId) { failure ->
                                            writeError = firestoreError(failure, "No se ha podido mover el producto.")
                                        }
                                    }
                                },
                                // Borramos solo el producto de esta fila.
                                onDelete = {
                                    writeError = null
                                    repository.eliminarProducte(listId, product.id) { failure ->
                                        writeError = firestoreError(failure, "No se ha podido eliminar el producto.")
                                    }
                                },
                                onPhotoClick = {
                                    // Guarda el producto objetivo y abre el selector de imágenes.
                                    productePerFoto = product
                                    photoPicker.launch("image/*")
                                }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    // Gestión centralizada de diálogos según la acción solicitada por el usuario.
    val closeDialog = { listDialog = null }
    when (listDialog) {
        ListDialog.DELETE -> {
            var deleting by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { if (!deleting) closeDialog() },
                title = { Text("Eliminar lista") },
                text = {
                    Text("Se eliminar\u00e1 la lista \"$listName\" con todos sus productos y categor\u00edas para todos los usuarios. Esta acci\u00f3n no se puede deshacer.")
                },
                confirmButton = {
                    TextButton(
                        enabled = !deleting && list?.ownerId == userId,
                        onClick = {
                            deleting = true
                            repository.eliminarLlista(listId, onSuccess = {
                                closeDialog()
                                onBack()
                            }, onFailure = { failure ->
                                deleting = false
                                closeDialog()
                                writeError = failure.message ?: "No se ha podido eliminar la lista."
                            })
                        }
                    ) {
                        Text(if (deleting) "Eliminando..." else "Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(enabled = !deleting, onClick = closeDialog) { Text("Cancelar") }
                }
            )
        }
        // Diálogo para crear una categoría nueva en Firestore.
        ListDialog.CATEGORY -> ListTextDialog(
            title = "Nueva categoría",
            label = "Nombre de la categoría",
            confirmLabel = "Crear",
            failureMessage = "No se ha podido crear la categoría.",
            onDismiss = closeDialog
        ) { name, onSuccess, onFailure ->
            repository.afegirCategoria(listId, name, { categoryId ->
                selectedCategoryId = categoryId
                onSuccess()
            }, onFailure)
        }
        // Diálogo para compartir la lista con otro usuario mediante su código/UID.
        ListDialog.SHARE -> ListTextDialog(
            title = "Compartir lista",
            label = "Código de usuario",
            confirmLabel = "Dar acceso",
            description = "Pídele a la otra persona que copie su código desde Perfil. Podrá abrir y editar esta lista.",
            failureMessage = "No se ha podido compartir la lista.",
            validate = { code ->
                when {
                    code.length > 128 || code.any { it.isWhitespace() } -> "Introduce un código de usuario válido."
                    list?.members?.contains(code) == true -> "Esta persona ya tiene acceso."
                    else -> null
                }
            },
            onDismiss = closeDialog
        ) { code, onSuccess, onFailure ->
            repository.compartirLlista(listId, code, {
                onSuccess()
                Toast.makeText(context, "Acceso concedido", Toast.LENGTH_SHORT).show()
            }, onFailure)
        }
        // Diálogo para renombrar la lista actual.
        ListDialog.RENAME -> ListTextDialog(
            title = "Cambiar nombre",
            label = "Nombre de la lista",
            initialValue = list?.nombre ?: listName,
            confirmLabel = "Guardar",
            failureMessage = "No se ha podido cambiar el nombre.",
            onDismiss = closeDialog
        ) { name, onSuccess, onFailure ->
            repository.canviarNomLlista(listId, name, onSuccess, onFailure)
        }
        null -> Unit
    }
}

// Tipos de diálogo disponibles en la pantalla.
private enum class ListDialog { CATEGORY, SHARE, RENAME, DELETE }

// Cabecera de sección: muestra emoji, nombre de categoría y número de productos.
@Composable
private fun CategoryHeader(nom: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emojiPerCategoria(nom) + "  " + nom,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Fila de producto: checkbox, foto/emoji, nombre/medida y acciones (foto/categoría).
@Composable
private fun ProductRow(
    product: Producte,
    categoryName: String,
    categories: List<Categoria>,
    onChecked: (Boolean) -> Unit,
    onCategorySelected: (String) -> Unit,
    onDelete: () -> Unit,
    onPhotoClick: () -> Unit
) {
    // Pedimos confirmación para evitar borrar un producto por accidente.
    var showDeleteDialog by remember(product.id) { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar producto") },
            text = { Text("¿Quieres eliminar ${product.nom} de la lista?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Decodifica la foto Base64 solo cuando cambia el contenido.
    val bitmap = remember(product.foto) { decodeBase64(product.foto) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Marca/desmarca el producto como comprado.
            Checkbox(checked = product.comprat, onCheckedChange = onChecked)

            // Foto o imatge generica
            // Miniatura: muestra la foto del producto o un emoji representativo.
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onPhotoClick),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto de ${product.nom}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = emojiPerProducte(product.nom, categoryName),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Texto principal del producto; también permite alternar el check al pulsar.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .toggleable(value = product.comprat, role = Role.Checkbox, onValueChange = onChecked)
            ) {
                Text(
                    text = product.nom,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (product.comprat) TextDecoration.LineThrough else null,
                    color = if (product.comprat) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (product.mesura.isNotBlank()) {
                    Text(
                        text = product.mesura,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Boto per canviar foto
            // Botón explícito para cambiar o añadir la foto del producto.
            IconButton(onClick = onPhotoClick) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = "Cambiar foto de ${product.nom}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Menú para mover el producto a otra categoría.
            if (categories.isNotEmpty()) {
                CategoryMenu(categories, onCategorySelected) { open ->
                    IconButton(onClick = open) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Mover ${product.nom}")
                    }
                }
            }

            // La papelera abre el diálogo de confirmación.
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar ${product.nom}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Menú desplegable reutilizable de categorías; incluye la opción "Sin categoría".
@Composable
private fun CategoryMenu(
    categories: List<Categoria>,
    onSelect: (String) -> Unit,
    anchor: @Composable (open: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        anchor { expanded = true }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (category in listOf(Categoria(nom = "Sin categoría")) + categories) {
                DropdownMenuItem(text = { Text(category.nom) }, onClick = {
                    expanded = false
                    onSelect(category.id)
                })
            }
        }
    }
}

// Diálogo genérico de texto reutilizado para crear, compartir y renombrar.
@Composable
private fun ListTextDialog(
    title: String,
    label: String,
    confirmLabel: String,
    failureMessage: String,
    initialValue: String = "",
    description: String? = null,
    validate: (String) -> String? = { null },
    onDismiss: () -> Unit,
    onSave: (String, () -> Unit, (Exception) -> Unit) -> Unit
) {
    // Estado local del formulario del diálogo.
    var value by rememberSaveable { mutableStateOf(initialValue) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                description?.let { Text(it) }
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        error = null
                    },
                    label = { Text(label) },
                    singleLine = true,
                    enabled = !isSaving,
                    supportingText = error?.let { message -> { Text(message) } },
                    isError = error != null
                )
            }
        },
        confirmButton = {
            // Valida, guarda y delega la operación en el callback recibido.
            TextButton(
                enabled = value.isNotBlank() && !isSaving,
                onClick = {
                    val trimmed = value.trim()
                    error = validate(trimmed)
                    if (error == null) {
                        isSaving = true
                        onSave(trimmed, onDismiss) { failure ->
                            isSaving = false
                            error = firestoreError(failure, failureMessage)
                        }
                    }
                }
            ) { Text(if (isSaving) "Guardando..." else confirmLabel) }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// Converteix una foto a Base64 petit per guardar-lo a Firestore.
// Convierte un bitmap a Base64 compacto (redimensionado + JPEG) para guardarlo en Firestore.
private fun bitmapToBase64(bitmap: Bitmap): String {
    val scaled = scaleBitmap(bitmap, 300)
    val out = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}

// Redimensiona la imagen manteniendo proporción para limitar su tamaño máximo.
private fun scaleBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= maxSize && height <= maxSize) return bitmap
    val ratio = width.toFloat() / height.toFloat()
    val newWidth: Int
    val newHeight: Int
    if (width > height) {
        newWidth = maxSize
        newHeight = (maxSize / ratio).toInt()
    } else {
        newHeight = maxSize
        newWidth = (maxSize * ratio).toInt()
    }
    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

// Decodifica una cadena Base64 a Bitmap; devuelve null si está vacía o es inválida.
private fun decodeBase64(foto: String): Bitmap? {
    if (foto.isBlank()) return null
    return try {
        val bytes = Base64.decode(foto, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

// Emoji generic per categoria
// Devuelve un emoji representativo según el nombre de la categoría.
private fun emojiPerCategoria(nom: String): String {
    val n = nom.lowercase()
    return when {
        "fruta" in n -> "🍎"
        "verdura" in n -> "🥦"
        "lácte" in n || "lacte" in n || "huevo" in n -> "🥛"
        "carne" in n || "pescado" in n -> "🥩"
        "pan" in n -> "🍞"
        "despensa" in n -> "🫙"
        "bebida" in n -> "🥤"
        "limpieza" in n -> "🧽"
        "higiene" in n -> "🧴"
        "receta" in n -> "🍽️"
        else -> "🛒"
    }
}

// Emoji generic per producte (si no te foto)
// Devuelve un emoji según el nombre del producto; si no hay coincidencia usa el de la categoría.
private fun emojiPerProducte(nom: String, categoria: String): String {
    val n = nom.lowercase()
    return when {
        "manzana" in n -> "🍎"
        "plátano" in n || "platano" in n || "banana" in n -> "🍌"
        "naranja" in n -> "🍊"
        "limón" in n || "limon" in n -> "🍋"
        "tomate" in n -> "🍅"
        "lechuga" in n -> "🥬"
        "patata" in n -> "🥔"
        "cebolla" in n -> "🧅"
        "zanahoria" in n -> "🥕"
        "leche" in n -> "🥛"
        "yogur" in n -> "🥛"
        "queso" in n -> "🧀"
        "huevo" in n -> "🥚"
        "mantequilla" in n -> "🧈"
        "pollo" in n -> "🍗"
        "carne" in n -> "🥩"
        "pescado" in n -> "🐟"
        "jamón" in n || "jamon" in n -> "🥓"
        "pan" in n -> "🍞"
        "arroz" in n -> "🍚"
        "pasta" in n -> "🍝"
        "aceite" in n -> "🫒"
        "sal" in n -> "🧂"
        "azúcar" in n || "azucar" in n -> "🍬"
        "agua" in n -> "💧"
        "zumo" in n -> "🧃"
        "café" in n || "cafe" in n -> "☕"
        "detergente" in n -> "🧺"
        "jabón" in n || "jabon" in n -> "🧼"
        "lejía" in n || "lejia" in n -> "🧴"
        "suavizante" in n -> "🌸"
        "papel" in n -> "🧻"
        "gel" in n -> "🚿"
        "champú" in n || "champu" in n -> "🧴"
        "dientes" in n -> "🪥"
        "desodorante" in n -> "🧴"
        else -> emojiPerCategoria(categoria)
    }
}
