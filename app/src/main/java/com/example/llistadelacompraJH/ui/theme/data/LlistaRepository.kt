// Repositorio de acceso a Firestore para listas, categorías y productos de la compra.
// Centraliza lecturas reactivas (Flows) y operaciones de escritura/actualización.
package com.example.llistadelacompraJH.ui.theme.data

import com.example.llistadelacompraJH.ui.theme.model.Categoria
import com.example.llistadelacompraJH.ui.theme.model.Producte
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Capa de datos: encapsula todas las operaciones contra la colección "lists" de Firestore.
class LlistaRepository {
    // Obtenim una instancia de la base de dades Firestore
    // Instancia singleton de Firestore obtenida desde el gestor central de Firebase.
    private val db = FirebaseManager.db

    // Crea una nueva lista con propietario/miembros y, tras crearla, inserta datos iniciales.
    fun crearLlista(
        nombre: String,
        usuariId: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        // Creem l'objecte Llista
        // Construye el documento de lista con metadatos básicos y marca de tiempo.
        val llista = Llista(
            nombre = nombre,
            ownerId = usuariId,
            members = listOf(usuariId),
            createdAt = Timestamp.now()
        )

        // Afegim la llista a la base de dades
        // Inserta la lista y, si tiene éxito, crea categorías/productos predeterminados.
        db.collection("lists")
            .add(llista)
            .addOnSuccessListener { doc ->
                // Quan es crea la llista, afegim categories i productes per defecte.
                crearCategoriesInicials(
                    listId = doc.id,
                    onSuccess = onSuccess,
                    onFailure = { onSuccess() } // si falla, igual obrim la llista
                )
            }
            .addOnFailureListener { onFailure(it) }
    }

    // Observa en tiempo real las listas donde el usuario es miembro.
    fun getLlistesUsuari(usuariId: String): Flow<List<Llista>> =
        db.collection("lists")
            .whereArrayContains("members", usuariId)
            .observeDocuments { it.toObject(Llista::class.java) }

    // Observa en tiempo real una lista concreta por su ID (o null si no existe).
    fun getLlista(listId: String): Flow<Llista?> = callbackFlow {
        val listener = listDocument(listId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            try {
                trySend(snapshot?.toObject(Llista::class.java))
            } catch (failure: RuntimeException) {
                close(failure)
            }
        }
        // Elimina el listener de Firestore al cancelar el flujo.
        awaitClose { listener.remove() }
    }

