package br.com.juniorleme.evolutionx.domain.block

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType

/** Seleciona variações da mesma família e padrão de movimento para um exercício estagnado. */
object VariationSuggester {
    const val MAX_SUGGESTIONS = 3

    /**
     * Candidatos: mesma família, mesmo padrão, mesmo tipo de métrica, não arquivados, diferentes do atual
     * e fora da lista [excludeIds] (por exemplo, o que já está na rotina). Prefere equipamentos diferentes
     * do atual para dar variedade real; desempata por nome para a ordem ser estável.
     */
    fun suggest(
        current: Exercise,
        all: List<Exercise>,
        excludeIds: Set<String> = emptySet(),
        limit: Int = MAX_SUGGESTIONS,
    ): List<Exercise> {
        if (current.metric == MetricType.REPS_ONLY && current.difficulty > 0) {
            // Só-reps: a variação mais difícil vem primeiro, na ordem de dificuldade do catálogo.
            val harder = all.filter {
                it.id != current.id && !it.archived && it.id !in excludeIds && it.family == current.family &&
                    it.metric == MetricType.REPS_ONLY && it.difficulty > current.difficulty
            }.sortedBy { it.difficulty }
            if (harder.isNotEmpty()) return harder.take(limit)
        }
        val candidates = all.filter {
            it.id != current.id && !it.archived && it.id !in excludeIds &&
                it.family == current.family && it.pattern == current.pattern && it.metric == current.metric
        }
        val differentEquipment = candidates.filter { it.equipment != current.equipment }
        val ordered = (differentEquipment.sortedBy { it.name } + (candidates - differentEquipment.toSet()).sortedBy { it.name })
        return ordered.take(limit)
    }

    /** Variação imediatamente mais difícil na família (só-reps), usando a ordem do catálogo. */
    fun harderVariation(current: Exercise, all: List<Exercise>, excludeIds: Set<String> = emptySet()): Exercise? {
        if (current.metric != MetricType.REPS_ONLY || current.difficulty <= 0) return null
        return all.filter {
            it.id != current.id && !it.archived && it.id !in excludeIds &&
                it.family == current.family && it.metric == MetricType.REPS_ONLY && it.difficulty > current.difficulty
        }.minByOrNull { it.difficulty }
    }
}
