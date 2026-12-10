package br.com.juniorleme.evolutionx.data.repository

import br.com.juniorleme.evolutionx.data.local.GoalDao
import br.com.juniorleme.evolutionx.data.local.GoalEntity
import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.domain.goal.GoalEvaluator
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.goal.GoalWithStatus
import br.com.juniorleme.evolutionx.domain.repository.BodyWeightRepository
import br.com.juniorleme.evolutionx.domain.repository.GoalRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomGoalRepository @Inject constructor(
    private val dao: GoalDao,
    private val progress: ProgressRepository,
    private val weights: BodyWeightRepository,
) : GoalRepository {

    override fun observeGoals(): Flow<List<Goal>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeStatuses(): Flow<List<GoalWithStatus>> =
        combine(observeGoals(), progress.observeAllWorkSets(), weights.observeEntries()) { goals, sets, entries ->
            val today = LocalDate.now()
            val zone = ZoneId.systemDefault()
            goals.map { GoalWithStatus(it, GoalEvaluator.evaluate(it, sets, entries, today, zone)) }
        }

    override suspend fun create(goal: Goal): Long = dao.insert(goal.toEntity().copy(id = 0))

    override suspend fun extendDeadline(id: Long, newDeadline: LocalDate) {
        val g = dao.get(id) ?: return
        dao.update(g.copy(deadlineEpochDay = newDeadline.toEpochDay()))
    }

    override suspend fun setArchived(id: Long, archived: Boolean) {
        val g = dao.get(id) ?: return
        dao.update(g.copy(archived = archived))
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    private fun GoalEntity.toDomain() = Goal(
        id = id, type = GoalType.valueOf(type), name = name, exerciseId = exerciseId, targetLoadKg = targetLoadKg,
        targetReps = targetReps, weeklyTarget = weeklyTarget, targetWeightKg = targetWeightKg, startWeightKg = startWeightKg,
        deadline = deadlineEpochDay?.let { LocalDate.ofEpochDay(it) }, createdOn = LocalDate.ofEpochDay(createdEpochDay), archived = archived,
    )

    private fun Goal.toEntity() = GoalEntity(
        id = id, type = type.name, name = name, exerciseId = exerciseId, targetLoadKg = targetLoadKg, targetReps = targetReps,
        weeklyTarget = weeklyTarget, targetWeightKg = targetWeightKg, startWeightKg = startWeightKg,
        deadlineEpochDay = deadline?.toEpochDay(), createdEpochDay = createdOn.toEpochDay(), archived = archived,
    )
}
