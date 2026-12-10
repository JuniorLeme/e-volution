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
