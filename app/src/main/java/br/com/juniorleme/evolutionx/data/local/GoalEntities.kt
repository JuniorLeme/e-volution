package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Só guarda a definição da meta. O estado (em andamento, atingida...) é sempre derivado do histórico. */
@Entity(tableName = "goal")
@Serializable
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val name: String,
    val exerciseId: String?,
    val targetLoadKg: Double?,
    val targetReps: Int?,
    val weeklyTarget: Int?,
    val targetWeightKg: Double?,
    val startWeightKg: Double?,
    val deadlineEpochDay: Long?,
    val createdEpochDay: Long,
    val archived: Boolean,
)

@Dao
interface GoalDao {
    @Query("SELECT * FROM goal ORDER BY id DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goal WHERE id = :id")
    suspend fun get(id: Long): GoalEntity?

    @Insert suspend fun insert(entity: GoalEntity): Long
    @Update suspend fun update(entity: GoalEntity)

    @Query("DELETE FROM goal WHERE id = :id")
    suspend fun delete(id: Long)
}
