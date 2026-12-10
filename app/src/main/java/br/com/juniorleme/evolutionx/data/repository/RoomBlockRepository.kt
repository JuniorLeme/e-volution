package br.com.juniorleme.evolutionx.data.repository

import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.SessionDao
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.domain.program.BlockProgress
import br.com.juniorleme.evolutionx.domain.repository.BlockRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockState
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class RoomBlockRepository @Inject constructor(
    private val programs: ProgramRepository,
    private val programDao: ProgramDao,
    private val sessionDao: SessionDao,
) : BlockRepository {

    override fun observeActiveBlock(): Flow<BlockState?> =
        programs.observePrograms().map { list -> list.firstOrNull { it.active } }.distinctUntilChanged().toBlock()

    override fun observeBlock(programId: Long): Flow<BlockState?> = programs.observeProgram(programId).toBlock()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Flow<Program?>.toBlock(): Flow<BlockState?> = flatMapLatest { p ->
        if (p == null || p.routines.isEmpty()) {
            flowOf<BlockState?>(null)
        } else {
            sessionDao.observeBlockWorkouts(p.id, p.blockStartedAt).map { done ->
                BlockState(
                    programId = p.id,
                    programName = p.name,
                    blockNumber = p.blockNumber,
                    progress = BlockProgress(p.lapsPerBlock, p.routines.map { it.name }, p.blockStartIndex, done),
                ) as BlockState?
            }
        }
    }

    override suspend fun setLaps(programId: Long, laps: Int) {
        if (!BlockProgress.validLaps(laps)) return
        val p = programDao.getProgram(programId) ?: return
        programDao.updateProgram(p.copy(lapsPerBlock = laps))
    }
}
