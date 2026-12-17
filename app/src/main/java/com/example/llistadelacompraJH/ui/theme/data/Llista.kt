// Modelo de datos de una lista de la compra (documento de Firestore).
package com.example.llistadelacompraJH.ui.theme.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Representa una lista de la compra.
 * @property id identificador del documento en Firestore.
 * @property nombre nombre visible de la lista.
 * @property ownerId usuario que creó la lista.
 * @property members usuarios con acceso a la lista.
 * @property createdAt fecha de creación.
 */
data class Llista(
    @DocumentId
    val id: String = "",
    val nombre: String = "",
    val ownerId: String = "",
    val members: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now()
)
