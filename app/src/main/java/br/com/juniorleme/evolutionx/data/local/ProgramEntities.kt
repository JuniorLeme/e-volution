package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "program")
@Serializable
data class ProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val active: Boolean,
    val nextRoutineIndex: Int,
    val createdAt: Long,
    val lapsPerBlock: Int = 2,
    val blockNumber: Int = 1,
    val blockStartedAt: Long = 0,
    val blockStartIndex: Int = 0,
)

@Entity(
    tableName = "routine",
    foreignKeys = [
        ForeignKey(ProgramEntity::class, parentColumns = ["id"], childColumns = ["programId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("programId")],
)
@Serializable
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val name: String,
    val position: Int,
)

@Entity(
    tableName = "routine_exercise",
    foreignKeys = [
        ForeignKey(RoutineEntity::class, parentColumns = ["id"], childColumns = ["routineId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("routineId"), Index("exerciseId")],
)
@Serializable
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseId: String,
    val position: Int,
    val workSets: Int,
    val warmupSets: Int,
    val repMin: Int,
    val repMax: Int,
    val incrementKg: Double,
    val restSeconds: Int,
)
