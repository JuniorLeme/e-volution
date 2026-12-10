package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface BodyWeightRepository {
    /** Do registro mais recente para o mais antigo. */
    fun observeEntries(): Flow<List<WeightEntry>>
    suspend fun add(date: LocalDate, weightKg: Double): Long
    suspend fun update(id: Long, date: LocalDate, weightKg: Double)
    suspend fun delete(id: Long)
}
