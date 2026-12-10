package br.com.juniorleme.evolutionx.domain.session

import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.SetType

data class DraftRow(val type: SetType, val weightKg: Double?, val reps: Int)

/** Pré-preenchimento das séries com os valores da última sessão do exercício. */
object SetPrefill {
    private const val DEFAULT_WARMUP_REPS = 8

    fun drafts(
        plannedWarmups: Int,
        plannedWork: Int,
        repMin: Int,
        metric: MetricType,
        previous: List<LoggedSet>,
    ): List<DraftRow> {
        val prevWarmups = previous.filter { it.type == SetType.WARMUP }.sortedBy { it.setNumber }
        val prevWork = previous.filter { it.type == SetType.WORK }.sortedBy { it.setNumber }
        val loadMetric = metric == MetricType.LOAD_REPS
        val warmups = (0 until plannedWarmups).map { i ->
            val p = prevWarmups.getOrNull(i)
            DraftRow(SetType.WARMUP, if (loadMetric) p?.weightKg else null, p?.reps ?: DEFAULT_WARMUP_REPS)
        }
        val work = (0 until plannedWork).map { i ->
            val p = prevWork.getOrNull(i) ?: prevWork.lastOrNull()
            DraftRow(SetType.WORK, if (loadMetric) p?.weightKg else null, p?.reps ?: repMin)
        }
        return warmups + work
    }
}
