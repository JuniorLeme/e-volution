package br.com.juniorleme.evolutionx.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class WorkSetRow(
    val setId: Long,
    val exerciseId: String,
    val sessionId: Long,
    val startedAt: Long,
    val setNumber: Int,
    val weightKg: Double?,
    val reps: Int,
    val metric: String,
    val muscle: String,
    val family: String,
)

@Dao
interface SessionDao {
    /** Treinos de programa que contam para a volta: sessões encerradas com ao menos uma série de trabalho. Treino livre não conta. */
    @Query(
        """
        SELECT COUNT(*) FROM session s
        WHERE s.programId = :programId AND s.isFree = 0 AND s.status != 'IN_PROGRESS' AND s.startedAt >= :since
          AND EXISTS (SELECT 1 FROM session_set t WHERE t.sessionId = s.id AND t.type = 'WORK')
        """,
    )
    fun observeBlockWorkouts(programId: Long, since: Long): Flow<Int>

    @Query(
        """
        SELECT s.id AS setId, s.exerciseId AS exerciseId, s.sessionId AS sessionId, ss.startedAt AS startedAt,
               s.setNumber AS setNumber, s.weightKg AS weightKg, s.reps AS reps, e.metric AS metric, e.primaryMuscle AS muscle, e.family AS family
        FROM session_set s
        JOIN session ss ON ss.id = s.sessionId
        JOIN exercise e ON e.id = s.exerciseId
        WHERE s.type = 'WORK'
        ORDER BY ss.startedAt, s.setNumber
        """,
    )
    fun observeWorkSets(): Flow<List<WorkSetRow>>

    @Query(
        """
        SELECT s.id AS setId, s.exerciseId AS exerciseId, s.sessionId AS sessionId, ss.startedAt AS startedAt,
               s.setNumber AS setNumber, s.weightKg AS weightKg, s.reps AS reps, e.metric AS metric, e.primaryMuscle AS muscle, e.family AS family
        FROM session_set s
        JOIN session ss ON ss.id = s.sessionId
        JOIN exercise e ON e.id = s.exerciseId
        WHERE s.type = 'WORK'
        ORDER BY ss.startedAt, s.setNumber
        """,
    )
    suspend fun getWorkSets(): List<WorkSetRow>

    @Insert suspend fun insertSession(entity: SessionEntity): Long
    @Insert suspend fun insertSessionExercise(entity: SessionExerciseEntity): Long
    @Insert suspend fun insertSet(entity: SetEntity): Long
    @Update suspend fun updateSession(entity: SessionEntity)
    @Update suspend fun updateSet(entity: SetEntity)

    @Query("DELETE FROM session_set WHERE id = :id")
    suspend fun deleteSet(id: Long)

    @Query("SELECT * FROM session WHERE status != 'IN_PROGRESS' ORDER BY startedAt DESC")
    fun observeFinished(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM session_set")
    fun observeAllSets(): Flow<List<SetEntity>>

    @Query("SELECT * FROM session WHERE id = :id")
    fun observeSession(id: Long): Flow<SessionEntity?>

    @Query("SELECT * FROM session_set WHERE sessionId = :id")
    fun observeSessionSets(id: Long): Flow<List<SetEntity>>

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun getSession(id: Long): SessionEntity?

    @Query("SELECT * FROM session WHERE status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    fun observeInProgress(): Flow<SessionEntity?>

    @Query("SELECT * FROM session WHERE status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    suspend fun getInProgress(): SessionEntity?

    @Query("SELECT * FROM session_exercise WHERE sessionId = :sessionId ORDER BY position")
    suspend fun getSessionExercises(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_set WHERE sessionId = :sessionId ORDER BY setNumber, id")
    suspend fun getSets(sessionId: Long): List<SetEntity>

    @Query("SELECT * FROM session_set WHERE id = :id")
    suspend fun getSet(id: Long): SetEntity?

    @Query(
        """
        SELECT s.* FROM session_set s
        WHERE s.sessionId = (
            SELECT ss.id FROM session ss
            JOIN session_set s2 ON s2.sessionId = ss.id
            WHERE s2.exerciseId = :exerciseId AND ss.id != :excludeSessionId AND ss.status != 'IN_PROGRESS'
            ORDER BY ss.startedAt DESC LIMIT 1
        ) AND s.exerciseId = :exerciseId
        ORDER BY s.setNumber, s.id
        """,
    )
    suspend fun lastPerformance(exerciseId: String, excludeSessionId: Long): List<SetEntity>

    @Query("SELECT * FROM session WHERE status = 'IN_PROGRESS' AND startedAt < :cutoff")
    suspend fun getOpenStartedBefore(cutoff: Long): List<SessionEntity>

    @Query("SELECT COUNT(*) FROM session_set WHERE sessionId = :sessionId")
    suspend fun countSets(sessionId: Long): Int

    @Query("SELECT MAX(completedAt) FROM session_set WHERE sessionId = :sessionId")
    suspend fun lastSetTime(sessionId: Long): Long?

    @Query("DELETE FROM session WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("SELECT COUNT(*) FROM session_set WHERE exerciseId = :exerciseId")
    suspend fun countSetsForExercise(exerciseId: String): Int

    /** Sessões de programa que contam no bloco: encerradas, com ≥ 1 série de trabalho, não livres. */
    @Query(
        """
        SELECT s.id FROM session s
        WHERE s.programId = :programId AND s.isFree = 0 AND s.status != 'IN_PROGRESS'
          AND s.startedAt >= :since AND s.startedAt <= :until
          AND EXISTS (SELECT 1 FROM session_set t WHERE t.sessionId = s.id AND t.type = 'WORK')
        """,
    )
    suspend fun blockSessionIds(programId: Long, since: Long, until: Long): List<Long>
}
