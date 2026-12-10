package br.com.juniorleme.evolutionx.domain.exercise

import java.text.Normalizer

/** Normaliza texto para busca sem distinção de acentos e de caixa. */
object TextNormalizer {
    private val diacritics = Regex("\\p{Mn}+")

    fun normalize(text: String): String =
        Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replace(diacritics, "")
            .lowercase()
}
