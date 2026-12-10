package br.com.juniorleme.evolutionx.ui.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseError
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseValidator
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseFormUiState(
    val isEditing: Boolean = false,
    val loading: Boolean = true,
    val name: String = "",
    val primaryMuscle: MuscleGroup? = null,
    val secondaryMuscles: Set<MuscleGroup> = emptySet(),
    val pattern: MovementPattern? = null,
    val family: String = "",
    val equipment: Equipment? = null,
    val metric: MetricType = MetricType.LOAD_REPS,
    val incrementText: String = "2.5",
    val notes: String = "",
    val families: List<String> = emptyList(),
    val errors: Set<ExerciseError> = emptySet(),
    val missingMuscle: Boolean = false,
    val missingPattern: Boolean = false,
    val missingFamily: Boolean = false,
)

sealed interface ExerciseFormUiEvent {
    data class NameChanged(val value: String) : ExerciseFormUiEvent
    data class MuscleChanged(val value: MuscleGroup?) : ExerciseFormUiEvent
    data class SecondaryToggled(val value: MuscleGroup) : ExerciseFormUiEvent
    data class PatternChanged(val value: MovementPattern?) : ExerciseFormUiEvent
    data class FamilyChanged(val value: String) : ExerciseFormUiEvent
    data class EquipmentChanged(val value: Equipment?) : ExerciseFormUiEvent
    data class MetricChanged(val value: MetricType) : ExerciseFormUiEvent
    data class IncrementChanged(val value: String) : ExerciseFormUiEvent
    data class NotesChanged(val value: String) : ExerciseFormUiEvent
    data object Save : ExerciseFormUiEvent
}

@HiltViewModel
class ExerciseFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ExerciseRepository,
) : ViewModel() {

    private val editingId: String? = savedStateHandle["exerciseId"]
    private var original: Exercise? = null

    private val _uiState = MutableStateFlow(ExerciseFormUiState(isEditing = editingId != null))
    val uiState: StateFlow<ExerciseFormUiState> = _uiState.asStateFlow()

    private val savedChannel = Channel<Unit>(Channel.BUFFERED)
    val saved: Flow<Unit> = savedChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            val all = repository.observeAll().first()
            val families = all.map { it.family }.distinct().sorted()
            val exercise = editingId?.let { repository.get(it) }
            original = exercise
            _uiState.update {
                if (exercise == null) {
                    it.copy(loading = false, families = families)
                } else {
                    it.copy(
                        loading = false,
                        families = families,
                        name = exercise.name,
                        primaryMuscle = exercise.primaryMuscle,
                        secondaryMuscles = exercise.secondaryMuscles,
                        pattern = exercise.pattern,
                        family = exercise.family,
                        equipment = exercise.equipment,
                        metric = exercise.metric,
                        incrementText = formatIncrement(exercise.defaultIncrementKg),
                        notes = exercise.notes,
                    )
                }
            }
        }
    }

    fun onEvent(event: ExerciseFormUiEvent) {
        when (event) {
            is ExerciseFormUiEvent.NameChanged -> _uiState.update { it.copy(name = event.value, errors = emptySet()) }
            is ExerciseFormUiEvent.MuscleChanged -> _uiState.update {
                it.copy(
                    primaryMuscle = event.value,
                    secondaryMuscles = it.secondaryMuscles - setOfNotNull(event.value),
                    missingMuscle = false,
                )
            }
            is ExerciseFormUiEvent.SecondaryToggled -> _uiState.update {
                val next = if (event.value in it.secondaryMuscles) {
                    it.secondaryMuscles - event.value
                } else {
                    it.secondaryMuscles + event.value
                }
                it.copy(secondaryMuscles = next - setOfNotNull(it.primaryMuscle))
            }
            is ExerciseFormUiEvent.PatternChanged -> _uiState.update { it.copy(pattern = event.value, missingPattern = false) }
            is ExerciseFormUiEvent.FamilyChanged -> _uiState.update { it.copy(family = event.value, missingFamily = false) }
            is ExerciseFormUiEvent.EquipmentChanged -> _uiState.update { it.copy(equipment = event.value) }
            is ExerciseFormUiEvent.MetricChanged -> _uiState.update { it.copy(metric = event.value, errors = emptySet()) }
            is ExerciseFormUiEvent.IncrementChanged -> _uiState.update { it.copy(incrementText = event.value, errors = emptySet()) }
            is ExerciseFormUiEvent.NotesChanged -> _uiState.update { it.copy(notes = event.value) }
            ExerciseFormUiEvent.Save -> save()
        }
    }

    private fun save() {
        val state = _uiState.value
        val muscle = state.primaryMuscle
        val pattern = state.pattern
        val family = state.family.trim()
        if (muscle == null || pattern == null || family.isEmpty()) {
            _uiState.update {
                it.copy(
                    missingMuscle = muscle == null,
                    missingPattern = pattern == null,
                    missingFamily = family.isEmpty(),
                )
            }
            // Ainda valida o nome para mostrar todos os erros de uma vez.
        }
        val increment = state.incrementText.replace(',', '.').toDoubleOrNull() ?: 0.0
        val base = original
        val candidate = Exercise(
            id = base?.id ?: "usr-${UUID.randomUUID()}",
            name = state.name,
            primaryMuscle = muscle ?: MuscleGroup.CHEST,
            secondaryMuscles = state.secondaryMuscles,
            pattern = pattern ?: MovementPattern.ISOLATION,
            family = family,
            equipment = state.equipment,
            metric = state.metric,
            defaultIncrementKg = if (state.metric == MetricType.REPS_ONLY) 0.0 else increment,
            notes = state.notes.trim(),
            archived = base?.archived ?: false,
            fromCatalog = base?.fromCatalog ?: false,
            difficulty = base?.difficulty ?: 0,
        )
        viewModelScope.launch {
            val others = repository.observeAll().first()
            val errors = ExerciseValidator.validate(candidate, others)
            _uiState.update { it.copy(errors = errors) }
            if (errors.isEmpty() && muscle != null && pattern != null && family.isNotEmpty()) {
                repository.save(candidate)
                savedChannel.send(Unit)
            }
        }
    }

    private fun formatIncrement(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}
