package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.program.BlockProgress
import kotlinx.coroutines.flow.Flow

data class BlockState(
    val programId: Long,
    val programName: String,
    val blockNumber: Int,
    val progress: BlockProgress,
)

interface BlockRepository {
    /** Bloco do programa ativo; null se não há programa ativo com rotinas. */
    fun observeActiveBlock(): Flow<BlockState?>
    fun observeBlock(programId: Long): Flow<BlockState?>

    /** Define 2 ou 3 voltas por bloco; qualquer outro valor é ignorado. */
    suspend fun setLaps(programId: Long, laps: Int)
}
