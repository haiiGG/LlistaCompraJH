// Punto de acceso compartido a Firebase (Firestore) para todo el proyecto.
package com.example.llistadelacompraJH.ui.theme.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

// Objeto singleton que expone la instancia de la base de datos.
object FirebaseManager {
    // Conectamos con la base de datos Firestore.
    val db = Firebase.firestore
}
