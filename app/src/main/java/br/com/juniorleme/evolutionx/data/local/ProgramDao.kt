package br.com.juniorleme.evolutionx.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ProgramDao {
    @Query("SELECT * FROM program ORDER BY createdAt")
    abstract fun observePrograms(): Flow<List<ProgramEntity>>

    @Query("SELECT * FROM routine ORDER BY programId, position")
    abstract fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_exercise ORDER BY routineId, position")
    abstract fun observeRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM program WHERE id = :id")
    abstract suspend fun getProgram(id: Long): ProgramEntity?

    @Query("SELECT * FROM program WHERE active = 1 LIMIT 1")
    abstract suspend fun getActiveProgram(): ProgramEntity?

    @Query("SELECT * FROM routine WHERE programId = :programId ORDER BY position")
    abstract suspend fun getRoutines(programId: Long): List<RoutineEntity>

    @Query("SELECT * FROM routine WHERE id = :id")
    abstract suspend fun getRoutine(id: Long): RoutineEntity?

    @Query("SELECT * FROM routine_exercise WHERE routineId = :routineId ORDER BY position")
    abstract suspend fun getRoutineExercises(routineId: Long): List<RoutineExerciseEntity>

    @Query("SELECT COUNT(*) FROM routine_exercise WHERE exerciseId = :exerciseId")
    abstract suspend fun countUsages(exerciseId: String): Int

    @Insert abstract suspend fun insertProgram(entity: ProgramEntity): Long
    @Insert abstract suspend fun insertRoutine(entity: RoutineEntity): Long
    @Insert abstract suspend fun insertRoutineExercise(entity: RoutineExerciseEntity): Long
    @Update abstract suspend fun updateProgram(entity: ProgramEntity)
    @Update abstract suspend fun updateRoutine(entity: RoutineEntity)
    @Update abstract suspend fun updateRoutineExercise(entity: RoutineExerciseEntity)

    @Query("DELETE FROM program WHERE id = :id")
    abstract suspend fun deleteProgram(id: Long)

    @Query("DELETE FROM routine WHERE id = :id")
    abstract suspend fun deleteRoutine(id: Long)

    @Query("DELETE FROM routine_exercise WHERE id = :id")
    abstract suspend fun deleteRoutineExercise(id: Long)

    @Query("UPDATE program SET active = 0")
    abstract suspend fun deactivateAll()

    @Query("UPDATE program SET active = 1, nextRoutineIndex = 0, blockStartIndex = 0, blockStartedAt = :now WHERE id = :id")
    abstract suspend fun markActive(id: Long, now: Long)

    /** Só um programa ativo por vez. */
    @Transaction
    open suspend fun activate(id: Long) {
        deactivateAll()
        markActive(id, System.currentTimeMillis())
    }

    @Transaction
    open suspend fun applyExerciseOrder(routineId: Long, orderedIds: List<Long>) {
        val byId = getRoutineExercises(routineId).associateBy { it.id }
        orderedIds.forEachIndexed { index, id ->
            byId[id]?.let { updateRoutineExercise(it.copy(position = index)) }
        }
    }
}
