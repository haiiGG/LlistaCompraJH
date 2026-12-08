package com.example.llistadelacompraJH.recipes.model

/**
 * Les tres modalitats que pot triar l'usuari al formulari.
 */
enum class MenuMode {
    INDIVIDUAL,
    DAILY,
    WEEKLY
}

/**
 * Preferències alimentàries.
 *
 * Atenció: TheMealDB no té dades nutricionals. Les preferències HEALTHY i
 * HIGH_PROTEIN només es podran aplicar de manera orientativa a partir dels
 * ingredients, i sempre ho haurem d'indicar a la interfície.
 */
enum class DietPreference {
    NONE,
    MEDITERRANEAN,
    VEGETARIAN,
    VEGAN,
    HEALTHY,
    HIGH_PROTEIN
}

/**
 * Al·lèrgens que pot seleccionar l'usuari.
 * El text visible està en castellà perquè tota la interfície de l'app ho està.
 */
enum class Allergen(val label: String) {
    GLUTEN("Gluten"),
    LACTOSE("Lactosa"),
    NUTS("Frutos secos"),
    EGG("Huevo"),
    FISH("Pescado"),
    SEAFOOD("Marisco"),
    SOY("Soja"),
    MUSTARD("Mostaza"),
    SESAME("Sésamo"),
    OTHER("Otros")
}

/**
 * Temps de preparació triat per l'usuari.
 *
 * TheMealDB no proporciona el temps de preparació, així que aquest filtre
 * es guarda i es mostra, però no es pot aplicar realment.
 */
enum class MaxTime {
    UNDER_15,
    UNDER_30,
    UNDER_45,
    NO_LIMIT
}

/**
 * Totes les respostes del formulari juntes.
 * Així el ViewModel només ha de passar un objecte al generador de menús.
 */
data class RecipeFilters(
    val mode: MenuMode,
    val budget: Double,
    val persons: Int,
    val allergies: Set<Allergen> = emptySet(),
    val otherAllergies: List<String> = emptyList(),
    val dislikes: List<String> = emptyList(),
    val preference: DietPreference = DietPreference.NONE,
    val maxTime: MaxTime = MaxTime.NO_LIMIT
)
