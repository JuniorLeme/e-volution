package br.com.juniorleme.evolutionx.ui.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SessionExercise
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.progress.PrDetector
import br.com.juniorleme.evolutionx.domain.progression.DoubleProgression
import br.com.juniorleme.evolutionx.domain.progression.ProgressionResult
import br.com.juniorleme.evolutionx.domain.progression.RepsProgression
import br.com.juniorleme.evolutionx.domain.progression.RepsProgressionResult
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.domain.rest.RestTimerController
import br.com.juniorleme.evolutionx.domain.session.SessionRules
import br.com.juniorleme.evolutionx.domain.session.SetPrefill
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ExecutionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: SessionRepository,
    private val restTimer: RestTimerController,
    private val progress: ProgressRepository,
) : ViewModel() {

    private val sessionId: Long = checkNotNull(savedStateHandle["sessionId"])
    private var nextKey = 1L
    private var startedAt = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(ExecutionUiState())
    val uiState: StateFlow<ExecutionUiState> = _uiState.asStateFlow()

    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis: StateFlow<Long> = _elapsedMillis.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val rest: StateFlow<RestUi?> = restTimer.state.flatMapLatest { state ->
        if (state == null) {
            flowOf<RestUi?>(null)
        } else {
            flow<RestUi?> {
                while (true) {
                    val remaining = state.timer.remainingMillis(System.currentTimeMillis())
                    emit(RestUi(((remaining + 999) / 1000).toInt(), (state.timer.totalMillis / 1000).toInt(), state.nextLabel))
                    if (remaining <= 0) break
                    delay(250)
                }
                emit(null)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private companion object {
        const val BANNER_MILLIS = 5_000L
    }

    fun adjustRest(deltaSeconds: Int) = restTimer.adjust(deltaSeconds)
    fun skipRest() = restTimer.skip()

    private val finished = Channel<Long>(Channel.BUFFERED)
    val finishedSession: Flow<Long> = finished.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            while (true) {
                _elapsedMillis.value = System.currentTimeMillis() - startedAt
                delay(1_000)
            }
        }
    }

    private fun load() {
        _uiState.update { it.copy(loading = true, error = false) }
        viewModelScope.launch {
            runCatching {
                val session = repository.getSession(sessionId) ?: error("sessão não encontrada")
                startedAt = session.startedAt
                session to session.exercises.map { buildExerciseUi(it) }
            }.onSuccess { (session, exercises) ->
                _uiState.update {
                    it.copy(
                        loading = false, title = session.name, isFree = session.isFree,
                        exercises = exercises, setsDone = countDone(exercises),
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(loading = false, error = true) }
            }
        }
    }

    private suspend fun buildExerciseUi(se: SessionExercise): ExerciseUi {
        val previous = repository.lastPerformance(se.exercise.id, sessionId)
        val persisted = se.sets.sortedBy { it.setNumber }
        val rows = mutableListOf<SetRowUi>()
        persisted.forEach { rows += persistedRow(it, se.exercise.metric) }
        // Séries planejadas ainda não confirmadas viram linhas pré-preenchidas.
        val progression = if (se.exercise.metric == MetricType.LOAD_REPS) {
            DoubleProgression.suggest(previous, se.plannedWorkSets, se.repMax, se.incrementKg)
        } else {
            ProgressionResult.NoHistory
        }
        val increase = progression as? ProgressionResult.Increase
        val repsProgression = if (se.exercise.metric == MetricType.REPS_ONLY) {
            RepsProgression.suggest(previous, se.plannedWorkSets, se.repMin, se.repMax)
        } else {
            RepsProgressionResult.NoHistory
        }
        val baseDrafts = SetPrefill.drafts(se.plannedWarmupSets, se.plannedWorkSets, se.repMin, se.exercise.metric, previous)
        var workIndex = 0
        val drafts = baseDrafts.map { d ->
            when {
                d.type != SetType.WORK -> d
                increase != null -> d.copy(weightKg = increase.newLoadKg)
                repsProgression is RepsProgressionResult.AddRep ->
                    d.copy(reps = repsProgression.targetReps.getOrElse(workIndex++) { d.reps })
                else -> d
            }
        }
        val doneWarmups = persisted.count { it.type == SetType.WARMUP }
        val doneWork = persisted.count { it.type == SetType.WORK }
        val remainingWarmups = drafts.filter { it.type == SetType.WARMUP }.drop(doneWarmups)
        val remainingWork = drafts.filter { it.type == SetType.WORK }.drop(doneWork)
        (remainingWarmups + remainingWork).forEach { d ->
            rows += SetRowUi(
                key = nextKey++, setId = null, type = d.type,
                weight = formatWeight(d.weightKg), reps = d.reps.toString(), confirmed = false,
                previous = previousLabel(previous, d.type, rows.count { it.type == d.type }, se.exercise.metric),
            )
        }
        return ExerciseUi(
            sessionExerciseId = se.id, exerciseId = se.exercise.id, name = se.exercise.name,
            metric = se.exercise.metric, repMin = se.repMin, repMax = se.repMax, restSeconds = se.restSeconds,
            rows = rows.sortedWith(compareBy({ if (it.type == SetType.WARMUP) 0 else 1 })),
            // Só sugere antes de registrar a primeira série de trabalho.
            suggestion = increase?.takeIf { doneWork == 0 }
                ?.let { ProgressionUi(it.previousLoadKg, it.newLoadKg, it.deltaKg) },
            repsHint = if (doneWork == 0) {
                when (repsProgression) {
                    is RepsProgressionResult.AddRep -> RepsHint.ADD_REP
                    RepsProgressionResult.TopReached -> RepsHint.TOP_REACHED
                    RepsProgressionResult.NoHistory -> null
                }
            } else {
                null
            },
        )
    }

    private fun persistedRow(set: LoggedSet, metric: MetricType) = SetRowUi(
        key = nextKey++, setId = set.id, type = set.type,
        weight = if (metric == MetricType.LOAD_REPS) formatWeight(set.weightKg) else "",
        reps = set.reps.toString(), confirmed = true, previous = "",
    )

    private fun previousLabel(previous: List<LoggedSet>, type: SetType, indexInType: Int, metric: MetricType): String {
        val list = previous.filter { it.type == type }.sortedBy { it.setNumber }
        val p = list.getOrNull(indexInType) ?: return "—"
        return if (metric == MetricType.LOAD_REPS) "${formatWeight(p.weightKg)} × ${p.reps}" else "${p.reps}"
    }

    fun onEvent(event: ExecutionUiEvent) {
        when (event) {
            is ExecutionUiEvent.WeightChanged -> editRow(event.key) { it.copy(weight = event.text, invalid = false) }
            is ExecutionUiEvent.RepsChanged -> editRow(event.key) { it.copy(reps = event.text, invalid = false) }
            is ExecutionUiEvent.ToggleConfirm -> toggleConfirm(event.key)
            is ExecutionUiEvent.AddSet -> addSet(event.type)
            is ExecutionUiEvent.SelectExercise -> _uiState.update {
                it.copy(currentIndex = event.index.coerceIn(0, (it.exercises.size - 1).coerceAtLeast(0)))
            }
            is ExecutionUiEvent.RevertSuggestion -> revertSuggestion(event.sessionExerciseId)
            ExecutionUiEvent.RetrySave -> _uiState.value.saveFailedKey?.let { toggleConfirm(it) }
            ExecutionUiEvent.DismissSaveError -> _uiState.update { it.copy(saveFailedKey = null) }
            ExecutionUiEvent.Retry -> load()
        }
    }

    private fun revertSuggestion(sessionExerciseId: Long) {
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.map { ex ->
                    val s = ex.suggestion
                    if (ex.sessionExerciseId != sessionExerciseId || s == null) {
                        ex
                    } else {
                        ex.copy(
                            suggestion = null,
                            rows = ex.rows.map { r ->
                                if (r.type == SetType.WORK && !r.confirmed) r.copy(weight = formatWeight(s.previousLoadKg)) else r
                            },
                        )
                    }
                },
            )
        }
    }

    private fun editRow(key: Long, transform: (SetRowUi) -> SetRowUi) {
        var updated: SetRowUi? = null
        var metric = MetricType.LOAD_REPS
        _uiState.update { state ->
            state.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.rows.none { it.key == key }) {
                        ex
                    } else {
                        metric = ex.metric
                        ex.copy(rows = ex.rows.map { if (it.key == key) transform(it).also { r -> updated = r } else it })
                    }
                },
            )
        }
        // Edição depois de confirmar: grava a alteração na hora, se os valores forem válidos.
        val row = updated ?: return
        val setId = row.setId ?: return
        val parsed = parse(row, metric) ?: return
        viewModelScope.launch { runCatching { repository.updateSet(setId, parsed.first, parsed.second) } }
    }

    private fun parse(row: SetRowUi, metric: MetricType): Pair<Double?, Int>? {
        val reps = row.reps.trim().toIntOrNull()?.takeIf { it >= 1 } ?: return null
        if (metric == MetricType.REPS_ONLY) return null to reps
        val weight = row.weight.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 } ?: return null
        return weight to reps
    }

    private fun toggleConfirm(key: Long) {
        val state = _uiState.value
        val exercise = state.exercises.firstOrNull { ex -> ex.rows.any { it.key == key } } ?: return
        val row = exercise.rows.first { it.key == key }
        viewModelScope.launch {
            if (row.confirmed) {
                val id = row.setId ?: return@launch
                runCatching { repository.deleteSet(id) }
                    .onSuccess { mutateRow(key) { it.copy(confirmed = false, setId = null) } }
                    .onFailure { _uiState.update { s -> s.copy(saveFailedKey = key) } }
                return@launch
            }
            val parsed = parse(row, exercise.metric)
            if (parsed == null) {
                mutateRow(key) { it.copy(invalid = true) }
                return@launch
            }
            val setNumber = exercise.rows.indexOfFirst { it.key == key } + 1
            runCatching {
                repository.saveSet(exercise.sessionExerciseId, exercise.exerciseId, setNumber, row.type, parsed.first, parsed.second)
            }.onSuccess { id ->
                // O feedback só aparece depois que a gravação deu certo.
                mutateRow(key) { it.copy(confirmed = true, setId = id, invalid = false) }
                _uiState.update { s -> s.copy(saveFailedKey = null) }
                // O descanso só começa em série de trabalho (não no aquecimento) e reinicia a cada nova série.
                if (row.type == SetType.WORK) {
                    restTimer.start(exercise.restSeconds, nextLabel(key, exercise.metric))
                    detectRecord(exercise, id, setNumber, parsed.first, parsed.second)
                }
            }.onFailure {
                _uiState.update { s -> s.copy(saveFailedKey = key) }
            }
        }
    }

    /** Recorde detectado automaticamente; o banner não bloqueia o treino e some sozinho. */
    private fun detectRecord(exercise: ExerciseUi, setId: Long, setNumber: Int, weight: Double?, reps: Int) {
        viewModelScope.launch {
            runCatching {
                val all = progress.workSets(exercise.exerciseId)
                val prior = all.filter { it.setId != setId }
                val current = all.firstOrNull { it.setId == setId }
                    ?: WorkSetPoint(setId, exercise.exerciseId, sessionId, startedAt, setNumber, weight, reps, exercise.metric == MetricType.REPS_ONLY)
                PrDetector.check(prior, current)
            }.onSuccess { types ->
                if (types.isNotEmpty()) {
                    val banner = RecordBanner(nextKey++, exercise.name, types)
                    _uiState.update { it.copy(recordBanner = banner) }
                    delay(BANNER_MILLIS)
                    _uiState.update { s -> if (s.recordBanner?.id == banner.id) s.copy(recordBanner = null) else s }
                }
            }
        }
    }

    private fun nextLabel(afterKey: Long, metric: MetricType): String? {
        val rows = _uiState.value.exercises.firstOrNull { ex -> ex.rows.any { it.key == afterKey } }?.rows ?: return null
        val next = rows.dropWhile { it.key != afterKey }.drop(1).firstOrNull { !it.confirmed } ?: return null
        return if (metric == MetricType.LOAD_REPS && next.weight.isNotBlank()) "${next.weight} kg × ${next.reps}" else "${next.reps} reps"
    }

    private fun mutateRow(key: Long, transform: (SetRowUi) -> SetRowUi) {
        _uiState.update { state ->
            val exercises = state.exercises.map { ex ->
                ex.copy(rows = ex.rows.map { if (it.key == key) transform(it) else it })
            }
            state.copy(exercises = exercises, setsDone = countDone(exercises))
        }
    }

    private fun addSet(type: SetType) {
        _uiState.update { state ->
            val ex = state.current ?: return@update state
            val last = ex.rows.lastOrNull { it.type == type } ?: ex.rows.lastOrNull()
            val row = SetRowUi(
                key = nextKey++, setId = null, type = type,
                weight = last?.weight.orEmpty(), reps = last?.reps ?: ex.repMin.toString(),
                confirmed = false, previous = "—",
            )
            val rows = if (type == SetType.WARMUP) {
                val firstWork = ex.rows.indexOfFirst { it.type == SetType.WORK }.let { if (it < 0) ex.rows.size else it }
                ex.rows.toMutableList().apply { add(firstWork, row) }
            } else {
                ex.rows + row
            }
            state.copy(exercises = state.exercises.map { if (it === ex) ex.copy(rows = rows) else it })
        }
    }

    fun addExercise(exercise: Exercise) {
        viewModelScope.launch {
            runCatching { repository.addExercise(sessionId, exercise) }.onSuccess {
                val session: Session? = repository.getSession(sessionId)
                val last = session?.exercises?.lastOrNull() ?: return@onSuccess
                val ui = buildExerciseUi(last)
                _uiState.update { it.copy(exercises = it.exercises + ui, currentIndex = it.exercises.size) }
            }
        }
    }

    /** Análise do que seria preservado se o treino terminasse agora. */
    fun analysis(): SessionRules.FinishAnalysis {
        val exercises = _uiState.value.exercises
        return SessionRules.analyze(
            workSetsPerExercise = exercises.map { ex -> ex.rows.count { it.confirmed && it.type == SetType.WORK } },
            warmupSets = exercises.sumOf { ex -> ex.rows.count { it.confirmed && it.type == SetType.WARMUP } },
        )
    }

    fun discard(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.discard(sessionId) }.onSuccess { onDone() }
        }
    }

    fun finish() {
        viewModelScope.launch {
            runCatching { repository.finish(sessionId) }
                .onSuccess { finished.send(sessionId) }
                .onFailure { _uiState.update { s -> s.copy(error = true) } }
        }
    }

    private fun countDone(exercises: List<ExerciseUi>) =
        exercises.sumOf { ex -> ex.rows.count { it.confirmed && it.type == SetType.WORK } }

    private fun formatWeight(value: Double?): String = when {
        value == null -> ""
        value % 1.0 == 0.0 -> value.toInt().toString()
        else -> String.format(Locale("pt", "BR"), "%.1f", value)
    }
}
