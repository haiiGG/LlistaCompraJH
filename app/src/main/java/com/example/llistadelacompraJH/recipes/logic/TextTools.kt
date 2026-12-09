package com.example.llistadelacompraJH.recipes.logic

import java.text.Normalizer

/**
 * Eines per comparar textos.
 *
 * TheMealDB retorna noms com "Parmigiano-Reggiano" o "Chopped Tomatoes".
 * Per poder-los comparar amb el nostre catàleg i amb les al·lèrgies, passem
 * tot el text a minúscules, traiem els accents i el separem en paraules.
 */
object TextTools {

    // Les expressions regulars es compilem una sola vegada: si es creen a
    // cada crida, el menú setmanal es torna molt lent.
    private val ACCENT_MARKS = "\\p{M}+".toRegex()
    private val NON_ALPHANUMERIC = "[^a-z0-9]+".toRegex()

    /**
     * "Parmigiano-Reggiano" -> "parmigiano reggiano"
     * "Plátano" -> "platano"
     */
    fun normalize(text: String): String {
        val senseAccents = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(ACCENT_MARKS, "")

        return senseAccents
            .replace(NON_ALPHANUMERIC, " ")
            .trim()
    }

    fun tokens(text: String): List<String> {
        val normalized = normalize(text)
        if (normalized.isEmpty()) return emptyList()
        return normalized.split(" ").filter { it.isNotEmpty() }
    }

    /**
     * Comprova si una frase apareix dins d'un text.
     *
     * Ho fem amb paraules senceres per evitar falsos positius com ara
     * "egg" (ou) dins de "eggplant" (albergínia).
     */
    fun containsPhrase(text: String, phrase: String): Boolean {
        return containsNormalizedPhrase(normalize(text), normalize(phrase))
    }

    /**
     * Igual que containsPhrase, però els dos textos ja han d'estar normalitzats.
     * És la versió que fem servir dins dels bucles de filtratge.
     */
    fun containsNormalizedPhrase(normalizedText: String, normalizedPhrase: String): Boolean {
        if (normalizedText.isEmpty() || normalizedPhrase.isEmpty()) return false

        val textTokens = normalizedText.split(" ").filter { it.isNotEmpty() }
        val phraseTokens = normalizedPhrase.split(" ").filter { it.isNotEmpty() }

        if (phraseTokens.isEmpty() || phraseTokens.size > textTokens.size) return false

        for (start in 0..(textTokens.size - phraseTokens.size)) {
            val window = textTokens.subList(start, start + phraseTokens.size)
            if (window == phraseTokens) return true
        }
        return false
    }

    /**
     * Retorna true si alguna de les frases (ja normalitzades) apareix al text.
     */
    fun containsAnyNormalized(normalizedText: String, phrases: List<String>): Boolean {
        return phrases.any { containsNormalizedPhrase(normalizedText, it) }
    }

    /**
     * Retorna true si alguna de les frases apareix al text.
     */
    fun containsAny(text: String, phrases: List<String>): Boolean {
        val normalized = normalize(text)
        return phrases.any { containsNormalizedPhrase(normalized, normalize(it)) }
    }
}
