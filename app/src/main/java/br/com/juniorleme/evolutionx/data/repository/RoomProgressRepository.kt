package br.com.juniorleme.evolutionx.data.repository

import br.com.juniorleme.evolutionx.data.local.SessionDao
import br.com.juniorleme.evolutionx.data.local.WorkSetRow
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProgressRepository @Inject constructor(
    private val dao: SessionDao,
) : ProgressRepository {
    override fun observeAllWorkSets(): Flow<List<WorkSetPoint>> = dao.observeWorkSets().map { rows -> rows.map { it.toPoint() } }

    override suspend fun workSets(exerciseId: String): List<WorkSetPoint> =
        dao.getWorkSets().filter { it.exerciseId == exerciseId }.map { it.toPoint() }

    private fun WorkSetRow.toPoint() = WorkSetPoint(
        setId = setId, exerciseId = exerciseId, sessionId = sessionId, startedAt = startedAt,
        setNumber = setNumber, weightKg = weightKg, reps = reps, repsOnly = metric == "REPS_ONLY", muscle = muscle, family = family,
    )
}
