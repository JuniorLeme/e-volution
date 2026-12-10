package br.com.juniorleme.evolutionx.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockSnapshotDao {
    @Insert suspend fun insertSnapshot(entity: BlockSnapshotEntity): Long
    @Update suspend fun updateSnapshot(entity: BlockSnapshotEntity)
    @Insert suspend fun insertExercises(list: List<BlockSnapshotExerciseEntity>)

    @Query("SELECT * FROM block_snapshot ORDER BY closedAt DESC")
    fun observeSnapshots(): Flow<List<BlockSnapshotEntity>>

    @Query("SELECT * FROM block_snapshot WHERE id = :id")
    suspend fun getSnapshot(id: Long): BlockSnapshotEntity?

    @Query("SELECT * FROM block_snapshot_exercise WHERE snapshotId = :id ORDER BY exerciseName")
    suspend fun getExercises(id: Long): List<BlockSnapshotExerciseEntity>

    @Query("SELECT * FROM block_snapshot WHERE programId = :programId ORDER BY blockNumber DESC LIMIT 1")
    suspend fun lastForProgram(programId: Long): BlockSnapshotEntity?

    @Query("DELETE FROM block_snapshot_exercise WHERE snapshotId = :id")
    suspend fun deleteExercises(id: Long)
}
