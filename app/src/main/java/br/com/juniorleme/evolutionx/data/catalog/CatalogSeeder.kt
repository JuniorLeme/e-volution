package br.com.juniorleme.evolutionx.data.catalog

import android.content.Context
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.ExerciseEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CatalogExercise(
    val id: String,
    val name: String,
    val primaryMuscle: String,
    val secondaryMuscles: List<String> = emptyList(),
    val pattern: String,
    val family: String,
    val equipment: String? = null,
    val metric: String = "LOAD_REPS",
    val defaultIncrementKg: Double = 2.5,
    val notes: String = "",
    val difficulty: Int = 0,
)

@Serializable
data class CatalogFile(val version: Int, val exercises: List<CatalogExercise>)

/** Carrega o catálogo embutido de forma idempotente, por ID estável. */
@Singleton
class CatalogSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: ExerciseDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun seed() {
        dao.insertAllIgnoring(loadAll())
    }

    /** Versão original (de fábrica) de um exercício do catálogo, ou null se o ID não é do catálogo. */
    fun original(id: String): ExerciseEntity? = loadAll().firstOrNull { it.id == id }

    private fun loadAll(): List<ExerciseEntity> {
        val text = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
        return json.decodeFromString<CatalogFile>(text).exercises.map { it.toEntity() }
    }

    private fun CatalogExercise.toEntity() = ExerciseEntity(
        id = id,
        name = name,
        primaryMuscle = primaryMuscle,
        secondaryMuscles = secondaryMuscles.joinToString(","),
        pattern = pattern,
        family = family,
        equipment = equipment,
        metric = metric,
        defaultIncrementKg = if (metric == "REPS_ONLY") 0.0 else defaultIncrementKg,
        notes = notes,
        archived = false,
        fromCatalog = true,
        difficulty = difficulty,
    )

    private companion object {
        const val ASSET_PATH = "catalog/exercises.json"
    }
}
