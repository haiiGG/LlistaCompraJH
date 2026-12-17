// Modelo de datos de un producto de la lista de la compra.
package com.example.llistadelacompraJH.ui.theme.model

/**
 * Producto de una lista.
 * @property id identificador del documento en Firestore.
 * @property nom nombre del producto.
 * @property quantitat cantidad a comprar.
 * @property categoryId categoría a la que pertenece.
 * @property comprat si ya ha sido comprado.
 * @property mesura medida del ingrediente (opcional, por compatibilidad con datos antiguos).
 * @property foto foto del producto en Base64 (pequeña); si está vacía se muestra un icono genérico.
 */
data class Producte(
    val id: String = "",
    val nom: String = "",
    val quantitat: Int = 1,
    val categoryId: String = "",
    val comprat: Boolean = false,
    // Medida del ingrediente (opcional, por compatibilidad con datos antiguos)
    val mesura: String = "",
    // Foto del producto en Base64 (pequeña). Si está vacío, se muestra un icono genérico.
    val foto: String = ""
)
