package br.com.juniorleme.evolutionx.ui

import androidx.lifecycle.SavedStateHandle
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SessionExercise
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.domain.model.SessionSummary
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.domain.rest.RestState
import br.com.juniorleme.evolutionx.domain.rest.RestTimerController
import br.com.juniorleme.evolutionx.ui.workout.ExecutionUiEvent
import br.com.juniorleme.evolutionx.ui.workout.ExecutionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExecutionViewModelTest {

    private class FakeSessions(val previous: List<LoggedSet> = emptyList()) : SessionRepository {
        var failSave = false
        val saved = mutableListOf<Triple<SetType, Double?, Int>>()
        val exercise = Exercise("e1", "Supino", MuscleGroup.CHEST, pattern = MovementPattern.HORIZONTAL_PUSH, family = "Supinos")
        private val session = Session(
            1, 1, 1, "A", false, 0L, null, SessionStatus.IN_PROGRESS,
            listOf(SessionExercise(10, 1, exercise, 0, 2, 0, 8, 12, 2.5, 120, emptyList())),
        )

        override fun observeInProgress(): Flow<Session?> = flowOf(session)
        override suspend fun startFromRoutine(routine: Routine) = 1L
        override suspend fun startFree() = 1L
        override suspend fun getSession(id: Long) = session
        override suspend fun addExercise(sessionId: Long, exercise: Exercise) = 11L
        override suspend fun lastPerformance(exerciseId: String, excludeSessionId: Long) = previous
        override suspend fun saveSet(sessionExerciseId: Long, exerciseId: String, setNumber: Int, type: SetType, weightKg: Double?, reps: Int): Long {
            if (failSave) error("falha de gravação")
            saved += Triple(type, weightKg, reps)
            return saved.size.toLong()
        }
        override suspend fun updateSet(setId: Long, weightKg: Double?, reps: Int) = Unit
        override suspend fun deleteSet(setId: Long) { saved.removeLastOrNull() }
        override suspend fun finish(sessionId: Long) = SessionSummary(0, 0, 0.0, 0, null, false)
        override suspend fun discard(sessionId: Long) = Unit
        override suspend fun editSet(setId: Long, weightKg: Double?, reps: Int, type: SetType) = Unit
        override fun observeHistory(): Flow<List<br.com.juniorleme.evolutionx.domain.history.SessionListItem>> = flowOf(emptyList())
        override fun observeSession(id: Long): Flow<Session?> = flowOf(session)
        override suspend fun deleteSession(sessionId: Long) = Unit
        override suspend fun closeStale(now: Long) = Unit
        override suspend fun getSummary(sessionId: Long): SessionSummary? = null
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeProgress(val prior: List<br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint> = emptyList()) :
        br.com.juniorleme.evolutionx.domain.repository.ProgressRepository {
        override fun observeAllWorkSets(): Flow<List<br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint>> = flowOf(prior)
        override suspend fun workSets(exerciseId: String) = prior
    }

    private class FakeRest : RestTimerController {
        val started = mutableListOf<Int>()
        override val state = MutableStateFlow<RestState?>(null)
        override fun start(seconds: Int, nextLabel: String?) { started += seconds }
        override fun adjust(deltaSeconds: Int) = Unit
        override fun skip() = Unit
        override fun finish() = Unit
    }

    private fun vm(repo: FakeSessions, rest: FakeRest = FakeRest()) =
        ExecutionViewModel(SavedStateHandle(mapOf("sessionId" to 1L)), repo, rest, FakeProgress())

    @Test fun descansoIniciaSoEmSerieDeTrabalhoComTempoDoExercicio() {
        val rest = FakeRest()
        val v = vm(FakeSessions(), rest)
        v.onEvent(ExecutionUiEvent.AddSet(SetType.WARMUP))
        val warmupKey = v.uiState.value.current!!.rows.first().key
        v.onEvent(ExecutionUiEvent.WeightChanged(warmupKey, "20"))
        v.onEvent(ExecutionUiEvent.ToggleConfirm(warmupKey))
        assertTrue(rest.started.isEmpty())
        val workKey = v.uiState.value.current!!.rows[1].key
        v.onEvent(ExecutionUiEvent.WeightChanged(workKey, "50"))
        v.onEvent(ExecutionUiEvent.ToggleConfirm(workKey))
        assertEquals(listOf(120), rest.started)
    }

    @Test fun carregaSeriesPlanejadasComRepsMinimas() {
        val v = vm(FakeSessions())
        val rows = v.uiState.value.current!!.rows
        assertEquals(2, rows.size)
        assertEquals("8", rows[0].reps)
        assertFalse(rows[0].confirmed)
    }

    @Test fun preenchePelaUltimaSessao() {
        val prev = listOf(LoggedSet(1, 1, "e1", 1, SetType.WORK, 60.0, 10, 0))
        val rows = vm(FakeSessions(prev)).uiState.value.current!!.rows
        assertEquals("60", rows[0].weight)
        assertEquals("10", rows[0].reps)
    }

    @Test fun confirmarGravaAntesDoFeedback() {
        val repo = FakeSessions()
        val v = vm(repo)
        val key = v.uiState.value.current!!.rows[0].key
        v.onEvent(ExecutionUiEvent.WeightChanged(key, "62,5"))
        v.onEvent(ExecutionUiEvent.ToggleConfirm(key))
        assertEquals(1, repo.saved.size)
        assertEquals(62.5, repo.saved[0].second!!, 0.0)
        assertTrue(v.uiState.value.current!!.rows[0].confirmed)
        assertEquals(1, v.uiState.value.setsDone)
    }

    @Test fun falhaNaGravacaoNaoMostraConfirmadaEPermiteTentarDeNovo() {
        val repo = FakeSessions().apply { failSave = true }
        val v = vm(repo)
        val key = v.uiState.value.current!!.rows[0].key
        v.onEvent(ExecutionUiEvent.WeightChanged(key, "50"))
        v.onEvent(ExecutionUiEvent.ToggleConfirm(key))
        assertFalse(v.uiState.value.current!!.rows[0].confirmed)
        assertEquals(key, v.uiState.value.saveFailedKey)
        repo.failSave = false
        v.onEvent(ExecutionUiEvent.RetrySave)
        assertTrue(v.uiState.value.current!!.rows[0].confirmed)
        assertNull(v.uiState.value.saveFailedKey)
    }

    @Test fun valorInvalidoNaoGrava() {
        val repo = FakeSessions()
        val v = vm(repo)
        val key = v.uiState.value.current!!.rows[0].key
        v.onEvent(ExecutionUiEvent.RepsChanged(key, ""))
        v.onEvent(ExecutionUiEvent.ToggleConfirm(key))
        assertTrue(repo.saved.isEmpty())
        assertTrue(v.uiState.value.current!!.rows[0].invalid)
        assertNotNull(v.uiState.value.current)
    }

    @Test fun adicionarSerieDeAquecimentoFicaAntesDasDeTrabalho() {
        val v = vm(FakeSessions())
        v.onEvent(ExecutionUiEvent.AddSet(SetType.WARMUP))
        assertEquals(SetType.WARMUP, v.uiState.value.current!!.rows.first().type)
        assertEquals(3, v.uiState.value.current!!.rows.size)
    }
}
