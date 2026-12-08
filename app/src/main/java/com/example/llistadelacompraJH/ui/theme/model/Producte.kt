package com.example.llistadelacompraJH.ui.theme.model

data class Producte(
    val id: String = "",
    val nom: String = "",
    val quantitat: Int = 1,
    val categoryId: String = "",
    val comprat: Boolean = false,
    // Mesura de l'ingredient tal com arriba de la recepta ("200 g", "1/4 cup"...).
    // És opcional i té valor per defecte perquè les llistes antigues segueixin funcionant.
    val mesura: String = ""
)