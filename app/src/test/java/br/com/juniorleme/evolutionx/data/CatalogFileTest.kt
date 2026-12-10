package br.com.juniorleme.evolutionx.data

import br.com.juniorleme.evolutionx.data.catalog.CatalogFile
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Garante que o catálogo embutido é válido: IDs únicos e enums existentes. */
class CatalogFileTest {

    private val catalog = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogFile>(
        File("src/main/assets/catalog/exercises.json").readText(),
    )

    @Test fun idsUnicosEEstaveis() {
        val ids = catalog.exercises.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.startsWith("cat-") })
    }

    @Test fun enumsValidos() {
        catalog.exercises.forEach {
            MuscleGroup.valueOf(it.primaryMuscle)
            it.secondaryMuscles.forEach(MuscleGroup::valueOf)
            MovementPattern.valueOf(it.pattern)
            it.equipment?.let(Equipment::valueOf)
            MetricType.valueOf(it.metric)
            assertTrue(it.name.isNotBlank() && it.family.isNotBlank())
        }
    }

    @Test fun nomesUnicos() {
        val names = catalog.exercises.map { it.name.lowercase() }
        assertEquals(names.size, names.toSet().size)
    }

    @Test fun temEntre100e150Exercicios() {
        assertTrue(catalog.exercises.size in 100..150)
    }

    @Test fun familiaAgrupaMesmoMusculoEPadrao() {
        catalog.exercises.groupBy { it.family }.forEach { (family, list) ->
            assertEquals("músculo em $family", 1, list.map { it.primaryMuscle }.toSet().size)
            assertEquals("padrão em $family", 1, list.map { it.pattern }.toSet().size)
        }
    }

    @Test fun somenteRepsTemOrdemDeDificuldadeSemRepeticao() {
        val repsOnly = catalog.exercises.filter { it.metric == "REPS_ONLY" }
        assertTrue(repsOnly.isNotEmpty())
        repsOnly.groupBy { it.family }.forEach { (family, list) ->
            val ranks = list.map { it.difficulty }.sorted()
            assertEquals("dificuldade em $family", (1..list.size).toList(), ranks)
        }
    }

    @Test fun incrementoPadraoPorEquipamento() {
        val byEquipment = catalog.exercises.filter { it.metric == "LOAD_REPS" }.groupBy { it.equipment }
        assertTrue(byEquipment["BARBELL"]!!.all { it.defaultIncrementKg == 2.5 })
        assertTrue(byEquipment["DUMBBELL"]!!.all { it.defaultIncrementKg == 2.0 })
        assertTrue(byEquipment["MACHINE"]!!.all { it.defaultIncrementKg == 5.0 })
    }

    @Test fun modelosDeProgramaUsamSomenteIdsDoCatalogo() {
        val ids = catalog.exercises.map { it.id }.toSet()
        br.com.juniorleme.evolutionx.domain.program.ProgramTemplate.entries.forEach { t ->
            t.routines.flatMap { it.catalogIds }.forEach { assertTrue("$it em ${t.name}", it in ids) }
        }
    }
}
