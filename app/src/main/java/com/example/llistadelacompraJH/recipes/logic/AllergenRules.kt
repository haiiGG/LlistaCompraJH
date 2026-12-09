package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.model.Allergen

/**
 * Regles per detectar al·lèrgens als ingredients.
 *
 * TheMealDB no porta cap etiqueta d'al·lèrgens: només tenim el nom dels
 * ingredients. Aquestes llistes són orientatives i poden deixar-se algun cas
 * o marcar algun fals positiu. Per això la interfície sempre recorda que
 * l'usuari ha de revisar els ingredients i les etiquetes.
 */
object AllergenRules {

    private val GLUTEN_RAW = listOf(
        "wheat", "flour", "bread", "breadcrumb", "breadcrumbs", "pasta",
        "spaghetti", "noodle", "noodles", "macaroni", "penne", "fusilli",
        "linguine", "tagliatelle", "couscous", "barley", "rye", "semolina",
        "cracker", "crackers", "biscuit", "biscuits", "pastry", "dough",
        "batter", "beer", "baguette", "pita", "wrap", "tortilla", "cake",
        "pancake", "waffle", "oats", "oat", "cereal", "croutons", "malt",
        "seitan"
    )

    private val LACTOSE_RAW = listOf(
        "milk", "buttermilk", "milkshake", "cheese", "butter", "cream",
        "yoghurt", "yogurt", "mozzarella", "parmesan", "cheddar", "feta",
        "mascarpone", "ricotta", "ghee", "creme fraiche", "sour cream",
        "double cream", "condensed milk", "evaporated milk", "ice cream",
        "milk powder", "whey", "casein", "custard", "halloumi", "brie",
        "camembert", "gouda", "blue cheese"
    )

    private val NUTS_RAW = listOf(
        "nut", "nuts", "almond", "almonds", "walnut", "walnuts", "cashew",
        "cashews", "pistachio", "pistachios", "hazelnut", "hazelnuts",
        "peanut", "peanuts", "pecan", "pecans", "macadamia", "pine nut",
        "pine nuts", "brazil nut", "brazil nuts", "praline", "marzipan",
        "nutella", "chestnut", "chestnuts"
    )

    private val EGG_RAW = listOf(
        "egg", "eggs", "egg yolk", "egg yolks", "egg white", "egg whites",
        "yolk", "yolks", "mayonnaise", "mayo", "omelette", "meringue",
        "albumen"
    )

    private val FISH_RAW = listOf(
        "fish", "fishes", "salmon", "tuna", "cod", "haddock", "anchovy",
        "anchovies", "sardine", "sardines", "mackerel", "trout", "sea bass",
        "bass", "hake", "tilapia", "fish sauce", "worcestershire sauce",
        "caviar", "pollock", "halibut", "herring", "swordfish"
    )

    private val SEAFOOD_RAW = listOf(
        "shrimp", "prawn", "prawns", "crab", "lobster", "mussel", "mussels",
        "clam", "clams", "oyster", "oysters", "squid", "octopus", "scallop",
        "scallops", "seafood", "crayfish", "langoustine", "calamari"
    )

    private val SOY_RAW = listOf(
        "soy", "soya", "tofu", "edamame", "tempeh", "miso", "soy sauce",
        "tamari", "soybean", "soybeans"
    )

    private val MUSTARD_RAW = listOf(
        "mustard", "dijon", "wholegrain mustard", "whole grain mustard",
        "mustard seed", "mustard seeds", "mustard powder"
    )

    private val SESAME_RAW = listOf(
        "sesame", "sesame seed", "sesame seeds", "sesame oil", "tahini",
        "benne"
    )

    // Normalitzem les llistes una sola vegada. Si ho féssim a cada ingredient,
    // un menú setmanal faria milers de conversions innecessàries.
    private val GLUTEN = GLUTEN_RAW.map { TextTools.normalize(it) }
    private val LACTOSE = LACTOSE_RAW.map { TextTools.normalize(it) }
    private val NUTS = NUTS_RAW.map { TextTools.normalize(it) }
    private val EGG = EGG_RAW.map { TextTools.normalize(it) }
    private val FISH = FISH_RAW.map { TextTools.normalize(it) }
    private val SEAFOOD = SEAFOOD_RAW.map { TextTools.normalize(it) }
    private val SOY = SOY_RAW.map { TextTools.normalize(it) }
    private val MUSTARD = MUSTARD_RAW.map { TextTools.normalize(it) }
    private val SESAME = SESAME_RAW.map { TextTools.normalize(it) }

    private val PLANT_MILKS = listOf(
        "coconut milk", "coconut cream", "almond milk", "soy milk", "oat milk",
        "rice milk", "cashew milk", "peanut butter", "almond butter",
        "cashew butter", "cocoa butter", "lactose free"
    ).map { TextTools.normalize(it) }

    private val GLUTEN_FREE = listOf(
        "gluten free", "rice noodle", "rice noodles", "rice flour",
        "corn flour", "cornflour", "chickpea flour"
    ).map { TextTools.normalize(it) }

    /**
     * Retorna les paraules que delaten un al·lèrgen.
     * "Otros" no té regles: l'usuari escriu el que vol evitar.
     */
    fun phrasesFor(allergen: Allergen): List<String> {
        return when (allergen) {
            Allergen.GLUTEN -> GLUTEN
            Allergen.LACTOSE -> LACTOSE
            Allergen.NUTS -> NUTS
            Allergen.EGG -> EGG
            Allergen.FISH -> FISH
            Allergen.SEAFOOD -> SEAFOOD
            Allergen.SOY -> SOY
            Allergen.MUSTARD -> MUSTARD
            Allergen.SESAME -> SESAME
            Allergen.OTHER -> emptyList()
        }
    }

    /**
     * Comprova si un ingredient ha de quedar exclòs per un al·lèrgen.
     */
    fun isExcluded(allergen: Allergen, ingredientName: String): Boolean {
        val normalized = TextTools.normalize(ingredientName)
        if (normalized.isEmpty()) return false

        // Alguns productes semblen làctics però no ho són.
        if (allergen == Allergen.LACTOSE && hasAny(normalized, PLANT_MILKS)) {
            return false
        }

        // Productes sense gluten que contenen paraules com "flour" o "noodle".
        if (allergen == Allergen.GLUTEN && hasAny(normalized, GLUTEN_FREE)) {
            return false
        }

        return TextTools.containsAnyNormalized(normalized, phrasesFor(allergen))
    }

    private fun hasAny(normalizedText: String, phrases: List<String>): Boolean {
        return TextTools.containsAnyNormalized(normalizedText, phrases)
    }
}
