package br.com.juniorleme.evolutionx.domain.session

import br.com.juniorleme.evolutionx.domain.model.SessionStatus

/** Regras de fechamento de sessão: esquecida (6 h), vazia e parcial. */
object SessionRules {
    const val STALE_AFTER_MILLIS = 6 * 60 * 60 * 1000L

    enum class StaleAction { KEEP_OPEN, CLOSE_INCOMPLETE, DISCARD }

    /** O que fazer com uma sessão ainda aberta na próxima abertura do app. */
    fun staleAction(startedAt: Long, now: Long, hasAnySets: Boolean): StaleAction = when {
        now - startedAt <= STALE_AFTER_MILLIS -> StaleAction.KEEP_OPEN
        hasAnySets -> StaleAction.CLOSE_INCOMPLETE
        else -> StaleAction.DISCARD
    }

    data class FinishAnalysis(
        val plannedExercises: Int,
        val completedExercises: Int,
        val skippedExercises: Int,
        val preservedSets: Int,
        val status: SessionStatus,
        /** Conta para a fila e para a volta do bloco: pelo menos uma série de trabalho. */
        val countsForQueue: Boolean,
        /** Sem nenhuma série de trabalho: não há o que preservar. */
        val shouldDiscard: Boolean,
    ) {
        val isPartial: Boolean get() = skippedExercises > 0
    }

    /**
     * [workSetsPerExercise]: séries de trabalho confirmadas de cada exercício planejado.
     * Exercício concluído = pelo menos uma série de trabalho confirmada.
     */
    fun analyze(workSetsPerExercise: List<Int>, warmupSets: Int = 0): FinishAnalysis {
        val planned = workSetsPerExercise.size
        val completed = workSetsPerExercise.count { it > 0 }
        val work = workSetsPerExercise.sum()
        val skipped = planned - completed
        return FinishAnalysis(
            plannedExercises = planned,
            completedExercises = completed,
            skippedExercises = skipped,
            preservedSets = work + warmupSets,
            status = if (skipped > 0) SessionStatus.PARTIAL else SessionStatus.COMPLETED,
            countsForQueue = work >= 1,
            shouldDiscard = work == 0,
        )
    }
}
