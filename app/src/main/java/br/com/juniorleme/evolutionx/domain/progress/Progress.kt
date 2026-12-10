package br.com.juniorleme.evolutionx.domain.progress

/** Série de trabalho registrada (aquecimento nunca entra aqui). Tudo é derivado por consulta. */
data class WorkSetPoint(
    val setId: Long,
    val exerciseId: String,
    val sessionId: Long,
    val startedAt: Long,
    val setNumber: Int,
    val weightKg: Double?,
    val reps: Int,
    val repsOnly: Boolean,
    val muscle: String = "",
    val family: String = "",
)

object OneRepMax {
    const val MAX_REPS = 12

    /** Epley: carga × (1 + reps / 30). Séries acima de 12 repetições são ignoradas (continuam no volume). */
    fun estimate(weightKg: Double?, reps: Int): Double? {
        if (weightKg == null || weightKg <= 0.0 || reps < 1 || reps > MAX_REPS) return null
        return weightKg * (1 + reps / 30.0)
    }
}

enum class RecordType { LOAD, ONE_RM, REPS }

object PrDetector {
    private fun order() = compareBy<WorkSetPoint>({ it.startedAt }, { it.sessionId }, { it.setNumber }, { it.setId })

    /** Recordes batidos por [new] em relação às séries anteriores do mesmo exercício. A primeira série nunca é recorde. */
    fun check(prior: List<WorkSetPoint>, new: WorkSetPoint): Set<RecordType> {
        if (prior.isEmpty()) return emptySet()
        val records = mutableSetOf<RecordType>()
        if (new.repsOnly) {
            if (new.reps > prior.maxOf { it.reps }) records += RecordType.REPS
            return records
        }
        val priorMaxLoad = prior.mapNotNull { it.weightKg }.maxOrNull() ?: 0.0
        if ((new.weightKg ?: 0.0) > priorMaxLoad) records += RecordType.LOAD
        val priorMax1Rm = prior.mapNotNull { OneRepMax.estimate(it.weightKg, it.reps) }.maxOrNull() ?: 0.0
        val new1Rm = OneRepMax.estimate(new.weightKg, new.reps)
        if (new1Rm != null && new1Rm > priorMax1Rm) records += RecordType.ONE_RM
        return records
    }

    /** Pares (exercício, sessão) em que houve recorde, em ordem cronológica. */
    fun recordSessions(all: List<WorkSetPoint>): List<Pair<String, Long>> {
        val result = linkedSetOf<Pair<String, Long>>()
        val history = mutableMapOf<String, MutableList<WorkSetPoint>>()
        all.sortedWith(order()).forEach { p ->
            val prior = history.getOrPut(p.exerciseId) { mutableListOf() }
            if (check(prior, p).isNotEmpty()) result += p.exerciseId to p.sessionId
            prior += p
        }
        return result.toList()
    }

    /** Quantos exercícios bateram recorde na sessão. */
    fun recordsInSession(all: List<WorkSetPoint>, sessionId: Long): Int =
        recordSessions(all).count { it.second == sessionId }

    /** Recordes (exercício × sessão) em sessões iniciadas depois de [sinceMillis]. */
    fun recordsSince(all: List<WorkSetPoint>, sinceMillis: Long): Int {
        val startBySession = all.associate { it.sessionId to it.startedAt }
        return recordSessions(all).count { (startBySession[it.second] ?: 0L) >= sinceMillis }
    }
}

enum class ChartMetric { MAX_LOAD, ONE_RM, MAX_REPS, TOTAL_REPS }

enum class ChartPeriod(val days: Int?) { ONE_MONTH(30), THREE_MONTHS(90), SIX_MONTHS(180), ONE_YEAR(365), ALL(null) }

/** Resumo de um exercício em uma sessão. */
data class SessionProgress(
    val sessionId: Long,
    val startedAt: Long,
    val maxLoadKg: Double?,
    val best1RmKg: Double?,
    val maxReps: Int,
    val totalReps: Int,
) {
    fun value(metric: ChartMetric): Double? = when (metric) {
        ChartMetric.MAX_LOAD -> maxLoadKg
        ChartMetric.ONE_RM -> best1RmKg
        ChartMetric.MAX_REPS -> maxReps.toDouble()
        ChartMetric.TOTAL_REPS -> totalReps.toDouble()
    }
}

data class Evolution(val deltaValue: Double, val atMillis: Long)

object ProgressSeries {
    fun bySession(points: List<WorkSetPoint>): List<SessionProgress> =
        points.groupBy { it.sessionId }.map { (sessionId, sets) ->
            SessionProgress(
                sessionId = sessionId,
                startedAt = sets.first().startedAt,
                maxLoadKg = sets.mapNotNull { it.weightKg }.maxOrNull(),
                best1RmKg = sets.mapNotNull { OneRepMax.estimate(it.weightKg, it.reps) }.maxOrNull(),
                maxReps = sets.maxOf { it.reps },
                totalReps = sets.sumOf { it.reps },
            )
        }.sortedBy { it.startedAt }

    fun filter(series: List<SessionProgress>, period: ChartPeriod, now: Long): List<SessionProgress> {
        val days = period.days ?: return series
        val cutoff = now - days * 86_400_000L
        return series.filter { it.startedAt >= cutoff }
    }

    /** Última sessão cujo valor superou o da sessão anterior. */
    fun lastEvolution(series: List<SessionProgress>, metric: ChartMetric): Evolution? {
        val values = series.mapNotNull { s -> s.value(metric)?.let { s.startedAt to it } }
        for (i in values.lastIndex downTo 1) {
            val delta = values[i].second - values[i - 1].second
            if (delta > 0) return Evolution(delta, values[i].first)
        }
        return null
    }
}
