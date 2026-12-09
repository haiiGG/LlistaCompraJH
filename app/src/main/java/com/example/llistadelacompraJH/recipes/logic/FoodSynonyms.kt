package com.example.llistadelacompraJH.recipes.logic

/**
 * Diccionari petit de sinònims per als aliments que escriu l'usuari.
 *
 * TheMealDB treballa en anglès i l'usuari escriu en castellà (o català).
 * Si algú posa "cebolla" com a aliment que no li agrada, l'hem de poder
 * comparar amb l'ingredient "onion". No és un traductor complet: només
 * cobreix els aliments més habituals.
 */
object FoodSynonyms {

    private val synonyms: Map<String, List<String>> = mapOf(
        "cebolla" to listOf("onion"),
        "ceba" to listOf("onion"),
        "cebollas" to listOf("onion", "onions"),
        "cebes" to listOf("onion", "onions"),
        "ajo" to listOf("garlic"),
        "all" to listOf("garlic"),
        "ajos" to listOf("garlic"),
        "alls" to listOf("garlic"),
        "tomate" to listOf("tomato"),
        "tomaquet" to listOf("tomato"),
        "tomates" to listOf("tomato", "tomatoes"),
        "tomaquets" to listOf("tomato", "tomatoes"),
        "patata" to listOf("potato"),
        "patatas" to listOf("potato", "potatoes"),
        "patates" to listOf("potato", "potatoes"),
        "zanahoria" to listOf("carrot"),
        "pastanaga" to listOf("carrot"),
        "zanahorias" to listOf("carrot", "carrots"),
        "pastanagues" to listOf("carrot", "carrots"),
        "pimiento" to listOf("pepper", "bell pepper"),
        "pebrot" to listOf("pepper", "bell pepper"),
        "pimientos" to listOf("pepper", "bell pepper"),
        "pebrots" to listOf("pepper", "bell pepper"),
        "queso" to listOf("cheese"),
        "formatge" to listOf("cheese"),
        "leche" to listOf("milk"),
        "llet" to listOf("milk"),
        "huevo" to listOf("egg"),
        "ou" to listOf("egg"),
        "huevos" to listOf("egg", "eggs"),
        "ous" to listOf("egg", "eggs"),
        "pollo" to listOf("chicken"),
        "pollastre" to listOf("chicken"),
        "ternera" to listOf("beef"),
        "vedella" to listOf("beef"),
        "cerdo" to listOf("pork"),
        "porc" to listOf("pork"),
        "pescado" to listOf("fish"),
        "peix" to listOf("fish"),
        "marisco" to listOf("seafood", "prawn", "shrimp"),
        "marisc" to listOf("seafood", "prawn", "shrimp"),
        "gamba" to listOf("prawn", "shrimp"),
        "gambas" to listOf("prawn", "shrimp"),
        "arroz" to listOf("rice"),
        "arros" to listOf("rice"),
        "pasta" to listOf("pasta"),
        "pan" to listOf("bread"),
        "pa" to listOf("bread"),
        "harina" to listOf("flour"),
        "farina" to listOf("flour"),
        "azucar" to listOf("sugar"),
        "sucre" to listOf("sugar"),
        "sal" to listOf("salt"),
        "limon" to listOf("lemon"),
        "llimona" to listOf("lemon"),
        "cilantro" to listOf("coriander", "cilantro"),
        "coriandre" to listOf("coriander", "cilantro"),
        "perejil" to listOf("parsley"),
        "julivert" to listOf("parsley"),
        "albahaca" to listOf("basil"),
        "alfabrega" to listOf("basil"),
        "comino" to listOf("cumin"),
        "pimienta" to listOf("pepper"),
        "pebre" to listOf("pepper"),
        "mantequilla" to listOf("butter"),
        "mantega" to listOf("butter"),
        "nata" to listOf("cream"),
        "yogur" to listOf("yoghurt", "yogurt"),
        "iogurt" to listOf("yoghurt", "yogurt"),
        "miel" to listOf("honey"),
        "mel" to listOf("honey"),
        "nueces" to listOf("walnuts"),
        "nous" to listOf("walnuts"),
        "almendras" to listOf("almonds"),
        "ametlles" to listOf("almonds"),
        "champinones" to listOf("mushrooms"),
        "xampinyons" to listOf("mushrooms"),
        "berenjena" to listOf("aubergine", "eggplant"),
        "alberginia" to listOf("aubergine", "eggplant"),
        "calabacin" to listOf("courgette", "zucchini"),
        "carbasso" to listOf("courgette", "zucchini"),
        "espinacas" to listOf("spinach"),
        "espinacs" to listOf("spinach"),
        "brocoli" to listOf("broccoli"),
        "broquil" to listOf("broccoli"),
        "lentejas" to listOf("lentils"),
        "llenties" to listOf("lentils"),
        "garbanzos" to listOf("chickpeas"),
        "cigrons" to listOf("chickpeas"),
        "judias" to listOf("beans"),
        "mongetes" to listOf("beans"),
        "atun" to listOf("tuna"),
        "tonyina" to listOf("tuna"),
        "salmon" to listOf("salmon"),
        "maiz" to listOf("corn", "sweetcorn"),
        "guisantes" to listOf("peas"),
        "pesols" to listOf("peas"),
        "puerro" to listOf("leek"),
        "porro" to listOf("leek"),
        "apio" to listOf("celery"),
        "api" to listOf("celery"),
        "lechuga" to listOf("lettuce"),
        "enciam" to listOf("lettuce"),
        "pepino" to listOf("cucumber"),
        "cogombre" to listOf("cucumber"),
        "calabaza" to listOf("pumpkin", "squash"),
        "carbassa" to listOf("pumpkin", "squash"),
        "jengibre" to listOf("ginger"),
        "gingebre" to listOf("ginger"),
        "mostaza" to listOf("mustard"),
        "mostassa" to listOf("mustard"),
        "sesamo" to listOf("sesame"),
        "sesam" to listOf("sesame"),
        "frutos secos" to listOf(
            "nuts", "almond", "almonds", "walnut", "walnuts", "peanut",
            "peanuts", "cashew", "cashews", "pistachio", "hazelnut"
        )
    )

    /**
     * Retorna el terme original i els seus equivalents en anglès, ja
     * normalitzats. Així "cebolla" també pot coincidir amb "onion".
     */
    fun expand(term: String): List<String> {
        val normalized = TextTools.normalize(term)
        if (normalized.isEmpty()) return emptyList()

        return (listOf(normalized) + normalizedSynonyms[normalized].orEmpty()).distinct()
    }

    // Normalitzem el diccionari una sola vegada.
    private val normalizedSynonyms: Map<String, List<String>> =
        synonyms
            .mapKeys { (key, _) -> TextTools.normalize(key) }
            .mapValues { (_, values) -> values.map { TextTools.normalize(it) } }
}

/**
 * Comprova si un ingredient conté algun dels termes que ha escrit l'usuari.
 */
object IngredientMatcher {

    fun matchesAny(ingredientName: String, terms: List<String>): Boolean {
        val normalized = TextTools.normalize(ingredientName)
        if (normalized.isEmpty()) return false

        return terms.any { term ->
            FoodSynonyms.expand(term).any { candidate ->
                candidate.isNotEmpty() && TextTools.containsNormalizedPhrase(normalized, candidate)
            }
        }
    }
}
