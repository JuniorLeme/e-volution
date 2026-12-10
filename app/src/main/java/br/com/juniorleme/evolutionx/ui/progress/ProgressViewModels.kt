package br.com.juniorleme.evolutionx.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.progress.ChartMetric
import br.com.juniorleme.evolutionx.domain.progress.ChartPeriod
import br.com.juniorleme.evolutionx.domain.progress.Evolution
import br.com.juniorleme.evolutionx.domain.progress.ProgressSeries
import br.com.juniorleme.evolutionx.domain.progress.PrDetector
import br.com.juniorleme.evolutionx.domain.progress.SessionProgress
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ChartPoint(val sessionId: Long, val atMillis: Long, val value: Double)

data class RecordCard(val value: Double, val atMillis: Long, val detail: String?)

sealed interface ExerciseProgressUiState {
    data object Loading : ExerciseProgressUiState
    data object Error : ExerciseProgressUiState

    /** Nenhum exercício com séries registradas. */
    data object NoHistory : ExerciseProgressUiState
    data class Content(
        val exercises: List<Exercise>,
        val selected: Exercise,
        val repsOnly: Boolean,
        val metric: ChartMetric,
        val period: ChartPeriod,
        val points: List<ChartPoint>,
        val current: Double?,
        val record: RecordCard?,
        val evolution: Evolution?,
    ) : ExerciseProgressUiState
}

@HiltViewModel
class ExerciseProgressViewModel @Inject constructor(
    exercises: ExerciseRepository,
    progress: ProgressRepository,
) : ViewModel() {
    private val selectedId = MutableStateFlow<String?>(null)
    private val metricChoice = MutableStateFlow<ChartMetric?>(null)
    private val period = MutableStateFlow(ChartPeriod.THREE_MONTHS)

    val uiState: StateFlow<ExerciseProgressUiState> = combine(
        exercises.observeAll(), progress.observeAllWorkSets(), selectedId, metricChoice, period,
    ) { all, points, selected, metricPick, per ->
        val withHistory = points.map { it.exerciseId }.toSet()
        val options = all.filter { it.id in withHistory }
        if (options.isEmpty()) return@combine ExerciseProgressUiState.NoHistory
        val exercise = options.firstOrNull { it.id == selected } ?: options.first()
        val mine = points.filter { it.exerciseId == exercise.id }
        val repsOnly = mine.firstOrNull()?.repsOnly == true
        val metric = when {
            repsOnly && metricPick in setOf(ChartMetric.MAX_REPS, ChartMetric.TOTAL_REPS) -> metricPick!!
            repsOnly -> ChartMetric.MAX_REPS
            metricPick in setOf(ChartMetric.MAX_LOAD, ChartMetric.ONE_RM) -> metricPick!!
            else -> ChartMetric.ONE_RM
        }
        val series = ProgressSeries.bySession(mine)
        val filtered = ProgressSeries.filter(series, per, System.currentTimeMillis())
        val chart = filtered.mapNotNull { s -> s.value(metric)?.let { ChartPoint(s.sessionId, s.startedAt, it) } }
        ExerciseProgressUiState.Content(
            exercises = options, selected = exercise, repsOnly = repsOnly, metric = metric, period = per,
            points = chart,
            current = series.lastOrNull { it.value(metric) != null }?.value(metric),
            record = recordOf(series, metric, mine),
            evolution = ProgressSeries.lastEvolution(series, metric),
        ) as ExerciseProgressUiState
    }.catch { emit(ExerciseProgressUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseProgressUiState.Loading)

    private fun recordOf(series: List<SessionProgress>, metric: ChartMetric, points: List<WorkSetPoint>): RecordCard? {
        val best = series.filter { it.value(metric) != null }.maxByOrNull { it.value(metric)!! } ?: return null
        val detail = when (metric) {
            ChartMetric.ONE_RM, ChartMetric.MAX_LOAD -> points
                .filter { it.sessionId == best.sessionId && it.weightKg != null }
                .maxByOrNull { it.weightKg!! }?.let { "${it.weightKg} × ${it.reps}" }
            else -> null
        }
        return RecordCard(best.value(metric)!!, best.startedAt, detail)
    }

    fun selectExercise(id: String) { selectedId.value = id }
    fun selectMetric(metric: ChartMetric) { metricChoice.value = metric }
    fun selectPeriod(p: ChartPeriod) = period.update { p }
}

data class ExerciseRecord(
    val exercise: Exercise,
    val bestOneRm: Double?,
    val bestLoad: Double?,
    val bestReps: Int?,
    val atMillis: Long,
)

sealed interface RecordsUiState {
    data object Loading : RecordsUiState
    data class Content(val records: List<ExerciseRecord>) : RecordsUiState
}

@HiltViewModel
class RecordsViewModel @Inject constructor(
    exercises: ExerciseRepository,
    progress: ProgressRepository,
) : ViewModel() {
    val uiState: StateFlow<RecordsUiState> = combine(exercises.observeAll(), progress.observeAllWorkSets()) { all, points ->
        val byExercise = points.groupBy { it.exerciseId }
        val list = all.mapNotNull { ex ->
            val mine = byExercise[ex.id] ?: return@mapNotNull null
            val series = ProgressSeries.bySession(mine)
            val best = if (mine.first().repsOnly) {
                series.maxByOrNull { it.maxReps }
            } else {
                series.filter { it.best1RmKg != null }.maxByOrNull { it.best1RmKg!! } ?: series.maxByOrNull { it.maxLoadKg ?: 0.0 }
            } ?: return@mapNotNull null
            ExerciseRecord(
                exercise = ex,
                bestOneRm = series.mapNotNull { it.best1RmKg }.maxOrNull(),
                bestLoad = series.mapNotNull { it.maxLoadKg }.maxOrNull(),
                bestReps = if (mine.first().repsOnly) series.maxOf { it.maxReps } else null,
                atMillis = best.startedAt,
            )
        }.sortedByDescending { it.atMillis }
        RecordsUiState.Content(list) as RecordsUiState
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState.Loading)
}
