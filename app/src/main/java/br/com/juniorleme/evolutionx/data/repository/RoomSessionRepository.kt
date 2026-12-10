package br.com.juniorleme.evolutionx.data.repository

import androidx.room.withTransaction
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.SessionDao
import br.com.juniorleme.evolutionx.data.local.SessionEntity
import br.com.juniorleme.evolutionx.data.local.SessionExerciseEntity
import br.com.juniorleme.evolutionx.data.local.SetEntity
import br.com.juniorleme.evolutionx.data.local.toDomain
import br.com.juniorleme.evolutionx.domain.history.SessionListItem
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SessionExercise
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.domain.model.SessionSummary
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import br.com.juniorleme.evolutionx.domain.progress.PrDetector
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.domain.session.Queue
import br.com.juniorleme.evolutionx.domain.session.SessionMetrics
import br.com.juniorleme.evolutionx.domain.session.SessionRules
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomSessionRepository @Inject constructor(
    private val db: EvolutionDatabase,
    private val dao: SessionDao,
    private val programDao: ProgramDao,
    private val exerciseDao: ExerciseDao,
) : SessionRepository {

    override fun observeInProgress(): Flow<Session?> =
        dao.observeInProgress().map { entity -> entity?.let { load(it) } }

    override suspend fun startFromRoutine(routine: Routine): Long = db.withTransaction {
        dao.getInProgress()?.let { return@withTransaction it.id }
        val sessionId = dao.insertSession(
            SessionEntity(
                programId = routine.programId, routineId = routine.id, name = routine.name,
                isFree = false, startedAt = System.currentTimeMillis(), finishedAt = null,
                status = SessionStatus.IN_PROGRESS.name,
            ),
        )
        routine.exercises.forEachIndexed { index, re ->
            dao.insertSessionExercise(
                SessionExerciseEntity(
                    sessionId = sessionId, exerciseId = re.exercise.id, position = index,
                    plannedWorkSets = re.workSets, plannedWarmupSets = re.warmupSets,
                    repMin = re.repMin, repMax = re.repMax, incrementKg = re.incrementKg, restSeconds = re.restSeconds,
                ),
            )
        }
        sessionId
    }

    override suspend fun startFree(): Long = db.withTransaction {
        dao.getInProgress()?.let { return@withTransaction it.id }
        dao.insertSession(
            SessionEntity(
                programId = null, routineId = null, name = "", isFree = true,
                startedAt = System.currentTimeMillis(), finishedAt = null, status = SessionStatus.IN_PROGRESS.name,
            ),
        )
    }

    override suspend fun getSession(id: Long): Session? = dao.getSession(id)?.let { load(it) }

    override suspend fun addExercise(sessionId: Long, exercise: Exercise): Long {
        val position = dao.getSessionExercises(sessionId).size
        val c = RoutineExerciseConfig.defaultFor(exercise)
        return dao.insertSessionExercise(
            SessionExerciseEntity(
                sessionId = sessionId, exerciseId = exercise.id, position = position,
                plannedWorkSets = c.workSets, plannedWarmupSets = c.warmupSets,
                repMin = c.repMin, repMax = c.repMax, incrementKg = c.incrementKg, restSeconds = c.restSeconds,
            ),
        )
    }

    override suspend fun lastPerformance(exerciseId: String, excludeSessionId: Long): List<LoggedSet> =
        dao.lastPerformance(exerciseId, excludeSessionId).map { it.toDomain() }

    override suspend fun saveSet(
        sessionExerciseId: Long, exerciseId: String, setNumber: Int, type: SetType, weightKg: Double?, reps: Int,
    ): Long {
        val sessionId = db.query("SELECT sessionId FROM session_exercise WHERE id = ?", arrayOf(sessionExerciseId))
            .use { if (it.moveToFirst()) it.getLong(0) else error("sessão não encontrada") }
        return dao.insertSet(
            SetEntity(
                sessionExerciseId = sessionExerciseId, sessionId = sessionId, exerciseId = exerciseId,
                setNumber = setNumber, type = type.name, weightKg = weightKg, reps = reps,
                completedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun updateSet(setId: Long, weightKg: Double?, reps: Int) {
        dao.getSet(setId)?.let { dao.updateSet(it.copy(weightKg = weightKg, reps = reps)) }
    }

    override suspend fun deleteSet(setId: Long) = dao.deleteSet(setId)

    override suspend fun editSet(setId: Long, weightKg: Double?, reps: Int, type: SetType) {
        dao.getSet(setId)?.let { dao.updateSet(it.copy(weightKg = weightKg, reps = reps, type = type.name)) }
    }

    override fun observeHistory(): Flow<List<SessionListItem>> =
        combine(dao.observeFinished(), dao.observeAllSets()) { sessions, sets ->
            val workBySession = sets.filter { it.type == SetType.WORK.name }.groupingBy { it.sessionId }.eachCount()
            sessions.map { s ->
                SessionListItem(
                    id = s.id, name = s.name, isFree = s.isFree,
                    programName = s.programId?.let { programDao.getProgram(it)?.name },
                    startedAt = s.startedAt, finishedAt = s.finishedAt,
                    status = SessionStatus.valueOf(s.status), workSets = workBySession[s.id] ?: 0,
                )
            }
        }

    override fun observeSession(id: Long): Flow<Session?> =
        combine(dao.observeSession(id), dao.observeSessionSets(id)) { entity, _ -> entity?.let { load(it) } }

    override suspend fun deleteSession(sessionId: Long) = dao.deleteSession(sessionId)

    override suspend fun finish(sessionId: Long): SessionSummary = db.withTransaction {
        val session = dao.getSession(sessionId) ?: error("sessão não encontrada")
        val finishedAt = System.currentTimeMillis()
        val sets = dao.getSets(session.id)
        val workPerExercise = dao.getSessionExercises(session.id).map { se ->
            sets.count { it.sessionExerciseId == se.id && it.type == SetType.WORK.name }
        }
        val analysis = SessionRules.analyze(workPerExercise, sets.count { it.type == SetType.WARMUP.name })
        dao.updateSession(session.copy(finishedAt = finishedAt, status = analysis.status.name))
        // Treino livre nunca avança a fila; parcial com pelo menos uma série de trabalho avança.
        if (!session.isFree && session.programId != null && analysis.countsForQueue) {
            val program = programDao.getProgram(session.programId)
            if (program != null) {
                val count = programDao.getRoutines(program.id).size
                programDao.updateProgram(program.copy(nextRoutineIndex = Queue.next(program.nextRoutineIndex, count)))
            }
        }
        buildSummary(session.copy(finishedAt = finishedAt))
    }

    override suspend fun discard(sessionId: Long) = dao.deleteSession(sessionId)

    override suspend fun closeStale(now: Long) {
        dao.getOpenStartedBefore(now - SessionRules.STALE_AFTER_MILLIS).forEach { s ->
            val hasSets = dao.countSets(s.id) > 0
            when (SessionRules.staleAction(s.startedAt, now, hasSets)) {
                SessionRules.StaleAction.DISCARD -> dao.deleteSession(s.id)
                SessionRules.StaleAction.CLOSE_INCOMPLETE -> dao.updateSession(
                    s.copy(
                        finishedAt = dao.lastSetTime(s.id) ?: s.startedAt,
                        status = SessionStatus.INCOMPLETE.name,
                    ),
                )
                SessionRules.StaleAction.KEEP_OPEN -> Unit
            }
        }
    }

    override suspend fun getSummary(sessionId: Long): SessionSummary? =
        dao.getSession(sessionId)?.takeIf { it.finishedAt != null }?.let { buildSummary(it) }

    private suspend fun buildSummary(session: SessionEntity): SessionSummary {
        val sets = dao.getSets(session.id).map { it.toDomain() }
        val nextName = if (session.isFree || session.programId == null) {
            null
        } else {
            programDao.getProgram(session.programId)?.let { p ->
                programDao.getRoutines(p.id).getOrNull(p.nextRoutineIndex)?.name
            }
        }
        return SessionSummary(
            durationMillis = (session.finishedAt ?: System.currentTimeMillis()) - session.startedAt,
            workSets = SessionMetrics.workSets(sets).size,
            volumeKg = SessionMetrics.volumeKg(sets),
            exerciseCount = dao.getSessionExercises(session.id).size,
            nextRoutineName = nextName,
            wasFree = session.isFree,
            recordCount = PrDetector.recordsInSession(
                dao.getWorkSets().map {
                    WorkSetPoint(it.setId, it.exerciseId, it.sessionId, it.startedAt, it.setNumber, it.weightKg, it.reps, it.metric == "REPS_ONLY")
                },
                session.id,
            ),
        )
    }

    private suspend fun load(entity: SessionEntity): Session {
        val sets = dao.getSets(entity.id).map { it.toDomain() }.groupBy { it.sessionExerciseId }
        val exercises = dao.getSessionExercises(entity.id).mapNotNull { se ->
            val exercise = exerciseDao.get(se.exerciseId)?.toDomain() ?: return@mapNotNull null
            SessionExercise(
                id = se.id, sessionId = se.sessionId, exercise = exercise, position = se.position,
                plannedWorkSets = se.plannedWorkSets, plannedWarmupSets = se.plannedWarmupSets,
                repMin = se.repMin, repMax = se.repMax, incrementKg = se.incrementKg, restSeconds = se.restSeconds,
                sets = sets[se.id].orEmpty(),
            )
        }
        return Session(
            id = entity.id, programId = entity.programId, routineId = entity.routineId, name = entity.name,
            isFree = entity.isFree, startedAt = entity.startedAt, finishedAt = entity.finishedAt,
            status = SessionStatus.valueOf(entity.status), exercises = exercises,
            programName = entity.programId?.let { programDao.getProgram(it)?.name },
        )
    }

    private fun SetEntity.toDomain() = LoggedSet(
        id = id, sessionExerciseId = sessionExerciseId, exerciseId = exerciseId, setNumber = setNumber,
        type = SetType.valueOf(type), weightKg = weightKg, reps = reps, completedAt = completedAt,
    )
}
