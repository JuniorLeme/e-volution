package br.com.juniorleme.evolutionx.ui.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ExerciseDetailUiState {
    data object Loading : ExerciseDetailUiState
    data object NotFound : ExerciseDetailUiState
    data object Error : ExerciseDetailUiState
    data class Content(val exercise: Exercise) : ExerciseDetailUiState
}

sealed interface ExerciseDetailUiEvent {
    data object Archive : ExerciseDetailUiEvent
    data object Restore : ExerciseDetailUiEvent
    data object Delete : ExerciseDetailUiEvent
    data object RestoreOriginal : ExerciseDetailUiEvent
}

sealed interface ExerciseDetailEffect {
    data object Deleted : ExerciseDetailEffect
    data object DeleteBlocked : ExerciseDetailEffect
}

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ExerciseRepository,
) : ViewModel() {

    private val exerciseId: String = checkNotNull(savedStateHandle["exerciseId"])

    val uiState: StateFlow<ExerciseDetailUiState> = repository.observe(exerciseId)
        .map { it?.let { e -> ExerciseDetailUiState.Content(e) } ?: ExerciseDetailUiState.NotFound }
        .map { it as ExerciseDetailUiState }
        .catch { emit(ExerciseDetailUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseDetailUiState.Loading)

    private val effectChannel = Channel<ExerciseDetailEffect>(Channel.BUFFERED)
    val effects: Flow<ExerciseDetailEffect> = effectChannel.receiveAsFlow()

    fun onEvent(event: ExerciseDetailUiEvent) {
        viewModelScope.launch {
            when (event) {
                ExerciseDetailUiEvent.Archive -> repository.setArchived(exerciseId, true)
                ExerciseDetailUiEvent.Restore -> repository.setArchived(exerciseId, false)
                ExerciseDetailUiEvent.RestoreOriginal -> repository.restoreOriginal(exerciseId)
                ExerciseDetailUiEvent.Delete ->
                    if (repository.deleteIfUnused(exerciseId)) {
                        effectChannel.send(ExerciseDetailEffect.Deleted)
                    } else {
                        effectChannel.send(ExerciseDetailEffect.DeleteBlocked)
                    }
            }
        }
    }
}