    // Comparte la lista añadiendo el UID de otro usuario al array "members".
    fun compartirLlista(
        listId: String,
        memberId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        listDocument(listId).update("members", FieldValue.arrayUnion(memberId))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Actualiza el nombre de la lista.
    fun canviarNomLlista(
        listId: String,
        nom: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        listDocument(listId).update("nombre", nom)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Observa en tiempo real los productos (items) de una lista.
    fun getProductes(listId: String): Flow<List<Producte>> =
        items(listId).observeDocuments { document ->
            document.toObject(Producte::class.java)?.copy(id = document.id)
        }

    // Añade un producto nuevo a la lista con estado inicial "no comprado".
    fun afegirProducte(
        listId: String,
        nom: String,
        categoryId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        items(listId)
            .add(mapOf("nom" to nom, "comprat" to false, "categoryId" to categoryId, "foto" to ""))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Actualiza la foto (Base64) de un producto existente.
    fun actualitzarFotoProducte(
        listId: String,
        productId: String,
        foto: String,
        onFailure: (Exception) -> Unit
    ) {
        items(listId).document(productId)
            .update("foto", foto)
            .addOnFailureListener { onFailure(it) }
    }

    // Marca o desmarca un producto como comprado.
    fun marcarProducte(
        listId: String,
        productId: String,
        comprat: Boolean,
        onFailure: (Exception) -> Unit
    ) {
        items(listId).document(productId)
            .update("comprat", comprat)
            .addOnFailureListener { onFailure(it) }
    }

    // Observa en tiempo real las categorías de una lista.
    fun getCategories(listId: String): Flow<List<Categoria>> =
        categories(listId).observeDocuments { document ->
            document.toObject(Categoria::class.java)?.copy(id = document.id)
        }

    // Crea una categoría nueva y devuelve su ID mediante callback.
    fun afegirCategoria(
        listId: String,
        nom: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        categories(listId)
            .add(mapOf("nom" to nom))
            .addOnSuccessListener { onSuccess(it.id) }
            .addOnFailureListener { onFailure(it) }
    }

    // Cambia la categoría asignada a un producto.
    fun canviarCategoria(
        listId: String,
        productId: String,
        categoryId: String,
        onFailure: (Exception) -> Unit
    ) {
        items(listId).document(productId)
            .update("categoryId", categoryId)
            .addOnFailureListener { onFailure(it) }
    }

    /**
     * Afegeix varios productes a una llista d'una sola vegada (batch).
     *
     * Abans d'afegir, comprova quins noms ja existeixen per no duplicar-los.
     * Si la categoria "Recetas" no existeix, la crea automaticament.
     */
    // Inserta varios productos en lote evitando duplicados y creando "Recetas" si hace falta.
    fun afegirProductes(
        listId: String,
        productes: List<ProducteNou>,
        onSuccess: (afegits: Int, omesos: Int) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val itemsRef = items(listId)
        val categoriesRef = categories(listId)

        // Lee primero los productos existentes para detectar duplicados por nombre normalizado.
        itemsRef.get()
            .addOnSuccessListener { itemsSnapshot ->
                categoriesRef.get()
                    .addOnSuccessListener { categoriesSnapshot ->
                        try {
                            // Conjunto de nombres ya existentes (normalizados) para comparar rápido.
                            val nomsExistents = itemsSnapshot.documents
                                .mapNotNull { it.toObject(Producte::class.java)?.nom }
                                .map { normalitzarNom(it) }
                                .toSet()

                            // Filtra productos nuevos, descartando vacíos o repetidos.
                            val nous = mutableListOf<ProducteNou>()
                            var omesos = 0
                            productes.forEach { producte ->
                                val clau = normalitzarNom(producte.nom)
                                if (clau.isEmpty()) return@forEach
                                val repetit = clau in nomsExistents ||
                                    nous.any { normalitzarNom(it.nom) == clau }
                                if (repetit) {
                                    omesos++
                                } else {
                                    nous += producte
                                }
                            }

                            // Si no hay nada que añadir, informa del resultado sin escribir en Firestore.
                            if (nous.isEmpty()) {
                                onSuccess(0, omesos)
                                return@addOnSuccessListener
                            }

                            // Prepara un batch para crear categoría (si falta) y productos en una sola operación.
                            val batch = db.batch()
                            val categoriaRecetas = categoriesSnapshot.documents
                                .mapNotNull { it.toObject(Categoria::class.java)?.copy(id = it.id) }
                                .firstOrNull { normalitzarNom(it.nom) == "recetas" }

                            // Reutiliza "Recetas" si existe; si no, la crea dentro del mismo batch.
                            val categoryId = categoriaRecetas?.id ?: run {
                                val novaCategoria = categoriesRef.document()
                                batch.set(novaCategoria, mapOf("nom" to "Recetas"))
                                novaCategoria.id
                            }

                            // Añade cada producto nuevo al batch con sus campos iniciales.
                            nous.forEach { producte ->
                                val document = itemsRef.document()
                                batch.set(
                                    document,
                                    mapOf(
                                        "nom" to producte.nom,
                                        "comprat" to false,
                                        "categoryId" to categoryId,
                                        "mesura" to producte.mesura,
                                        "quantitat" to producte.quantitat,
                                        "foto" to ""
                                    )
                                )
                            }

                            // Confirma el batch y devuelve cuántos se añadieron/omitieron.
                            batch.commit()
                                .addOnSuccessListener { onSuccess(nous.size, omesos) }
                                .addOnFailureListener { onFailure(it) }
                        } catch (failure: Exception) {
                            // Captura errores locales de mapeo/normalización y los propaga.
                            onFailure(failure)
                        }
                    }
                    .addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener { onFailure(it) }
    }

    // Crea les categories i productes predeterminats d'una llista nova.
    // Crea en un batch las categorías y productos predeterminados para una lista nueva.
    fun crearCategoriesInicials(
        listId: String,
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {
        val categoriesRef = categories(listId)
        val itemsRef = items(listId)
        val batch = db.batch()

        // Recorre la plantilla predefinida y genera documentos de categoría y de producto.
        categoriesPredeterminades.forEach { (nomCategoria, productes) ->
            val catDoc = categoriesRef.document()
            batch.set(catDoc, mapOf("nom" to nomCategoria))
            productes.forEach { nomProducte ->
                val itemDoc = itemsRef.document()
                batch.set(
                    itemDoc,
                    mapOf(
                        "nom" to nomProducte,
                        "comprat" to false,
                        "categoryId" to catDoc.id,
                        "foto" to ""
                    )
                )
            }
        }

        // Ejecuta la creación masiva de forma atómica.
        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Normaliza un nombre (minúsculas, trim y sin acentos) para comparar duplicados.
    private fun normalitzarNom(nom: String): String {
        val senseAccents = java.text.Normalizer.normalize(
            nom.trim().lowercase(),
            java.text.Normalizer.Form.NFD
        )
        return senseAccents.replace("\\p{M}+".toRegex(), "")
    }

    // Helpers para obtener referencias a subcolecciones/documentos de una lista.
    // Llegim les dues subcol·leccions del servidor i ho eliminem tot en un sol lot.
    fun eliminarLlista(listId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        var step = "leer los productos"
        items(listId).get(Source.SERVER)
            .onSuccessTask { products ->
                step = "leer las categorías"
                categories(listId).get(Source.SERVER).onSuccessTask { categories ->
                    step = "eliminar la lista y su contenido"
                    val batch = db.batch()
                    products.documents.forEach { batch.delete(it.reference) }
                    categories.documents.forEach { batch.delete(it.reference) }
                    batch.delete(listDocument(listId))
                    batch.commit()
                }
            }
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { failure ->
                android.util.Log.e("EliminarLista", "Error al $step", failure)
                val code = (failure as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                val detail = when (code?.name) {
                    "PERMISSION_DENIED" -> "Revisa las reglas publicadas en Firestore."
                    "UNAVAILABLE" -> "Comprueba la conexión a Internet e inténtalo de nuevo."
                    else -> "Consulta EliminarLista en Logcat."
                }
                onFailure(IllegalStateException("Error al $step (${code?.name ?: failure.javaClass.simpleName}). $detail", failure))
            }
    }

    // Eliminamos el producto por su ID. La lista se actualiza automáticamente.
    fun eliminarProducte(listId: String, productId: String, onFailure: (Exception) -> Unit) {
        items(listId).document(productId)
            .delete()
            .addOnFailureListener { onFailure(it) }
    }

    private fun categories(listId: String) = listDocument(listId).collection("categories")
    private fun items(listId: String) = listDocument(listId).collection("items")
    private fun listDocument(listId: String) = db.collection("lists").document(listId)

    // Convierte una Query de Firestore en un Flow reactivo mapeando cada documento.
    private fun <T : Any> Query.observeDocuments(
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> = callbackFlow {
        val listener = addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val items = snapshot?.documents.orEmpty().mapNotNull { document ->
                try {
                    mapper(document)
                } catch (_: RuntimeException) {
                    // Ignora documentos malformados para no romper la colección completa.
                    null
                }
            }
            trySend(items)
        }
        // Libera el listener cuando el colector deja de observar.
        awaitClose { listener.remove() }
    }
}

/**
 * Dades minimes d'un producte nou que volem afegir des d'una recepta.
 */
// Modelo simple para altas masivas desde recetas (nombre, medida y cantidad).
data class ProducteNou(
    val nom: String,
    val mesura: String = "",
    val quantitat: Int = 1
)

// Categories i productes que es creen per defecte a cada llista nova.
// Plantilla de categorías y productos iniciales que se cargan al crear una lista.
private val categoriesPredeterminades = linkedMapOf(
    "Fruta" to listOf("Manzanas", "Plátanos", "Naranjas", "Limones"),
    "Verdura" to listOf("Tomates", "Lechuga", "Patatas", "Cebolla", "Zanahorias"),
    "Lácteos y huevos" to listOf("Leche", "Yogures", "Queso", "Huevos", "Mantequilla"),
    "Carne y pescado" to listOf("Pollo", "Carne picada", "Pescado", "Jamón"),
    "Panadería" to listOf("Pan", "Pan de molde"),
    "Despensa" to listOf("Arroz", "Pasta", "Aceite de oliva", "Sal", "Azúcar", "Tomate frito"),
    "Bebidas" to listOf("Agua", "Zumo", "Café"),
    "Limpieza" to listOf("Detergente", "Jabón de platos", "Lejía", "Suavizante", "Papel higiénico"),
    "Higiene" to listOf("Gel de ducha", "Champú", "Pasta de dientes", "Desodorante")
)
