package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.model.Exercise
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun observeAll(): Flow<List<Exercise>>
    fun observe(id: String): Flow<Exercise?>
    suspend fun get(id: String): Exercise?
    suspend fun save(exercise: Exercise)
    suspend fun setArchived(id: String, archived: Boolean)
    /** Devolve um exercício do catálogo à versão original. Falso se não for do catálogo. */
    suspend fun restoreOriginal(id: String): Boolean

    suspend fun hasHistory(id: String): Boolean

    /** Apaga só se não houver nenhuma série registrada. Retorna false se não pôde apagar. */
    suspend fun deleteIfUnused(id: String): Boolean
}
