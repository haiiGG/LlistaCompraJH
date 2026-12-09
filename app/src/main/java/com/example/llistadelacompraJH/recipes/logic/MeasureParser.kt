package com.example.llistadelacompraJH.recipes.logic

import com.example.llistadelacompraJH.recipes.model.MeasureUnit

/**
 * Resultat d'intentar entendre una mesura de TheMealDB.
 *
 * [approximate] serà true quan haguem hagut de convertir una unitat
 * (cullerades, tasses, unces...) i per tant el resultat no és exacte.
 */
data class ParsedMeasure(
    val quantity: Double,
    val unit: MeasureUnit,
    val approximate: Boolean = false,
    val unitWord: String = ""
)

/**
 * Tradueix les mesures de text lliure de TheMealDB a números i unitats.
 *
 * L'API no és gens estricta: podem rebre "200g", "1/4 cup", "3 cloves",
 * "2 tbsp", "a pinch", "to taste"... Aquesta classe intenta entendre els
 * casos habituals. Si no entén una mesura, retorna null i el cost quedarà
 * marcat com a incomplet (no ens inventem quantitats).
 */
object MeasureParser {

    // Claus de mesures que considerem "al gust" i per tant cost zero.
    private val ZERO_MEASURES = listOf(
        "to taste", "as needed", "for garnish", "to garnish", "as garnish",
        "garnish", "for serving", "to serve", "optional", "for frying",
        "for greasing", "to decorate", "for decoration"
    )

    private val NUMBER_PATTERN =
        Regex("""^(\d+\s+\d+/\d+|\d+/\d+|\d+(?:[.,]\d+)?)\s*(.*)$""")

    private val FRACTIONS = mapOf(
        '½' to 0.5,
        '¼' to 0.25,
        '¾' to 0.75,
        '⅓' to 1.0 / 3.0,
        '⅔' to 2.0 / 3.0,
        '⅛' to 0.125
    )

    private val UNIT_WORDS = setOf(
        "clove", "cloves", "slice", "slices", "piece", "pieces",
        "can", "cans", "tin", "tins", "jar", "jars", "bottle", "bottles",
        "pack", "packs", "packet", "packets", "bunch", "bunches",
        "head", "heads", "sprig", "sprigs", "fillet", "fillets",
        "strip", "strips", "rasher", "rashers", "stalk", "stalks",
        "leaf", "leaves", "sheet", "sheets", "knob", "knobs",
        "punnet", "punnets", "carton", "cartons", "tub", "tubs",
        "sachet", "sachets"
    )

    private val BARE_UNIT_MEASURES = setOf("pinch", "pinches", "handful", "handfuls", "knob", "knobs")

    /**
     * Retorna null si la mesura és buida o no la sabem interpretar.
     */
    fun parse(raw: String): ParsedMeasure? {
        var text = raw.lowercase().trim()
        if (text.isEmpty()) return null

        // Canviem les fraccions unicode (½) per decimals (0.5).
        FRACTIONS.forEach { (symbol, value) ->
            text = text.replace(symbol.toString(), " $value ")
        }
        text = text.replace(Regex("""\s+"""), " ").trim()

        // "1-2 cebollas" -> ens quedem amb el primer número.
        text = text.replace(Regex("""^(\d+(?:[.,]\d+)?)\s*-\s*\d+(?:[.,]\d+)?"""), "$1")

        // Traiem paraules que no aporten res al número.
        for (prefix in listOf("about ", "approx ", "approximately ", "roughly ")) {
            if (text.startsWith(prefix)) text = text.removePrefix(prefix).trim()
        }

        // Mesures com "to taste" no tenen quantitat: cost zero.
        if (ZERO_MEASURES.any { text.contains(it) }) {
            return ParsedMeasure(0.0, MeasureUnit.UNKNOWN, approximate = true)
        }

        // "a pinch" / "an onion" es poden entendre com 1 unitat.
        if (text.startsWith("a ") || text.startsWith("an ")) {
            val rest = text.substringAfter(' ').trim()
            return buildMeasure(1.0, rest)
        }

        // "Pinch" o "Handful" sense número també volen dir 1 unitat.
        if (text in BARE_UNIT_MEASURES) {
            return buildMeasure(1.0, text)
        }

        val match = NUMBER_PATTERN.matchEntire(text) ?: return null
        val quantity = parseNumber(match.groupValues[1]) ?: return null
        val unitText = match.groupValues[2].trim()

        return buildMeasure(quantity, unitText)
    }

    /**
     * Passa la quantitat a la unitat base (grams, mil·lilitres o unitats)
     * i marca si la conversió és aproximada.
     */
    private fun buildMeasure(quantity: Double, unitText: String): ParsedMeasure {
        val unit = unitFor(unitText)
        val (baseQuantity, converted) = toBase(quantity, unitText)
        return ParsedMeasure(
            quantity = baseQuantity,
            unit = unit,
            approximate = converted || unitUsesEstimate(unitText),
            unitWord = unitText.lowercase().split(" ").firstOrNull().orEmpty()
        )
    }

