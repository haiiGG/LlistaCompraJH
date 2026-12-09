package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.model.CostEstimate
import com.example.llistadelacompraJH.recipes.model.MeasureUnit
import com.example.llistadelacompraJH.recipes.model.Recipe

/**
 * Calcula el cost aproximat d'una recepta.
 *
 * Important:
 * - Els preus són orientatius i surten del PriceCatalog.
 * - TheMealDB no diu per a quantes persones és la recepta. Suposem que les
 *   quantitats que retorna són per a 4 persones i escalem segons les persones
 *   que hagi triat l'usuari.
 * - Si un ingredient no té preu o la mesura no es pot entendre, marquem el
 *   cost com a incomplet. En aquest cas NO podem afirmar que es compleixi el
 *   pressupost.
 */
object CostCalculator {

    // Suposició de l'enunciat: les mesures de TheMealDB són per a 4 persones.
    private const val BASE_SERVINGS = 4

    private data class AliasMatch(val phrase: String, val entry: PriceEntry)

    // Tots els àlies del catàleg ordenats per llargada: així "olive oil"
    // guanya a "oil" i "coconut milk" guanya a "milk".
    private val aliasIndex: List<AliasMatch> by lazy {
        PriceCatalog.entries
            .flatMap { entry -> entry.aliases.map { alias -> AliasMatch(TextTools.normalize(alias), entry) } }
            .filter { it.phrase.isNotEmpty() }
            .sortedWith(
                compareByDescending<AliasMatch> { it.phrase.split(" ").size }
                    .thenByDescending { it.phrase.length }
            )
    }

    /**
     * Cost d'una recepta per al nombre de persones indicat.
     */
    fun estimate(recipe: Recipe, persons: Int): CostEstimate {
        var total = 0.0
        var complete = true
        var usedEstimates = false
        val unknown = mutableListOf<String>()

        recipe.ingredients.forEach { ingredient ->
            val entry = findEntry(ingredient.name)
            if (entry == null) {
                complete = false
                unknown += ingredient.name
                return@forEach
            }

            val measure = MeasureParser.parse(ingredient.measure)
            if (measure == null) {
                complete = false
                unknown += ingredient.name
                return@forEach
            }

            // "Al gusto" el comptem com a cost zero (no és un ingredient principal).
            if (measure.quantity == 0.0) {
                usedEstimates = true
                return@forEach
            }

            val converted = convert(ingredient.name, measure, entry.unit)
            if (converted == null) {
                complete = false
                unknown += ingredient.name
                return@forEach
            }
            val (quantity, approximate) = converted
            if (approximate) usedEstimates = true

            val price = if (entry.unit == MeasureUnit.UNITS) {
                quantity * entry.price
            } else {
                // Els preus de grams i mil·lilitres són per cada 100.
                quantity / 100.0 * entry.price
            }
            total += price
        }

        val scaled = total * persons / BASE_SERVINGS

        return CostEstimate(
            total = round(scaled),
            isComplete = complete,
            unknownIngredients = unknown.distinct(),
            persons = persons,
            usedEstimates = usedEstimates
        )
    }

    /**
     * Suma els costs de diverses receptes (per exemple, un menú diari).
     */
    fun combine(parts: List<CostEstimate>, persons: Int): CostEstimate {
        return CostEstimate(
            total = round(parts.sumOf { it.total }),
            isComplete = parts.all { it.isComplete },
            unknownIngredients = parts.flatMap { it.unknownIngredients }.distinct(),
            persons = persons,
            usedEstimates = parts.any { it.usedEstimates }
        )
    }

    private fun findEntry(name: String): PriceEntry? {
        val normalized = TextTools.normalize(name)
        return aliasIndex.firstOrNull { (phrase, _) ->
            TextTools.containsNormalizedPhrase(normalized, phrase)
        }?.entry
    }

    /**
     * Converteix la mesura a la unitat que fa servir el catàleg per a aquell
     * ingredient (grams, mil·lilitres o unitats).
     */
    private fun convert(
        name: String,
        measure: ParsedMeasure,
        target: MeasureUnit
    ): Pair<Double, Boolean>? {
        if (measure.unit == target) {
            return measure.quantity to measure.approximate
        }

        // 1 ml ≈ 1 g per a líquids semblants a l'aigua. És una aproximació.
        if (target == MeasureUnit.GRAMS && measure.unit == MeasureUnit.MILLILITRES) {
            return measure.quantity to true
        }
        if (target == MeasureUnit.MILLILITRES && measure.unit == MeasureUnit.GRAMS) {
            return measure.quantity to true
        }

        val gramsPerUnit = AveragePortions.gramsFor(name)
        val millilitresPerUnit = AveragePortions.millilitresFor(name)

        return when {
            target == MeasureUnit.GRAMS && measure.unit == MeasureUnit.UNITS -> {
                // Si no sabem el pes de l'ingredient, provem el de la paraula
                // de la mesura ("2 strips" -> 25 g cada strip).
                val grams = gramsPerUnit
                    ?: AveragePortions.gramsForUnit(measure.unitWord)
                    ?: return null
                measure.quantity * grams to true
            }

            target == MeasureUnit.MILLILITRES && measure.unit == MeasureUnit.UNITS -> {
                val millilitres = millilitresPerUnit
                    ?: AveragePortions.millilitresForUnit(measure.unitWord)
                    ?: return null
                measure.quantity * millilitres to true
            }

            target == MeasureUnit.UNITS &&
                (measure.unit == MeasureUnit.GRAMS || measure.unit == MeasureUnit.MILLILITRES) -> {
                val perUnit = if (measure.unit == MeasureUnit.GRAMS) {
                    gramsPerUnit ?: AveragePortions.gramsForUnit(measure.unitWord)
                } else {
                    millilitresPerUnit
                        ?: gramsPerUnit
                        ?: AveragePortions.millilitresForUnit(measure.unitWord)
                        ?: AveragePortions.gramsForUnit(measure.unitWord)
                } ?: return null
                if (perUnit <= 0.0) return null
                measure.quantity / perUnit to true
            }

            else -> null
        }
    }

