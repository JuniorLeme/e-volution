package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.block.BlockDecision
import br.com.juniorleme.evolutionx.domain.block.BlockSummary
import kotlinx.coroutines.flow.Flow

data class SnapshotHeader(
    val id: Long,
    val programName: String,
    val blockNumber: Int,
    val closedAt: Long,
    val workouts: Int,
)

/** Decisão por exercício ao aceitar o resumo. */
data class ExerciseDecision(val decision: BlockDecision, val replacementExerciseId: String? = null)

interface BlockCloseRepository {
    /** Resumo do bloco atual, calculado agora e ainda não gravado. */
    suspend fun preview(programId: Long): BlockSummary?

    /** Grava o retrato congelado e inicia o próximo bloco aplicando as decisões. Devolve o ID do retrato. */
    suspend fun accept(programId: Long, decisions: Map<String, ExerciseDecision>): Long

    fun observeSnapshots(): Flow<List<SnapshotHeader>>

    /** Retrato congelado, exatamente como foi aceito. */
    suspend fun getSnapshot(id: Long): BlockSummary?

    /** Verdadeiro se o histórico editado depois do fechamento já não bate com o retrato. */
    suspend fun historyChangedSince(id: Long): Boolean

    /** Reabre manualmente: recalcula o retrato com o histórico atual, mantendo as decisões. */
    suspend fun refreshSnapshot(id: Long)
}
