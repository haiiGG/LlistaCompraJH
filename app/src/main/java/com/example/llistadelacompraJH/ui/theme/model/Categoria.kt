// Modelo de datos de una categoría de productos (documento dentro de una lista).
package com.example.llistadelacompraJH.ui.theme.model

/**
 * Categoría usada para agrupar productos (Fruta, Limpieza, etc.).
 * @property id identificador del documento en Firestore.
 * @property nom nombre de la categoría.
 */
data class Categoria(
    val id: String = "",
    val nom: String = ""
)
