package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Retrato congelado de um bloco aceito. Nunca é recalculado em silêncio. */
@Entity(tableName = "block_snapshot")
@Serializable
data class BlockSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long?,
    val programName: String,
    val blockNumber: Int,
    val laps: Int,
    val workouts: Int,
    val startedAt: Long,
    val closedAt: Long,
    val comparedWithBlock: Int?,
)

@Entity(
    tableName = "block_snapshot_exercise",
    foreignKeys = [ForeignKey(BlockSnapshotEntity::class, parentColumns = ["id"], childColumns = ["snapshotId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("snapshotId")],
)
@Serializable
data class BlockSnapshotExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val snapshotId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val repsOnly: Boolean,
    val classification: String,
    val sessionCount: Int,
    val bestLoadKg: Double?,
    val best1RmKg: Double?,
    val totalReps: Int,
    val hasPrevious: Boolean,
    val prevSessionCount: Int,
    val prevBestLoadKg: Double?,
    val prevBest1RmKg: Double?,
    val prevTotalReps: Int,
    val loadDeltaPct: Double?,
    val oneRmDeltaPct: Double?,
    val repsDeltaPct: Double?,
    val decision: String,
    val replacementExerciseId: String?,
)
