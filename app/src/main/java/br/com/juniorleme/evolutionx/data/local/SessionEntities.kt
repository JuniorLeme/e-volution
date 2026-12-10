package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "session", indices = [Index("status"), Index("startedAt")])
@Serializable
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long?,
    val routineId: Long?,
    val name: String,
    val isFree: Boolean,
    val startedAt: Long,
    val finishedAt: Long?,
    val status: String,
)

@Entity(
    tableName = "session_exercise",
    foreignKeys = [ForeignKey(SessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId"), Index("exerciseId")],
)
@Serializable
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val position: Int,
    val plannedWorkSets: Int,
    val plannedWarmupSets: Int,
    val repMin: Int,
    val repMax: Int,
    val incrementKg: Double,
    val restSeconds: Int,
)

@Entity(
    tableName = "session_set",
    foreignKeys = [ForeignKey(SessionExerciseEntity::class, parentColumns = ["id"], childColumns = ["sessionExerciseId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionExerciseId"), Index("sessionId"), Index("exerciseId")],
)
@Serializable
data class SetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: Long,
    val sessionId: Long,
    val exerciseId: String,
    val setNumber: Int,
    val type: String,
    val weightKg: Double?,
    val reps: Int,
    val completedAt: Long,
)
