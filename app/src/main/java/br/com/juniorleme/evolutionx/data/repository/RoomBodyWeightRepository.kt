package br.com.juniorleme.evolutionx.data.repository

import br.com.juniorleme.evolutionx.data.local.BodyWeightDao
import br.com.juniorleme.evolutionx.data.local.BodyWeightEntity
import br.com.juniorleme.evolutionx.domain.repository.BodyWeightRepository
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomBodyWeightRepository @Inject constructor(private val dao: BodyWeightDao) : BodyWeightRepository {
    override fun observeEntries(): Flow<List<WeightEntry>> = dao.observeAll().map { list ->
        list.map { WeightEntry(it.id, LocalDate.ofEpochDay(it.epochDay), it.weightKg) }
    }

    override suspend fun add(date: LocalDate, weightKg: Double): Long =
        dao.insert(BodyWeightEntity(epochDay = date.toEpochDay(), weightKg = weightKg, createdAt = System.currentTimeMillis()))

    override suspend fun update(id: Long, date: LocalDate, weightKg: Double) {
        val current = dao.get(id) ?: return
        dao.update(current.copy(epochDay = date.toEpochDay(), weightKg = weightKg))
    }

    override suspend fun delete(id: Long) = dao.delete(id)
}
