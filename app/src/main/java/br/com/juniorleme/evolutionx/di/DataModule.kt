package br.com.juniorleme.evolutionx.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import br.com.juniorleme.evolutionx.data.local.BackupDao
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotDao
import br.com.juniorleme.evolutionx.data.local.BodyWeightDao
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.data.local.GoalDao
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EvolutionDatabase =
        Room.databaseBuilder(context, EvolutionDatabase::class.java, "evolution.db")
            // Fase de desenvolvimento, sem usuários: o esquema ainda muda a cada ticket.
            // Migrações reais passam a ser obrigatórias antes da primeira versão publicada.
            .fallbackToDestructiveMigration()
            // Sem arquivo -wal: o arquivo principal sempre está completo para o Auto Backup.
            .setJournalMode(androidx.room.RoomDatabase.JournalMode.TRUNCATE)
            .build()

    @Provides
    fun provideExerciseDao(db: EvolutionDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun provideSessionDao(db: EvolutionDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideBlockSnapshotDao(db: EvolutionDatabase): BlockSnapshotDao = db.blockSnapshotDao()

    @Provides
    fun provideBodyWeightDao(db: EvolutionDatabase): BodyWeightDao = db.bodyWeightDao()

    @Provides
    fun provideGoalDao(db: EvolutionDatabase): GoalDao = db.goalDao()

    @Provides
    fun provideBackupDao(db: EvolutionDatabase): BackupDao = db.backupDao()

    @Provides
    fun provideProgramDao(db: EvolutionDatabase): ProgramDao = db.programDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("settings") },
        )
}