    private fun round(value: Double): Double {
        return kotlin.math.round(value * 100.0) / 100.0
    }
}

/**
 * Pes i volum mitjans d'alguns ingredients que sovint es compten per unitats.
 *
 * Són valors orientatius (una ceba no pesa sempre el mateix). Si un ingredient
 * no és aquí, no ens l'inventem: el cost quedarà incomplet.
 */
private object AveragePortions {

    private data class Portion(val phrase: String, val grams: Double, val millilitres: Double = 0.0)

    private val portions = listOf(
        Portion("spring onion", 15.0),
        Portion("chicken breast", 170.0),
        Portion("chicken thigh", 100.0),
        Portion("salmon fillet", 150.0),
        Portion("fish fillet", 150.0),
        Portion("bell pepper", 120.0),
        Portion("red pepper", 120.0),
        Portion("green pepper", 120.0),
        Portion("bread slice", 30.0),
        Portion("cheese slice", 20.0),
        Portion("bacon rasher", 25.0),
        Portion("ham slice", 20.0),
        Portion("garlic clove", 5.0),
        Portion("garlic cloves", 5.0),
        Portion("onion", 110.0),
        Portion("onions", 110.0),
        Portion("tomato", 120.0),
        Portion("tomatoes", 120.0),
        Portion("potato", 170.0),
        Portion("potatoes", 170.0),
        Portion("carrot", 70.0),
        Portion("carrots", 70.0),
        Portion("garlic", 5.0),
        Portion("lemon", 100.0),
        Portion("lemons", 100.0),
        Portion("lime", 80.0),
        Portion("limes", 80.0),
        Portion("apple", 150.0),
        Portion("apples", 150.0),
        Portion("banana", 120.0),
        Portion("bananas", 120.0),
        Portion("orange", 150.0),
        Portion("oranges", 150.0),
        Portion("courgette", 200.0),
        Portion("courgettes", 200.0),
        Portion("aubergine", 250.0),
        Portion("aubergines", 250.0),
        Portion("mushroom", 15.0),
        Portion("mushrooms", 15.0),
        Portion("chilli", 10.0),
        Portion("chillies", 10.0),
        Portion("chilis", 10.0),
        Portion("avocado", 150.0),
        Portion("avocados", 150.0),
        Portion("can", 0.0, 400.0),
        Portion("cans", 0.0, 400.0),
        Portion("tin", 0.0, 400.0),
        Portion("tins", 0.0, 400.0),
        Portion("jar", 0.0, 300.0),
        Portion("jars", 0.0, 300.0),
        Portion("bottle", 0.0, 750.0),
        Portion("bottles", 0.0, 750.0),
        Portion("carton", 0.0, 1000.0),
        Portion("cartons", 0.0, 1000.0),
        Portion("tub", 0.0, 250.0),
        Portion("tubs", 0.0, 250.0),
        Portion("sachet", 0.0, 20.0),
        Portion("sachets", 0.0, 20.0),
        Portion("packet", 0.0, 250.0),
        Portion("packets", 0.0, 250.0),
        Portion("pack", 0.0, 250.0),
        Portion("packs", 0.0, 250.0)
    ).map { Portion(TextTools.normalize(it.phrase), it.grams, it.millilitres) }
        .sortedByDescending { it.phrase.split(" ").size }

    // Pes orientatiu quan la mesura només diu el tipus de peça ("2 strips").
    private val unitGrams = mapOf(
        "strip" to 25.0, "strips" to 25.0,
        "rasher" to 25.0, "rashers" to 25.0,
        "slice" to 25.0, "slices" to 25.0,
        "clove" to 5.0, "cloves" to 5.0,
        "sprig" to 2.0, "sprigs" to 2.0,
        "leaf" to 0.5, "leaves" to 0.5,
        "stalk" to 15.0, "stalks" to 15.0,
        "fillet" to 150.0, "fillets" to 150.0,
        "breast" to 170.0, "breasts" to 170.0,
        "thigh" to 100.0, "thighs" to 100.0
    )

    private val unitMillilitres = mapOf(
        "can" to 400.0, "cans" to 400.0,
        "tin" to 400.0, "tins" to 400.0,
        "jar" to 300.0, "jars" to 300.0,
        "bottle" to 750.0, "bottles" to 750.0,
        "carton" to 1000.0, "cartons" to 1000.0,
        "tub" to 250.0, "tubs" to 250.0,
        "sachet" to 20.0, "sachets" to 20.0,
        "packet" to 250.0, "packets" to 250.0,
        "pack" to 250.0, "packs" to 250.0
    )

    fun gramsFor(name: String): Double? {
        val normalized = TextTools.normalize(name)
        return portions
            .firstOrNull { it.grams > 0.0 && TextTools.containsNormalizedPhrase(normalized, it.phrase) }
            ?.grams
    }

    fun millilitresFor(name: String): Double? {
        val normalized = TextTools.normalize(name)
        return portions
            .firstOrNull { it.millilitres > 0.0 && TextTools.containsNormalizedPhrase(normalized, it.phrase) }
            ?.millilitres
    }

    fun gramsForUnit(unitWord: String): Double? {
        return unitGrams[TextTools.normalize(unitWord)]
    }

    fun millilitresForUnit(unitWord: String): Double? {
        return unitMillilitres[TextTools.normalize(unitWord)]
    }
}
