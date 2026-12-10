package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import br.com.juniorleme.evolutionx.domain.program.ConfigError
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfigValidator
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutineExerciseConfigTest {
    private fun ex(pattern: MovementPattern, muscle: MuscleGroup, metric: MetricType = MetricType.LOAD_REPS) =
        Exercise("x", "X", muscle, pattern = pattern, family = "F", metric = metric, defaultIncrementKg = 2.5)

    @Test fun descansoPadraoPorTipo() {
        assertEquals(120, RoutineExerciseConfig.defaultFor(ex(MovementPattern.SQUAT, MuscleGroup.QUADS)).restSeconds)
        assertEquals(90, RoutineExerciseConfig.defaultFor(ex(MovementPattern.ISOLATION, MuscleGroup.CHEST)).restSeconds)
        assertEquals(60, RoutineExerciseConfig.defaultFor(ex(MovementPattern.ISOLATION, MuscleGroup.BICEPS)).restSeconds)
        assertEquals(60, RoutineExerciseConfig.defaultFor(ex(MovementPattern.CORE, MuscleGroup.ABS)).restSeconds)
    }

    @Test fun somenteRepsNaoTemIncremento() {
        val c = RoutineExerciseConfig.defaultFor(ex(MovementPattern.CORE, MuscleGroup.ABS, MetricType.REPS_ONLY))
        assertEquals(0.0, c.incrementKg, 0.0)
        assertEquals(emptySet<ConfigError>(), RoutineExerciseConfigValidator.validate(c, MetricType.REPS_ONLY))
    }

    @Test fun validaFaixaDeRepsESeries() {
        val base = RoutineExerciseConfig.defaultFor(ex(MovementPattern.SQUAT, MuscleGroup.QUADS))
        assertEquals(setOf(ConfigError.REP_RANGE), RoutineExerciseConfigValidator.validate(base.copy(repMin = 12, repMax = 8), MetricType.LOAD_REPS))
        assertEquals(setOf(ConfigError.WORK_SETS), RoutineExerciseConfigValidator.validate(base.copy(workSets = 0), MetricType.LOAD_REPS))
        assertEquals(setOf(ConfigError.REST), RoutineExerciseConfigValidator.validate(base.copy(restSeconds = 5), MetricType.LOAD_REPS))
        assertEquals(setOf(ConfigError.INCREMENT), RoutineExerciseConfigValidator.validate(base.copy(incrementKg = 0.0), MetricType.LOAD_REPS))
    }
}
