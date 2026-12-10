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
}
