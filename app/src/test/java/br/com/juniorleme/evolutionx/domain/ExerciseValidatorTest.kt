package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.exercise.ExerciseError
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseValidator
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseValidatorTest {

    private fun ex(id: String = "a", name: String = "Supino", inc: Double = 2.5, metric: MetricType = MetricType.LOAD_REPS) =
        Exercise(id, name, MuscleGroup.CHEST, pattern = MovementPattern.HORIZONTAL_PUSH, family = "Supinos",
            metric = metric, defaultIncrementKg = inc)

    @Test fun nomeObrigatorio() {
        assertEquals(setOf(ExerciseError.NAME_REQUIRED), ExerciseValidator.validate(ex(name = "  "), emptyList()))
    }

    @Test fun nomeDuplicadoIgnoraAcentosMasNaoOProprio() {
        val outro = ex(id = "b", name = "Elevação")
        assertEquals(setOf(ExerciseError.NAME_DUPLICATE), ExerciseValidator.validate(ex(name = "elevacao"), listOf(outro)))
        assertEquals(emptySet<ExerciseError>(), ExerciseValidator.validate(outro, listOf(outro)))
    }

    @Test fun incrementoPositivoSoParaCargaEReps() {
        assertEquals(setOf(ExerciseError.INCREMENT_INVALID), ExerciseValidator.validate(ex(inc = 0.0), emptyList()))
        assertEquals(emptySet<ExerciseError>(), ExerciseValidator.validate(ex(inc = 0.0, metric = MetricType.REPS_ONLY), emptyList()))
    }
}
