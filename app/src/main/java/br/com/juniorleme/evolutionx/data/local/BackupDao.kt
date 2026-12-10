package br.com.juniorleme.evolutionx.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Acesso em lote para exportar e substituir todos os dados. Usar sempre dentro de uma transação. */
@Dao
interface BackupDao {
    @Query("SELECT * FROM exercise") suspend fun exercises(): List<ExerciseEntity>
    @Query("SELECT * FROM program") suspend fun programs(): List<ProgramEntity>
    @Query("SELECT * FROM routine") suspend fun routines(): List<RoutineEntity>
    @Query("SELECT * FROM routine_exercise") suspend fun routineExercises(): List<RoutineExerciseEntity>
    @Query("SELECT * FROM session") suspend fun sessions(): List<SessionEntity>
    @Query("SELECT * FROM session_exercise") suspend fun sessionExercises(): List<SessionExerciseEntity>
    @Query("SELECT * FROM session_set") suspend fun sets(): List<SetEntity>
    @Query("SELECT * FROM block_snapshot") suspend fun blockSnapshots(): List<BlockSnapshotEntity>
    @Query("SELECT * FROM block_snapshot_exercise") suspend fun blockSnapshotExercises(): List<BlockSnapshotExerciseEntity>
    @Query("SELECT * FROM body_weight") suspend fun bodyWeights(): List<BodyWeightEntity>
    @Query("SELECT * FROM goal") suspend fun goals(): List<GoalEntity>

    @Query("DELETE FROM session_set") suspend fun clearSets()
    @Query("DELETE FROM session_exercise") suspend fun clearSessionExercises()
    @Query("DELETE FROM session") suspend fun clearSessions()
    @Query("DELETE FROM block_snapshot_exercise") suspend fun clearBlockSnapshotExercises()
    @Query("DELETE FROM block_snapshot") suspend fun clearBlockSnapshots()
    @Query("DELETE FROM routine_exercise") suspend fun clearRoutineExercises()
    @Query("DELETE FROM routine") suspend fun clearRoutines()
    @Query("DELETE FROM program") suspend fun clearPrograms()
    @Query("DELETE FROM goal") suspend fun clearGoals()
    @Query("DELETE FROM body_weight") suspend fun clearBodyWeights()
    @Query("DELETE FROM exercise") suspend fun clearExercises()

    @Insert suspend fun insertExercises(list: List<ExerciseEntity>)
    @Insert suspend fun insertPrograms(list: List<ProgramEntity>)
    @Insert suspend fun insertRoutines(list: List<RoutineEntity>)
    @Insert suspend fun insertRoutineExercises(list: List<RoutineExerciseEntity>)
    @Insert suspend fun insertSessions(list: List<SessionEntity>)
    @Insert suspend fun insertSessionExercises(list: List<SessionExerciseEntity>)
    @Insert suspend fun insertSets(list: List<SetEntity>)
    @Insert suspend fun insertBlockSnapshots(list: List<BlockSnapshotEntity>)
    @Insert suspend fun insertBlockSnapshotExercises(list: List<BlockSnapshotExerciseEntity>)
    @Insert suspend fun insertBodyWeights(list: List<BodyWeightEntity>)
    @Insert suspend fun insertGoals(list: List<GoalEntity>)
}
