package br.com.juniorleme.evolutionx.di

import br.com.juniorleme.evolutionx.data.repository.DataStoreSettingsRepository
import br.com.juniorleme.evolutionx.data.rest.ServiceRestTimerController
import br.com.juniorleme.evolutionx.domain.rest.RestTimerController
import br.com.juniorleme.evolutionx.data.repository.RoomExerciseRepository
import br.com.juniorleme.evolutionx.data.repository.RoomBlockCloseRepository
import br.com.juniorleme.evolutionx.data.repository.RoomBackupRepository
import br.com.juniorleme.evolutionx.data.repository.RoomBodyWeightRepository
import br.com.juniorleme.evolutionx.domain.repository.BackupRepository
import br.com.juniorleme.evolutionx.data.repository.RoomGoalRepository
import br.com.juniorleme.evolutionx.domain.repository.GoalRepository
import br.com.juniorleme.evolutionx.domain.repository.BodyWeightRepository
import br.com.juniorleme.evolutionx.data.repository.RoomBlockRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockCloseRepository
import br.com.juniorleme.evolutionx.data.repository.RoomProgramRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockRepository
import br.com.juniorleme.evolutionx.data.repository.RoomProgressRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import br.com.juniorleme.evolutionx.data.repository.RoomSessionRepository
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import br.com.juniorleme.evolutionx.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindExerciseRepository(impl: RoomExerciseRepository): ExerciseRepository

    @Binds
    abstract fun bindRestTimerController(impl: ServiceRestTimerController): RestTimerController

    @Binds
    abstract fun bindBackupRepository(impl: RoomBackupRepository): BackupRepository

    @Binds
    abstract fun bindGoalRepository(impl: RoomGoalRepository): GoalRepository

    @Binds
    abstract fun bindBodyWeightRepository(impl: RoomBodyWeightRepository): BodyWeightRepository

    @Binds
    abstract fun bindBlockCloseRepository(impl: RoomBlockCloseRepository): BlockCloseRepository

    @Binds
    abstract fun bindBlockRepository(impl: RoomBlockRepository): BlockRepository

    @Binds
    abstract fun bindProgressRepository(impl: RoomProgressRepository): ProgressRepository

    @Binds
    abstract fun bindSessionRepository(impl: RoomSessionRepository): SessionRepository

    @Binds
    abstract fun bindProgramRepository(impl: RoomProgramRepository): ProgramRepository
}
