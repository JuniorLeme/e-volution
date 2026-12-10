package br.com.juniorleme.evolutionx.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ExerciseEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class EvolutionDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
}
