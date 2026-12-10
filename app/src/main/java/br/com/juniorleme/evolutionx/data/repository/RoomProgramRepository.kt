package br.com.juniorleme.evolutionx.data.repository

import androidx.room.withTransaction
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.data.local.ExerciseEntity
import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.ProgramEntity
import br.com.juniorleme.evolutionx.data.local.RoutineEntity
import br.com.juniorleme.evolutionx.data.local.RoutineExerciseEntity
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.toDomain
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.model.RoutineExercise
import br.com.juniorleme.evolutionx.domain.program.ProgramTemplate
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class RoomProgramRepository @Inject constructor(
    private val db: EvolutionDatabase,
    private val dao: ProgramDao,
    private val exerciseDao: ExerciseDao,
) : ProgramRepository {

    override fun observePrograms(): Flow<List<Program>> = combine(
        dao.observePrograms(),
        dao.observeRoutines(),
        dao.observeRoutineExercises(),
        exerciseDao.observeAll(),
    ) { programs, routines, routineExercises, exercises ->
        assemble(programs, routines, routineExercises, exercises)
    }

    override fun observeProgram(id: Long): Flow<Program?> =
        observePrograms().map { list -> list.firstOrNull { it.id == id } }

    override fun observeRoutine(id: Long): Flow<Routine?> =
        observePrograms().map { list -> list.flatMap { it.routines }.firstOrNull { it.id == id } }

    override suspend fun getActiveProgram(): Program? =
        observePrograms().first().firstOrNull { it.active }

    override suspend fun createFromTemplate(template: ProgramTemplate, name: String): Long =
        db.withTransaction {
            val isFirst = dao.getActiveProgram() == null
            val programId = dao.insertProgram(
                ProgramEntity(
                    name = name.trim().ifEmpty { template.defaultName },
                    active = isFirst,
                    nextRoutineIndex = 0,
                    createdAt = System.currentTimeMillis(),
                    blockStartedAt = System.currentTimeMillis(),
                ),
            )
            template.routines.forEachIndexed { rIndex, routine ->
                val routineId = dao.insertRoutine(RoutineEntity(programId = programId, name = routine.name, position = rIndex))
                var position = 0
                routine.catalogIds.forEach { catalogId ->
                    val exercise = exerciseDao.get(catalogId)?.toDomain() ?: return@forEach
                    dao.insertRoutineExercise(newEntity(routineId, exercise, position++))
                }
            }
            programId
        }

    override suspend fun renameProgram(id: Long, name: String) {
        dao.getProgram(id)?.let { dao.updateProgram(it.copy(name = name.trim())) }
    }

    override suspend fun activate(id: Long) = dao.activate(id)

    override suspend fun deleteProgram(id: Long) = dao.deleteProgram(id)

    override suspend fun addRoutine(programId: Long, name: String): Long {
        val position = dao.getRoutines(programId).size
        return dao.insertRoutine(RoutineEntity(programId = programId, name = name.trim(), position = position))
    }

    override suspend fun renameRoutine(id: Long, name: String) {
        dao.getRoutine(id)?.let { dao.updateRoutine(it.copy(name = name.trim())) }
    }

    override suspend fun deleteRoutine(id: Long) {
        db.withTransaction {
            val routine = dao.getRoutine(id) ?: return@withTransaction
            dao.deleteRoutine(id)
            dao.getRoutines(routine.programId).forEachIndexed { index, r ->
                if (r.position != index) dao.updateRoutine(r.copy(position = index))
            }
            dao.getProgram(routine.programId)?.let { p ->
                val count = dao.getRoutines(p.id).size
                if (p.nextRoutineIndex >= count) dao.updateProgram(p.copy(nextRoutineIndex = 0))
            }
        }
    }

    override suspend fun addExercise(routineId: Long, exercise: Exercise) {
        val position = dao.getRoutineExercises(routineId).size
        dao.insertRoutineExercise(newEntity(routineId, exercise, position))
    }

    override suspend fun updateConfig(routineExerciseId: Long, config: RoutineExerciseConfig) {
        val current = db.query("SELECT routineId FROM routine_exercise WHERE id = ?", arrayOf(routineExerciseId))
            .use { if (it.moveToFirst()) it.getLong(0) else null } ?: return
        dao.getRoutineExercises(current).firstOrNull { it.id == routineExerciseId }?.let {
            dao.updateRoutineExercise(
                it.copy(
                    workSets = config.workSets,
                    warmupSets = config.warmupSets,
                    repMin = config.repMin,
                    repMax = config.repMax,
                    incrementKg = config.incrementKg,
                    restSeconds = config.restSeconds,
                ),
            )
        }
    }

    override suspend fun removeExercise(routineExerciseId: Long) {
        db.withTransaction {
            val routineId = db.query("SELECT routineId FROM routine_exercise WHERE id = ?", arrayOf(routineExerciseId))
                .use { if (it.moveToFirst()) it.getLong(0) else null } ?: return@withTransaction
            dao.deleteRoutineExercise(routineExerciseId)
            dao.applyExerciseOrder(routineId, dao.getRoutineExercises(routineId).map { it.id })
        }
    }

    override suspend fun reorderExercises(routineId: Long, orderedRoutineExerciseIds: List<Long>) =
        dao.applyExerciseOrder(routineId, orderedRoutineExerciseIds)

    override suspend fun advanceQueue(programId: Long) {
        db.withTransaction {
            val program = dao.getProgram(programId) ?: return@withTransaction
            val count = dao.getRoutines(programId).size
            if (count == 0) return@withTransaction
            dao.updateProgram(program.copy(nextRoutineIndex = (program.nextRoutineIndex + 1) % count))
        }
    }

    private fun newEntity(routineId: Long, exercise: Exercise, position: Int): RoutineExerciseEntity {
        val c = RoutineExerciseConfig.defaultFor(exercise)
        return RoutineExerciseEntity(
            routineId = routineId, exerciseId = exercise.id, position = position,
            workSets = c.workSets, warmupSets = c.warmupSets, repMin = c.repMin, repMax = c.repMax,
            incrementKg = c.incrementKg, restSeconds = c.restSeconds,
        )
    }

    private fun assemble(
        programs: List<ProgramEntity>,
        routines: List<RoutineEntity>,
        routineExercises: List<RoutineExerciseEntity>,
        exercises: List<ExerciseEntity>,
    ): List<Program> {
        val exerciseById = exercises.associate { it.id to it.toDomain() }
        val exercisesByRoutine = routineExercises.groupBy { it.routineId }
        val routinesByProgram = routines.groupBy { it.programId }
        return programs.map { p ->
            Program(
                id = p.id,
                name = p.name,
                active = p.active,
                nextRoutineIndex = p.nextRoutineIndex,
                lapsPerBlock = p.lapsPerBlock,
                blockNumber = p.blockNumber,
                blockStartedAt = p.blockStartedAt,
                blockStartIndex = p.blockStartIndex,
                routines = routinesByProgram[p.id].orEmpty().sortedBy { it.position }.map { r ->
                    Routine(
                        id = r.id,
                        programId = r.programId,
                        name = r.name,
                        position = r.position,
                        exercises = exercisesByRoutine[r.id].orEmpty().sortedBy { it.position }.mapNotNull { re ->
                            val exercise = exerciseById[re.exerciseId] ?: return@mapNotNull null
                            RoutineExercise(
                                id = re.id, routineId = re.routineId, exercise = exercise, position = re.position,
                                workSets = re.workSets, warmupSets = re.warmupSets, repMin = re.repMin, repMax = re.repMax,
                                incrementKg = re.incrementKg, restSeconds = re.restSeconds,
                            )
                        },
                    )
                },
            )
        }
    }
}
