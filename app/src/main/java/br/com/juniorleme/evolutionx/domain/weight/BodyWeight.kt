package br.com.juniorleme.evolutionx.domain.weight

import java.time.LocalDate

data class WeightEntry(val id: Long, val date: LocalDate, val weightKg: Double)

data class WeightPoint(val date: LocalDate, val weightKg: Double, val averageKg: Double)

object BodyWeight {
    const val MIN_KG = 20.0
    const val MAX_KG = 400.0
    const val WINDOW_DAYS = 7L

    /** Número decimal pt-BR sem faixa de peso: aceita vírgula ou ponto. */
    fun parseDecimal(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    /** Aceita vírgula ou ponto como separador decimal; devolve null se vazio, inválido ou fora da faixa plausível. */
    fun parse(text: String): Double? {
        val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return value.takeIf { it in MIN_KG..MAX_KG }
    }

    /** Média dos registros disponíveis nos 7 dias que terminam em [asOf] (inclusive). Null se não há nenhum. */
    fun movingAverage(entries: List<WeightEntry>, asOf: LocalDate): Double? {
        val from = asOf.minusDays(WINDOW_DAYS - 1)
        val window = entries.filter { !it.date.isBefore(from) && !it.date.isAfter(asOf) }
        return if (window.isEmpty()) null else window.sumOf { it.weightKg } / window.size
    }

    /** Peso atual: o registro mais recente (em empate de data, o último criado). */
    fun current(entries: List<WeightEntry>): WeightEntry? = entries.maxWithOrNull(compareBy({ it.date }, { it.id }))

    /** Série para o gráfico: cada registro com a média móvel da sua data. */
    fun series(entries: List<WeightEntry>): List<WeightPoint> =
        entries.sortedWith(compareBy({ it.date }, { it.id })).map { e ->
            WeightPoint(e.date, e.weightKg, movingAverage(entries, e.date) ?: e.weightKg)
        }
}
