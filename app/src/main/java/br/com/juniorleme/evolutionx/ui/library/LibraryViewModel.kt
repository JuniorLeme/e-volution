package br.com.juniorleme.evolutionx.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseFilter
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LibraryViewModel @Inject constructor(
    repository: ExerciseRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(ExerciseFilter())
    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<LibraryUiState> = attempt
        .flatMapLatest {
            combine(filter, repository.observeAll()) { f, all ->
                LibraryUiState.Content(
                    filter = f,
                    items = f.apply(all),
                    families = all.map { it.family }.distinct().sorted(),
                    hasAnyExercise = all.isNotEmpty(),
                ) as LibraryUiState
            }
                .onStart { emit(LibraryUiState.Loading) }
                .catch { emit(LibraryUiState.Error) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState.Loading)

    fun onEvent(event: LibraryUiEvent) {
        when (event) {
            is LibraryUiEvent.QueryChanged -> filter.update { it.copy(query = event.query) }
            is LibraryUiEvent.FilterChanged -> filter.value = event.filter
            LibraryUiEvent.ClearFilters -> filter.update { ExerciseFilter(status = it.status) }
            LibraryUiEvent.Retry -> attempt.update { it + 1 }
        }
    }
}
