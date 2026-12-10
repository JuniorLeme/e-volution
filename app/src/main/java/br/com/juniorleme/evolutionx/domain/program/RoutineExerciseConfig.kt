package br.com.juniorleme.evolutionx.domain.program

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup

/** Parâmetros editáveis de um exercício numa rotina. */
data class RoutineExerciseConfig(
    val workSets: Int,
    val warmupSets: Int,
    val repMin: Int,
    val repMax: Int,
    val incrementKg: Double,
    val restSeconds: Int,
) {
    companion object {
        const val MAX_WORK_SETS = 10
        const val MAX_WARMUP_SETS = 5
        const val MIN_REST = 15
        const val MAX_REST = 600

        /** Descanso padrão: 120 s em compostos, 90 s em isoladores grandes, 60 s em pequenos e core. */
        fun defaultRest(exercise: Exercise): Int = when {
            exercise.pattern == MovementPattern.CORE -> 60
            exercise.pattern != MovementPattern.ISOLATION -> 120
            exercise.primaryMuscle in smallMuscles -> 60
            else -> 90
        }

        private val smallMuscles = setOf(
            MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS,
            MuscleGroup.CALVES, MuscleGroup.ABS,
        )

        fun defaultFor(exercise: Exercise): RoutineExerciseConfig {
            val compound = exercise.pattern != MovementPattern.ISOLATION && exercise.pattern != MovementPattern.CORE
            return RoutineExerciseConfig(
                workSets = 3,
                warmupSets = 0,
                repMin = if (compound) 8 else 10,
                repMax = if (compound) 12 else 15,
                incrementKg = if (exercise.metric == MetricType.REPS_ONLY) 0.0 else exercise.defaultIncrementKg,
                restSeconds = defaultRest(exercise),
            )
        }
    }
}

enum class ConfigError { WORK_SETS, WARMUP_SETS, REP_RANGE, INCREMENT, REST }

object RoutineExerciseConfigValidator {
    fun validate(config: RoutineExerciseConfig, metric: MetricType): Set<ConfigError> {
        val errors = mutableSetOf<ConfigError>()
        if (config.workSets !in 1..RoutineExerciseConfig.MAX_WORK_SETS) errors += ConfigError.WORK_SETS
        if (config.warmupSets !in 0..RoutineExerciseConfig.MAX_WARMUP_SETS) errors += ConfigError.WARMUP_SETS
        if (config.repMin < 1 || config.repMax < config.repMin) errors += ConfigError.REP_RANGE
        if (metric == MetricType.LOAD_REPS && config.incrementKg <= 0.0) errors += ConfigError.INCREMENT
        if (config.restSeconds !in RoutineExerciseConfig.MIN_REST..RoutineExerciseConfig.MAX_REST) errors += ConfigError.REST
        return errors
    }
}
