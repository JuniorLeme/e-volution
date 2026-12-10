package br.com.juniorleme.evolutionx.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.juniorleme.evolutionx.data.catalog.CatalogSeeder
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.data.local.toEntity
import br.com.juniorleme.evolutionx.data.repository.RoomExerciseRepository
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseRepositoryTest {
    private lateinit var db: EvolutionDatabase
    private lateinit var repo: RoomExerciseRepository

    private val supino = Exercise(
        "cat-supino", "Supino reto", MuscleGroup.CHEST,
        pattern = MovementPattern.HORIZONTAL_PUSH, family = "Supinos", fromCatalog = true,
    )

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, EvolutionDatabase::class.java).build()
        repo = RoomExerciseRepository(db.exerciseDao(), CatalogSeeder(context, db.exerciseDao()), db.programDao(), db.sessionDao())
    }

    @After fun tearDown() = db.close()

    @Test fun salvaELe() = runBlocking {
        repo.save(supino)
        assertEquals(supino, repo.get("cat-supino"))
    }

    @Test fun semearDeNovoNaoSobrescreveEdicao() = runBlocking {
        repo.save(supino.copy(name = "Meu supino"))
        db.exerciseDao().insertAllIgnoring(listOf(supino.toEntity()))
        assertEquals("Meu supino", repo.get("cat-supino")?.name)
        assertEquals(1, repo.observeAll().first().size)
    }

    @Test fun arquivarERestaurar() = runBlocking {
        repo.save(supino)
        repo.setArchived("cat-supino", true)
        assertTrue(repo.get("cat-supino")!!.archived)
        repo.setArchived("cat-supino", false)
        assertFalse(repo.get("cat-supino")!!.archived)
    }

    @Test fun apagaSemHistorico() = runBlocking {
        repo.save(supino)
        assertTrue(repo.deleteIfUnused("cat-supino"))
        assertNull(repo.get("cat-supino"))
    }
}
