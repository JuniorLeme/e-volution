package br.com.juniorleme.evolutionx.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExerciseEntity::class,
        ProgramEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        SessionEntity::class,
        SessionExerciseEntity::class,
        SetEntity::class,
        BlockSnapshotEntity::class,
        BlockSnapshotExerciseEntity::class,
        BodyWeightEntity::class,
        GoalEntity::class,
    ],
    version = 9,
    exportSchema = true,
)
abstract class EvolutionDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun programDao(): ProgramDao
    abstract fun sessionDao(): SessionDao
    abstract fun blockSnapshotDao(): BlockSnapshotDao
    abstract fun bodyWeightDao(): BodyWeightDao
    abstract fun goalDao(): GoalDao
    abstract fun backupDao(): BackupDao
}
