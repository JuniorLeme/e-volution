package br.com.juniorleme.evolutionx.domain.block

import br.com.juniorleme.evolutionx.domain.progress.OneRepMax
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint

enum class Classification { EVOLVED, STAGNATED, REGRESSED, NO_COMPARISON, INSUFFICIENT_DATA }

/** Números de um exercício em um bloco (apenas séries de trabalho). */
data class ExerciseBlockStats(
    val exerciseId: String,
    val name: String,
    val repsOnly: Boolean,
    val sessionCount: Int,
    val bestLoadKg: Double?,
    val best1RmKg: Double?,
    val totalReps: Int,
)

data class ExerciseComparison(
    val classification: Classification,
    val loadDeltaPct: Double?,
    val oneRmDeltaPct: Double?,
    val repsDeltaPct: Double?,
)

/**
 * Critério aprovado: classifica pelo 1RM estimado (> +1% evoluiu, < −1% regrediu); entre os dois olha as
 * repetições totais (≥ +5% evoluiu, senão estagnou). Exercícios só de repetições usam só repetições totais.
 * Mínimo de 2 sessões no bloco (nos dois blocos); abaixo disso, dados insuficientes. Só compara o mesmo exercício.
 */
object BlockClassifier {
    const val MIN_SESSIONS = 2
    const val ONE_RM_THRESHOLD_PCT = 1.0
    const val REPS_THRESHOLD_PCT = 5.0

    fun compare(current: ExerciseBlockStats, previous: ExerciseBlockStats?): ExerciseComparison {
        if (previous != null && previous.exerciseId != current.exerciseId) {
            return ExerciseComparison(Classification.NO_COMPARISON, null, null, null)
        }
        val loadDelta = pct(previous?.bestLoadKg, current.bestLoadKg)
        val oneRmDelta = pct(previous?.best1RmKg, current.best1RmKg)
        val repsDelta = pct(previous?.totalReps?.toDouble(), current.totalReps.toDouble())
        fun result(c: Classification) = ExerciseComparison(c, loadDelta, oneRmDelta, repsDelta)

        if (current.sessionCount < MIN_SESSIONS) return result(Classification.INSUFFICIENT_DATA)
        if (previous == null) return result(Classification.NO_COMPARISON)
        if (previous.sessionCount < MIN_SESSIONS) return result(Classification.INSUFFICIENT_DATA)

        if (current.repsOnly || previous.repsOnly) {
            if (repsDelta == null) return result(Classification.INSUFFICIENT_DATA)
            return result(
                when {
                    repsDelta >= REPS_THRESHOLD_PCT -> Classification.EVOLVED
                    repsDelta <= -REPS_THRESHOLD_PCT -> Classification.REGRESSED
                    else -> Classification.STAGNATED
                },
            )
        }
        if (oneRmDelta == null) return result(Classification.INSUFFICIENT_DATA)
        return result(
            when {
                oneRmDelta > ONE_RM_THRESHOLD_PCT -> Classification.EVOLVED
                oneRmDelta < -ONE_RM_THRESHOLD_PCT -> Classification.REGRESSED
                (repsDelta ?: 0.0) >= REPS_THRESHOLD_PCT -> Classification.EVOLVED
                else -> Classification.STAGNATED
            },
        )
    }

    private fun pct(old: Double?, new: Double?): Double? =
        if (old == null || new == null || old <= 0.0) null else (new - old) / old * 100.0

    /** Agrega as séries de trabalho de um bloco por exercício. */
    fun statsFrom(points: List<WorkSetPoint>, names: Map<String, String>): List<ExerciseBlockStats> =
        points.groupBy { it.exerciseId }.map { (id, sets) ->
            ExerciseBlockStats(
                exerciseId = id,
                name = names[id] ?: id,
                repsOnly = sets.first().repsOnly,
                sessionCount = sets.map { it.sessionId }.distinct().size,
                bestLoadKg = if (sets.first().repsOnly) null else sets.mapNotNull { it.weightKg }.maxOrNull(),
                best1RmKg = if (sets.first().repsOnly) null else sets.mapNotNull { OneRepMax.estimate(it.weightKg, it.reps) }.maxOrNull(),
                totalReps = sets.sumOf { it.reps },
            )
        }.sortedBy { it.name }
}

/** Decisão do usuário para o exercício no próximo bloco. */
enum class BlockDecision { KEEP, REMOVE, REPLACE }

data class ExerciseBlockResult(
    val current: ExerciseBlockStats,
    val previous: ExerciseBlockStats?,
    val comparison: ExerciseComparison,
    val decision: BlockDecision = BlockDecision.KEEP,
    val replacementExerciseId: String? = null,
)

data class BlockSummary(
    val programId: Long?,
    val programName: String,
    val blockNumber: Int,
    val laps: Int,
    val workouts: Int,
    val startedAt: Long,
    val closedAt: Long?,
    /** Número do bloco usado como base de comparação; null se não havia bloco anterior. */
    val comparedWithBlock: Int?,
    val results: List<ExerciseBlockResult>,
) {
    val evolved: Int get() = results.count { it.comparison.classification == Classification.EVOLVED }
    val stagnated: Int get() = results.count { it.comparison.classification == Classification.STAGNATED }
    val regressed: Int get() = results.count { it.comparison.classification == Classification.REGRESSED }
}

object BlockSummaryBuilder {
    /** Monta o resumo comparando cada exercício apenas com ele mesmo no bloco anterior. */
    fun build(
        header: BlockSummary,
        currentStats: List<ExerciseBlockStats>,
        previousStats: List<ExerciseBlockStats>,
    ): BlockSummary {
        val prevById = previousStats.associateBy { it.exerciseId }
        return header.copy(
            results = currentStats.map { cur ->
                val prev = prevById[cur.exerciseId]
                ExerciseBlockResult(cur, prev, BlockClassifier.compare(cur, prev))
            },
        )
    }
}
