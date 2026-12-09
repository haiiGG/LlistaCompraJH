package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.model.MeasureUnit

/**
 * Una entrada del catàleg de preus.
 *
 * [aliases] són els noms que poden aparèixer a les receptes de TheMealDB.
 * [price] és el preu orientatiu per 100 g, per 100 ml o per unitat.
 *
 * IMPORTANT: són preus inventats/orientatius per fer una estimació. No són
 * preus reals de cap supermercat i no s'han de mostrar com una garantia.
 */
data class PriceEntry(
    val aliases: List<String>,
    val price: Double,
    val unit: MeasureUnit
)

/**
 * Catàleg petit d'ingredients habituals.
 *
 * Si un ingredient no és aquí, NO li inventarem un preu: el cost quedarà
 * marcat com a incomplet.
 *
 * Els noms estan en minúscules i sense accents per poder-los comparar
 * fàcilment amb els ingredients de l'API.
 */
object PriceCatalog {

    val entries: List<PriceEntry> = listOf(
        PriceEntry(listOf("arroz", "rice", "basmati"), 0.13, MeasureUnit.GRAMS),
        PriceEntry(listOf("pasta", "penne", "spaghetti", "macaroni", "noodles", "fideos"), 0.12, MeasureUnit.GRAMS),
        PriceEntry(listOf("patata", "patatas", "potato", "potatoes"), 0.15, MeasureUnit.GRAMS),
        PriceEntry(listOf("huevo", "huevos", "egg", "eggs"), 0.20, MeasureUnit.UNITS),
        PriceEntry(listOf("pollo", "chicken"), 0.70, MeasureUnit.GRAMS),
        PriceEntry(listOf("pavo", "turkey"), 0.75, MeasureUnit.GRAMS),
        PriceEntry(listOf("cordero", "lamb"), 1.10, MeasureUnit.GRAMS),
        PriceEntry(listOf("ternera", "beef", "vaca"), 1.20, MeasureUnit.GRAMS),
        PriceEntry(listOf("cerdo", "pork"), 0.60, MeasureUnit.GRAMS),
        PriceEntry(listOf("jamon", "ham"), 0.80, MeasureUnit.GRAMS),
        PriceEntry(listOf("bacon", "panceta"), 0.70, MeasureUnit.GRAMS),
        PriceEntry(listOf("salchicha", "salchichas", "sausage", "sausages"), 0.60, MeasureUnit.GRAMS),
        PriceEntry(listOf("salmon", "salmonete"), 1.10, MeasureUnit.GRAMS),
        PriceEntry(listOf("atun", "tuna"), 0.90, MeasureUnit.GRAMS),
        PriceEntry(listOf("pescado", "fish", "cod", "bacalao"), 0.95, MeasureUnit.GRAMS),
        PriceEntry(listOf("gamba", "gambas", "prawn", "prawns", "shrimp"), 1.20, MeasureUnit.GRAMS),
        PriceEntry(listOf("tomate", "tomates", "tomato", "tomatoes"), 0.25, MeasureUnit.GRAMS),
        PriceEntry(listOf("cebolla", "cebollas", "onion", "onions"), 0.15, MeasureUnit.GRAMS),
        PriceEntry(listOf("ajo", "garlic"), 0.10, MeasureUnit.UNITS),
        PriceEntry(listOf("leche", "milk"), 0.10, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("queso", "cheese", "parmesano", "parmesan", "mozzarella"), 1.00, MeasureUnit.GRAMS),
        PriceEntry(listOf("mantequilla", "butter"), 0.80, MeasureUnit.GRAMS),
        PriceEntry(listOf("nata", "cream"), 0.35, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("yogur", "yoghurt", "yogurt"), 0.24, MeasureUnit.GRAMS),
        PriceEntry(listOf("aceite de oliva", "olive oil"), 1.00, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("aceite", "oil"), 0.60, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("harina", "flour"), 0.08, MeasureUnit.GRAMS),
        PriceEntry(listOf("pan", "bread", "baguette"), 0.25, MeasureUnit.GRAMS),
        PriceEntry(listOf("azucar", "sugar"), 0.10, MeasureUnit.GRAMS),
        PriceEntry(listOf("sal", "salt"), 0.05, MeasureUnit.GRAMS),
        PriceEntry(listOf("limon", "limones", "lemon", "lemons"), 0.40, MeasureUnit.UNITS),
        PriceEntry(listOf("zanahoria", "zanahorias", "carrot", "carrots"), 0.12, MeasureUnit.GRAMS),
        PriceEntry(listOf("calabacin", "calabacines", "courgette", "zucchini"), 0.20, MeasureUnit.GRAMS),
        PriceEntry(listOf("berenjena", "berenjenas", "aubergine", "eggplant"), 0.25, MeasureUnit.GRAMS),
        PriceEntry(listOf("pimiento", "pimientos", "bell pepper", "red pepper", "green pepper", "pepper"), 0.30, MeasureUnit.GRAMS),
        PriceEntry(listOf("pimienta negra", "black pepper", "peppercorn", "pimienta"), 0.80, MeasureUnit.GRAMS),
        PriceEntry(listOf("lenteja", "lentejas", "lentil", "lentils"), 0.20, MeasureUnit.GRAMS),
        PriceEntry(listOf("garbanzo", "garbanzos", "chickpea", "chickpeas"), 0.18, MeasureUnit.GRAMS),
        PriceEntry(listOf("judia", "judias", "bean", "beans"), 0.18, MeasureUnit.GRAMS),
        PriceEntry(listOf("tofu"), 0.80, MeasureUnit.GRAMS),
        PriceEntry(listOf("champinon", "champinones", "mushroom", "mushrooms"), 0.60, MeasureUnit.GRAMS),
        PriceEntry(listOf("espinaca", "espinacas", "spinach"), 0.30, MeasureUnit.GRAMS),
        PriceEntry(listOf("brocoli", "broccoli"), 0.25, MeasureUnit.GRAMS),
        PriceEntry(listOf("manzana", "manzanas", "apple", "apples"), 0.20, MeasureUnit.GRAMS),
        PriceEntry(listOf("platano", "platanos", "banana", "bananas"), 0.15, MeasureUnit.GRAMS),
        PriceEntry(listOf("naranja", "naranjas", "orange", "oranges"), 0.25, MeasureUnit.GRAMS),
        PriceEntry(listOf("miel", "honey"), 0.80, MeasureUnit.GRAMS),
        PriceEntry(listOf("chocolate"), 0.90, MeasureUnit.GRAMS),
        PriceEntry(listOf("nuez", "nueces", "walnut", "walnuts", "almond", "almonds", "peanut", "peanuts"), 1.50, MeasureUnit.GRAMS),
        PriceEntry(listOf("vinagre", "vinegar"), 0.30, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("salsa de soja", "soy sauce"), 0.50, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("caldo", "stock", "broth", "chicken stock", "beef stock", "vegetable stock"), 0.30, MeasureUnit.MILLILITRES),
        PriceEntry(listOf("leche de coco", "coconut milk"), 0.40, MeasureUnit.MILLILITRES),
        // L'aigua de l'aixeta té un cost pràcticament zero. Ho posem explícitament
        // perquè moltes receptes la inclouen i no volem que el cost surti incomplet.
        PriceEntry(listOf("agua", "water"), 0.0, MeasureUnit.MILLILITRES)
    )
}
