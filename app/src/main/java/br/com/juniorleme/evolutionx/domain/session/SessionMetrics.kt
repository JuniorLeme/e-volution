package br.com.juniorleme.evolutionx.domain.session

import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.SetType

object SessionMetrics {
    /** Aquecimento nunca entra no volume de trabalho. */
    fun workSets(sets: List<LoggedSet>): List<LoggedSet> = sets.filter { it.type == SetType.WORK }

    fun volumeKg(sets: List<LoggedSet>): Double =
        workSets(sets).sumOf { (it.weightKg ?: 0.0) * it.reps }
}

object Queue {
    /** Próxima posição da fila rotativa A→B→C→A. */
    fun next(index: Int, routineCount: Int): Int =
        if (routineCount <= 0) 0 else (index + 1) % routineCount
}
