package br.com.juniorleme.evolutionx.ui.program

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.program.ProgramTemplate
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import br.com.juniorleme.evolutionx.domain.repository.BlockRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ProgramsUiState {
    data object Loading : ProgramsUiState
    data object Error : ProgramsUiState
    data class Content(val programs: List<Program>) : ProgramsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgramsViewModel @Inject constructor(
    repository: ProgramRepository,
) : ViewModel() {
    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<ProgramsUiState> = attempt.flatMapLatest {
        repository.observePrograms()
            .map { ProgramsUiState.Content(it) as ProgramsUiState }
            .onStart { emit(ProgramsUiState.Loading) }
            .catch { emit(ProgramsUiState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgramsUiState.Loading)

    fun retry() = attempt.update { it + 1 }
}

@HiltViewModel
class NewProgramViewModel @Inject constructor(
    private val repository: ProgramRepository,
) : ViewModel() {
    private val created = Channel<Long>(Channel.BUFFERED)
    val createdProgram: Flow<Long> = created.receiveAsFlow()

    fun create(template: ProgramTemplate, name: String) {
        viewModelScope.launch { created.send(repository.createFromTemplate(template, name)) }
    }
}

sealed interface ProgramEditorUiState {
    data object Loading : ProgramEditorUiState
    data object NotFound : ProgramEditorUiState
    data class Content(val program: Program) : ProgramEditorUiState
}

@HiltViewModel
class ProgramEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProgramRepository,
    private val blocks: BlockRepository,
) : ViewModel() {
    private val programId: Long = checkNotNull(savedStateHandle["programId"])

    fun setLaps(laps: Int) = viewModelScope.launch { blocks.setLaps(programId, laps) }

    val uiState: StateFlow<ProgramEditorUiState> = repository.observeProgram(programId)
        .map { p -> if (p == null) ProgramEditorUiState.NotFound else ProgramEditorUiState.Content(p) as ProgramEditorUiState }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgramEditorUiState.Loading)

    private val deleted = Channel<Unit>(Channel.BUFFERED)
    val programDeleted: Flow<Unit> = deleted.receiveAsFlow()

    fun rename(name: String) = viewModelScope.launch { repository.renameProgram(programId, name) }
    fun activate() = viewModelScope.launch { repository.activate(programId) }
    fun addRoutine(name: String) = viewModelScope.launch { repository.addRoutine(programId, name) }
    fun deleteRoutine(id: Long) = viewModelScope.launch { repository.deleteRoutine(id) }
    fun deleteProgram() = viewModelScope.launch {
        repository.deleteProgram(programId)
        deleted.send(Unit)
    }
}

sealed interface RoutineEditorUiState {
    data object Loading : RoutineEditorUiState
    data object NotFound : RoutineEditorUiState
    data class Content(val routine: Routine) : RoutineEditorUiState
}

@HiltViewModel
class RoutineEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProgramRepository,
) : ViewModel() {
    private val routineId: Long = checkNotNull(savedStateHandle["routineId"])

    val uiState: StateFlow<RoutineEditorUiState> = repository.observeRoutine(routineId)
        .map { r -> if (r == null) RoutineEditorUiState.NotFound else RoutineEditorUiState.Content(r) as RoutineEditorUiState }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineEditorUiState.Loading)

    fun rename(name: String) = viewModelScope.launch { repository.renameRoutine(routineId, name) }
    fun remove(id: Long) = viewModelScope.launch { repository.removeExercise(id) }
    fun updateConfig(id: Long, config: RoutineExerciseConfig) =
        viewModelScope.launch { repository.updateConfig(id, config) }

    /** Move o item de [from] para [to] (alternativa acessível e arrastar e soltar). */
    fun move(from: Int, to: Int) {
        val current = (uiState.value as? RoutineEditorUiState.Content)?.routine?.exercises ?: return
        if (from !in current.indices || to !in current.indices || from == to) return
        val ids = current.map { it.id }.toMutableList()
        ids.add(to, ids.removeAt(from))
        viewModelScope.launch { repository.reorderExercises(routineId, ids) }
    }
}

@HiltViewModel
class ExercisePickerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val exerciseRepository: br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository,
    private val repository: ProgramRepository,
) : ViewModel() {
    private val routineId: Long = checkNotNull(savedStateHandle["routineId"])
    val exercises: Flow<List<Exercise>> = exerciseRepository.observeAll()

    fun pick(exercise: Exercise, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.addExercise(routineId, exercise)
            onDone()
        }
    }
}
