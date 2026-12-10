package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.exercise.ExerciseFilter
import br.com.juniorleme.evolutionx.domain.exercise.StatusFilter
import br.com.juniorleme.evolutionx.domain.exercise.TextNormalizer
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseFilterTest {

    private fun ex(
        id: String,
        name: String,
        muscle: MuscleGroup = MuscleGroup.CHEST,
        family: String = "Supinos",
        archived: Boolean = false,
        metric: MetricType = MetricType.LOAD_REPS,
    ) = Exercise(
        id = id, name = name, primaryMuscle = muscle, pattern = MovementPattern.HORIZONTAL_PUSH,
        family = family, archived = archived, metric = metric,
    )

    private val all = listOf(
        ex("1", "Elevação lateral", MuscleGroup.SHOULDERS, "Elevações"),
        ex("2", "Supino reto"),
        ex("3", "Prancha", MuscleGroup.ABS, "Pranchas", metric = MetricType.REPS_ONLY),
        ex("4", "Supino antigo", archived = true),
    )

    @Test fun normalizaAcentosECaixa() {
        assertEquals("elevacao", TextNormalizer.normalize("  ElevAção "))
    }

    @Test fun buscaIgnoraAcentos() {
        val r = ExerciseFilter(query = "elevacao").apply(all)
        assertEquals(listOf("1"), r.map { it.id })
    }

    @Test fun buscaPorFamilia() {
        val r = ExerciseFilter(query = "supinos").apply(all)
        assertEquals(listOf("2"), r.map { it.id })
    }

    @Test fun arquivadosFicamForaDaListaAtiva() {
        assertEquals(listOf("1", "3", "2"), ExerciseFilter().apply(all).map { it.id })
        assertEquals(listOf("4"), ExerciseFilter(status = StatusFilter.ARCHIVED).apply(all).map { it.id })
    }

    @Test fun filtraPorMusculoEMetrica() {
        assertEquals(listOf("1"), ExerciseFilter(muscle = MuscleGroup.SHOULDERS).apply(all).map { it.id })
        assertEquals(listOf("3"), ExerciseFilter(metric = MetricType.REPS_ONLY).apply(all).map { it.id })
    }
}
