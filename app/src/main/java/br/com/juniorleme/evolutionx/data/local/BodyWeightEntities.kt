package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "body_weight")
@Serializable
data class BodyWeightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Data do registro como dia do calendário (LocalDate.toEpochDay), sem fuso. */
    val epochDay: Long,
    val weightKg: Double,
    val createdAt: Long,
)

@Dao
interface BodyWeightDao {
    @Query("SELECT * FROM body_weight ORDER BY epochDay DESC, id DESC")
    fun observeAll(): Flow<List<BodyWeightEntity>>

    @Insert suspend fun insert(entity: BodyWeightEntity): Long
    @Update suspend fun update(entity: BodyWeightEntity)

    @Query("SELECT * FROM body_weight WHERE id = :id")
    suspend fun get(id: Long): BodyWeightEntity?

    @Query("DELETE FROM body_weight WHERE id = :id")
    suspend fun delete(id: Long)
}