    private fun parseNumber(raw: String): Double? {
        val clean = raw.replace(',', '.').trim()

        // "1 1/2" (un i mig)
        if (' ' in clean) {
            val parts = clean.split(" ")
            val whole = parts[0].toDoubleOrNull() ?: return null
            val fraction = parseFraction(parts[1]) ?: return null
            return whole + fraction
        }

        // "1/4"
        if ('/' in clean) return parseFraction(clean)

        return clean.toDoubleOrNull()
    }

    private fun parseFraction(raw: String): Double? {
        val parts = raw.split("/")
        if (parts.size != 2) return null
        val numerator = parts[0].toDoubleOrNull() ?: return null
        val denominator = parts[1].toDoubleOrNull() ?: return null
        if (denominator == 0.0) return null
        return numerator / denominator
    }

    /**
     * Decideix la unitat a partir del text que hi ha després del número.
     */
    private fun unitFor(unitText: String): MeasureUnit {
        val first = unitText.split(" ").firstOrNull().orEmpty()

        return when {
            first.startsWith("kg") || first.startsWith("kilo") -> MeasureUnit.GRAMS
            first in setOf("g", "gr", "grs", "gram", "grams", "gramo", "gramos") -> MeasureUnit.GRAMS
            first in setOf("oz", "ounce", "ounces") -> MeasureUnit.GRAMS
            first in setOf("lb", "lbs", "pound", "pounds") -> MeasureUnit.GRAMS
            first in setOf("ml", "mls", "cc", "milliliter", "milliliters", "millilitre", "millilitres") -> MeasureUnit.MILLILITRES
            first in setOf("cl", "cls", "centiliter", "centilitre") -> MeasureUnit.MILLILITRES
            first in setOf("l", "liter", "liters", "litre", "litres", "litro", "litros") -> MeasureUnit.MILLILITRES
            first in setOf("cup", "cups", "taza", "tazas") -> MeasureUnit.MILLILITRES
            first in setOf("tbsp", "tbs", "tbl", "tblsp", "tablespoon", "tablespoons") -> MeasureUnit.MILLILITRES
            first in setOf("tsp", "tsps", "teaspoon", "teaspoons") -> MeasureUnit.MILLILITRES
            first in setOf("pint", "pints") -> MeasureUnit.MILLILITRES
            first in setOf("quart", "quarts") -> MeasureUnit.MILLILITRES
            first in setOf("pinch", "pinches") -> MeasureUnit.GRAMS
            first in setOf("handful", "handfuls") -> MeasureUnit.GRAMS
            first in setOf("knob", "knobs") -> MeasureUnit.GRAMS
            first in UNIT_WORDS -> MeasureUnit.UNITS
            // Si no entenem la paraula, suposem que es compta l'ingredient sencer
            // ("1 onion"). Si és una mesura estranya, el cost quedarà incomplet
            // perquè no trobarem el pes d'una unitat.
            else -> MeasureUnit.UNITS
        }
    }

    /**
     * Converteix les unitats "de casa" a la unitat base.
     * Retorna a més si la conversió és aproximada.
     */
    fun toBase(quantity: Double, unitText: String): Pair<Double, Boolean> {
        val first = unitText.lowercase().split(" ").firstOrNull().orEmpty()

        return when {
            first.startsWith("kg") || first.startsWith("kilo") -> quantity * 1000.0 to false
            first in setOf("oz", "ounce", "ounces") -> quantity * 28.35 to true
            first in setOf("lb", "lbs", "pound", "pounds") -> quantity * 453.6 to true
            first in setOf("cl", "cls", "centiliter", "centilitre") -> quantity * 10.0 to false
            first in setOf("l", "liter", "liters", "litre", "litres", "litro", "litros") -> quantity * 1000.0 to false
            first in setOf("cup", "cups", "taza", "tazas") -> quantity * 240.0 to true
            first in setOf("tbsp", "tbs", "tbl", "tblsp", "tablespoon", "tablespoons") -> quantity * 15.0 to true
            first in setOf("tsp", "tsps", "teaspoon", "teaspoons") -> quantity * 5.0 to true
            first in setOf("pint", "pints") -> quantity * 473.0 to true
            first in setOf("quart", "quarts") -> quantity * 946.0 to true
            first in setOf("pinch", "pinches") -> quantity * 0.5 to true
            first in setOf("handful", "handfuls") -> quantity * 30.0 to true
            first in setOf("knob", "knobs") -> quantity * 15.0 to true
            else -> quantity to false
        }
    }

    private fun unitUsesEstimate(unitText: String): Boolean {
        val first = unitText.lowercase().split(" ").firstOrNull().orEmpty()
        return first in setOf(
            "cup", "cups", "taza", "tazas", "tbsp", "tbs", "tbl", "tblsp",
            "tablespoon", "tablespoons", "tsp", "tsps", "teaspoon", "teaspoons",
            "pint", "pints", "quart", "quarts", "pinch", "pinches",
            "handful", "handfuls", "knob", "knobs", "oz", "ounce", "ounces",
            "lb", "lbs", "pound", "pounds"
        )
    }
}
