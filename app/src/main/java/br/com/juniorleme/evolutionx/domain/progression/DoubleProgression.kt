package br.com.juniorleme.evolutionx.domain.progression

import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.SetType
import kotlin.math.floor

sealed interface ProgressionResult {
    /** Sem sessão anterior utilizável: nada a sugerir. */
    data object NoHistory : ProgressionResult

    /** Mantém a carga anterior. */
    data class Hold(val loadKg: Double) : ProgressionResult

    /** Todas as séries de trabalho bateram o topo da faixa: subir a carga. */
    data class Increase(val previousLoadKg: Double, val newLoadKg: Double) : ProgressionResult {
        val deltaKg: Double get() = newLoadKg - previousLoadKg
    }
}

/** Progressão dupla: só sobe a carga quando todas as séries de trabalho da sessão anterior atingiram o topo da faixa. */
object DoubleProgression {
    private const val EPS = 1e-9

    fun suggest(
        previous: List<LoggedSet>,
        plannedWorkSets: Int,
        repMax: Int,
        incrementKg: Double,
    ): ProgressionResult {
        val work = previous.filter { it.type == SetType.WORK && (it.weightKg ?: 0.0) > 0.0 }
        if (work.isEmpty()) return ProgressionResult.NoHistory
        val load = work.maxOf { it.weightKg!! }
        val allAtTop = work.size >= plannedWorkSets && work.all { it.reps >= repMax }
        if (!allAtTop || incrementKg <= 0.0) return ProgressionResult.Hold(load)
        return ProgressionResult.Increase(load, nextValidLoad(load, incrementKg))
    }

    /** Próximo múltiplo do incremento estritamente acima da carga (cargas irregulares voltam à grade do exercício). */
    fun nextValidLoad(loadKg: Double, incrementKg: Double): Double {
        val steps = floor(loadKg / incrementKg + EPS)
        return round2((steps + 1) * incrementKg)
    }

    private fun round2(v: Double) = Math.round(v * 100) / 100.0
}

sealed interface RepsProgressionResult {
    data object NoHistory : RepsProgressionResult

    /** +1 repetição por série em relação à sessão anterior, limitada ao topo da faixa. */
    data class AddRep(val targetReps: List<Int>) : RepsProgressionResult

    /** Todas as séries já estão no topo: hora de uma variação mais difícil da família. */
    data object TopReached : RepsProgressionResult
}

/** Progressão de exercícios só-reps: +1 repetição até o topo da faixa; depois, variação mais difícil. */
object RepsProgression {
    fun suggest(previous: List<LoggedSet>, plannedWorkSets: Int, repMin: Int, repMax: Int): RepsProgressionResult {
        val work = previous.filter { it.type == SetType.WORK }.sortedBy { it.setNumber }
        if (work.isEmpty()) return RepsProgressionResult.NoHistory
        val atTop = work.size >= plannedWorkSets && work.all { it.reps >= repMax }
        if (atTop) return RepsProgressionResult.TopReached
        val targets = (0 until plannedWorkSets).map { i ->
            val base = work.getOrNull(i)?.reps ?: work.last().reps
            (base + 1).coerceIn(repMin, repMax)
        }
        return RepsProgressionResult.AddRep(targets)
    }
}
