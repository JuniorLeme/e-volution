package br.com.juniorleme.evolutionx.data.repository

import br.com.juniorleme.evolutionx.data.catalog.CatalogSeeder
import br.com.juniorleme.evolutionx.data.local.ExerciseDao
import br.com.juniorleme.evolutionx.data.local.ProgramDao
import br.com.juniorleme.evolutionx.data.local.SessionDao
import br.com.juniorleme.evolutionx.data.local.toDomain
import br.com.juniorleme.evolutionx.data.local.toEntity
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExerciseRepository @Inject constructor(
    private val dao: ExerciseDao,
    private val catalog: CatalogSeeder,
    private val programDao: ProgramDao,
    private val sessionDao: SessionDao,
) : ExerciseRepository {

    override fun observeAll(): Flow<List<Exercise>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observe(id: String): Flow<Exercise?> =
        dao.observe(id).map { it?.toDomain() }

    override suspend fun get(id: String): Exercise? = dao.get(id)?.toDomain()

    override suspend fun save(exercise: Exercise) = dao.upsert(exercise.toEntity())

    override suspend fun setArchived(id: String, archived: Boolean) =
        dao.setArchived(id, archived)

    override suspend fun restoreOriginal(id: String): Boolean {
        val original = catalog.original(id) ?: return false
        val archived = dao.get(id)?.archived ?: false
        dao.upsert(original.copy(archived = archived))
        return true
    }

    override suspend fun hasHistory(id: String): Boolean = sessionDao.countSetsForExercise(id) > 0

    override suspend fun deleteIfUnused(id: String): Boolean {
        if (hasHistory(id) || programDao.countUsages(id) > 0) return false
        dao.delete(id)
        return true
    }
}
