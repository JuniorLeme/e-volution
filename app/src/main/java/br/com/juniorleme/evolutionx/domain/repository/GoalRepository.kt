package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.domain.goal.GoalWithStatus
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun observeGoals(): Flow<List<Goal>>

    /** Metas com o estado derivado do histórico atual (série a série, peso a peso). */
    fun observeStatuses(): Flow<List<GoalWithStatus>>

    suspend fun create(goal: Goal): Long
    suspend fun extendDeadline(id: Long, newDeadline: LocalDate)
    suspend fun setArchived(id: Long, archived: Boolean)
    suspend fun delete(id: Long)
}
