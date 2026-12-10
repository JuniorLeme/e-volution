package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import kotlinx.coroutines.flow.Flow

/** Consultas derivadas do histórico: nada de PR, 1RM ou volume é armazenado. */
interface ProgressRepository {
    fun observeAllWorkSets(): Flow<List<WorkSetPoint>>
    suspend fun workSets(exerciseId: String): List<WorkSetPoint>
}
