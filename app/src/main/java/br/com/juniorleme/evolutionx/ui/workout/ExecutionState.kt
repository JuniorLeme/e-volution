package br.com.juniorleme.evolutionx.ui.workout

import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.SetType

/** Linha da tabela de séries. [weight] e [reps] guardam o texto digitado. */
data class SetRowUi(
    val key: Long,
    val setId: Long?,
    val type: SetType,
    val weight: String,
    val reps: String,
    val confirmed: Boolean,
    val previous: String,
    val invalid: Boolean = false,
)

data class ExerciseUi(
    val sessionExerciseId: Long,
    val exerciseId: String,
    val name: String,
    val metric: MetricType,
    val repMin: Int,
    val repMax: Int,
    val restSeconds: Int,
    val rows: List<SetRowUi>,
    val suggestion: ProgressionUi? = null,
    val repsHint: RepsHint? = null,
)

enum class RepsHint { ADD_REP, TOP_REACHED }

/** Sugestão da progressão dupla calculada no domain; a UI só a apresenta. */
data class ProgressionUi(val previousLoadKg: Double, val newLoadKg: Double, val deltaKg: Double)

/** Descanso em andamento para exibição (painel e mini barra). */
data class RestUi(val remainingSeconds: Int, val totalSeconds: Int, val nextLabel: String?)

data class RecordBanner(val id: Long, val exerciseName: String, val types: Set<br.com.juniorleme.evolutionx.domain.progress.RecordType>)

data class ExecutionUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val title: String = "",
    val isFree: Boolean = false,
    val exercises: List<ExerciseUi> = emptyList(),
    val currentIndex: Int = 0,
    val setsDone: Int = 0,
    /** Gravação que falhou e pode ser repetida. */
    val saveFailedKey: Long? = null,
    val recordBanner: RecordBanner? = null,
) {
    val current: ExerciseUi? get() = exercises.getOrNull(currentIndex)
}

sealed interface ExecutionUiEvent {
    data class WeightChanged(val key: Long, val text: String) : ExecutionUiEvent
    data class RepsChanged(val key: Long, val text: String) : ExecutionUiEvent
    data class ToggleConfirm(val key: Long) : ExecutionUiEvent
    data class AddSet(val type: SetType) : ExecutionUiEvent
    data class SelectExercise(val index: Int) : ExecutionUiEvent
    /** Volta a carga das séries ainda não confirmadas para a da sessão anterior e esconde a sugestão. */
    data class RevertSuggestion(val sessionExerciseId: Long) : ExecutionUiEvent
    data object RetrySave : ExecutionUiEvent
    data object DismissSaveError : ExecutionUiEvent
    data object Retry : ExecutionUiEvent
}
