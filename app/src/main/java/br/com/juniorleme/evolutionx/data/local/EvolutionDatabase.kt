package br.com.juniorleme.evolutionx.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AppMetaEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class EvolutionDatabase : RoomDatabase()
