package br.com.juniorleme.evolutionx.data.repository

import androidx.room.withTransaction
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotDao
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotEntity
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotExerciseEntity
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.SessionDao
import br.com.juniorleme.evolutionx.domain.block.BlockClassifier
import br.com.juniorleme.evolutionx.domain.block.BlockDecision
import br.com.juniorleme.evolutionx.domain.block.BlockSummary
import br.com.juniorleme.evolutionx.domain.block.BlockSummaryBuilder
import br.com.juniorleme.evolutionx.domain.block.Classification
import br.com.juniorleme.evolutionx.domain.block.ExerciseBlockResult
import br.com.juniorleme.evolutionx.domain.block.ExerciseBlockStats
import br.com.juniorleme.evolutionx.domain.block.ExerciseComparison
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.repository.BlockCloseRepository
import br.com.juniorleme.evolutionx.domain.repository.ExerciseDecision
import br.com.juniorleme.evolutionx.domain.repository.SnapshotHeader
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class RoomBlockCloseRepository @Inject constructor(
    private val db: EvolutionDatabase,
    private val programDao: ProgramDao,
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao,
    private val snapshotDao: BlockSnapshotDao,
) : BlockCloseRepository {

    private suspend fun statsFor(programId: Long, since: Long, until: Long): Pair<List<ExerciseBlockStats>, Int> {
        val ids = sessionDao.blockSessionIds(programId, since, until).toSet()
        val points = sessionDao.getWorkSets().filter { it.sessionId in ids }.map {
            WorkSetPoint(it.setId, it.exerciseId, it.sessionId, it.startedAt, it.setNumber, it.weightKg, it.reps, it.metric == "REPS_ONLY")
        }
        val names = exerciseDao.observeAll().first().associate { it.id to it.name }
        return BlockClassifier.statsFrom(points, names) to ids.size
    }

    private fun BlockSnapshotExerciseEntity.currentStats() =
        ExerciseBlockStats(exerciseId, exerciseName, repsOnly, sessionCount, bestLoadKg, best1RmKg, totalReps)

    private suspend fun previousStatsOf(programId: Long): Pair<List<ExerciseBlockStats>, Int?> {
        val last = snapshotDao.lastForProgram(programId) ?: return emptyList<ExerciseBlockStats>() to null
        return snapshotDao.getExercises(last.id).map { it.currentStats() } to last.blockNumber
    }

    override suspend fun preview(programId: Long): BlockSummary? {
        val p = programDao.getProgram(programId) ?: return null
        if (programDao.getRoutines(programId).isEmpty()) return null
        val (current, workouts) = statsFor(programId, p.blockStartedAt, Long.MAX_VALUE)
        val (previous, previousNumber) = previousStatsOf(programId)
        val header = BlockSummary(programId, p.name, p.blockNumber, p.lapsPerBlock, workouts, p.blockStartedAt, null, previousNumber, emptyList())
        return BlockSummaryBuilder.build(header, current, previous)
    }

    override suspend fun accept(programId: Long, decisions: Map<String, ExerciseDecision>): Long = db.withTransaction {
        val summary = checkNotNull(preview(programId)) { "Programa sem rotinas" }
        val p = checkNotNull(programDao.getProgram(programId))
        val now = System.currentTimeMillis()
        val snapshotId = snapshotDao.insertSnapshot(
            BlockSnapshotEntity(
                programId = programId, programName = summary.programName, blockNumber = summary.blockNumber,
                laps = summary.laps, workouts = summary.workouts, startedAt = summary.startedAt, closedAt = now,
                comparedWithBlock = summary.comparedWithBlock,
            ),
        )
        snapshotDao.insertExercises(
            summary.results.map { r ->
                val d = decisions[r.current.exerciseId] ?: ExerciseDecision(BlockDecision.KEEP)
                r.toEntity(snapshotId, d.decision, d.replacementExerciseId)
            },
        )
        applyDecisions(programId, decisions)
        val routineCount = programDao.getRoutines(programId).size
        programDao.updateProgram(
            p.copy(
                blockNumber = p.blockNumber + 1,
                blockStartedAt = now,
                blockStartIndex = if (routineCount == 0) 0 else p.nextRoutineIndex % routineCount,
            ),
        )
        snapshotId
    }

    private suspend fun applyDecisions(programId: Long, decisions: Map<String, ExerciseDecision>) {
        val routineExercises = programDao.getRoutines(programId).flatMap { programDao.getRoutineExercises(it.id) }
        val idsByRoutine = routineExercises.groupBy { it.routineId }.mapValues { (_, l) -> l.map { it.exerciseId }.toSet() }
        routineExercises.forEach { re ->
            val d = decisions[re.exerciseId] ?: return@forEach
            when (d.decision) {
                BlockDecision.KEEP -> Unit
                BlockDecision.REMOVE -> programDao.deleteRoutineExercise(re.id)
                // O exercício antigo sai da rotina; o histórico dele continua intacto.
                BlockDecision.REPLACE -> d.replacementExerciseId?.let { replacement ->
                    // Se a variação já está na mesma rotina, só tira o antigo para não duplicar.
                    if (replacement in idsByRoutine[re.routineId].orEmpty()) {
                        programDao.deleteRoutineExercise(re.id)
                    } else {
                        programDao.updateRoutineExercise(re.copy(exerciseId = replacement))
                    }
                }
            }
        }
    }

    override fun observeSnapshots(): Flow<List<SnapshotHeader>> = snapshotDao.observeSnapshots().map { list ->
        list.map { SnapshotHeader(it.id, it.programName, it.blockNumber, it.closedAt, it.workouts) }
    }

    override suspend fun getSnapshot(id: Long): BlockSummary? {
        val s = snapshotDao.getSnapshot(id) ?: return null
        val results = snapshotDao.getExercises(id).map { e ->
            ExerciseBlockResult(
                current = e.currentStats(),
                previous = if (e.hasPrevious) {
                    ExerciseBlockStats(e.exerciseId, e.exerciseName, e.repsOnly, e.prevSessionCount, e.prevBestLoadKg, e.prevBest1RmKg, e.prevTotalReps)
                } else {
                    null
                },
                comparison = ExerciseComparison(Classification.valueOf(e.classification), e.loadDeltaPct, e.oneRmDeltaPct, e.repsDeltaPct),
                decision = BlockDecision.valueOf(e.decision),
                replacementExerciseId = e.replacementExerciseId,
            )
        }
        return BlockSummary(s.programId, s.programName, s.blockNumber, s.laps, s.workouts, s.startedAt, s.closedAt, s.comparedWithBlock, results)
    }

    override suspend fun historyChangedSince(id: Long): Boolean {
        val s = snapshotDao.getSnapshot(id) ?: return false
        val programId = s.programId ?: return false
        val (live, workouts) = statsFor(programId, s.startedAt, s.closedAt)
        val stored = snapshotDao.getExercises(id).map { it.currentStats() }.associateBy { it.exerciseId }
        if (workouts != s.workouts || live.size != stored.size) return true
        return live.any { l ->
            val o = stored[l.exerciseId] ?: return@any true
            o.sessionCount != l.sessionCount || o.totalReps != l.totalReps || differs(o.bestLoadKg, l.bestLoadKg) || differs(o.best1RmKg, l.best1RmKg)
        }
    }

    private fun differs(a: Double?, b: Double?): Boolean = when {
        a == null && b == null -> false
        a == null || b == null -> true
        else -> abs(a - b) > 1e-6
    }

    override suspend fun refreshSnapshot(id: Long) = db.withTransaction {
        val s = snapshotDao.getSnapshot(id) ?: return@withTransaction
        val programId = s.programId ?: return@withTransaction
        val old = snapshotDao.getExercises(id)
        val (live, workouts) = statsFor(programId, s.startedAt, s.closedAt)
        val previousById = old.filter { it.hasPrevious }.associateBy { it.exerciseId }
        val decisionById = old.associateBy { it.exerciseId }
        val header = BlockSummary(programId, s.programName, s.blockNumber, s.laps, workouts, s.startedAt, s.closedAt, s.comparedWithBlock, emptyList())
        val previousStats = previousById.values.map {
            ExerciseBlockStats(it.exerciseId, it.exerciseName, it.repsOnly, it.prevSessionCount, it.prevBestLoadKg, it.prevBest1RmKg, it.prevTotalReps)
        }
        val rebuilt = BlockSummaryBuilder.build(header, live, previousStats)
        snapshotDao.deleteExercises(id)
        snapshotDao.insertExercises(
            rebuilt.results.map { r ->
                val d = decisionById[r.current.exerciseId]
                r.toEntity(id, d?.let { BlockDecision.valueOf(it.decision) } ?: BlockDecision.KEEP, d?.replacementExerciseId)
            },
        )
        snapshotDao.updateSnapshot(s.copy(workouts = workouts))
    }

    private fun ExerciseBlockResult.toEntity(snapshotId: Long, decision: BlockDecision, replacement: String?) =
        BlockSnapshotExerciseEntity(
            snapshotId = snapshotId, exerciseId = current.exerciseId, exerciseName = current.name, repsOnly = current.repsOnly,
            classification = comparison.classification.name, sessionCount = current.sessionCount,
            bestLoadKg = current.bestLoadKg, best1RmKg = current.best1RmKg, totalReps = current.totalReps,
            hasPrevious = previous != null, prevSessionCount = previous?.sessionCount ?: 0,
            prevBestLoadKg = previous?.bestLoadKg, prevBest1RmKg = previous?.best1RmKg, prevTotalReps = previous?.totalReps ?: 0,
            loadDeltaPct = comparison.loadDeltaPct, oneRmDeltaPct = comparison.oneRmDeltaPct, repsDeltaPct = comparison.repsDeltaPct,
            decision = decision.name, replacementExerciseId = replacement,
        )
}
