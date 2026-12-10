package br.com.juniorleme.evolutionx.ui.library

import br.com.juniorleme.evolutionx.domain.exercise.ExerciseFilter
import br.com.juniorleme.evolutionx.domain.model.Exercise

enum class LibrarySegment { EXERCISES, PROGRAMS, HISTORY }

sealed interface LibraryUiState {
    data object Loading : LibraryUiState
    data object Error : LibraryUiState
    data class Content(
        val filter: ExerciseFilter,
        val items: List<Exercise>,
        val families: List<String>,
        val hasAnyExercise: Boolean,
    ) : LibraryUiState
}

sealed interface LibraryUiEvent {
    data class QueryChanged(val query: String) : LibraryUiEvent
    data class FilterChanged(val filter: ExerciseFilter) : LibraryUiEvent
    data object ClearFilters : LibraryUiEvent
    data object Retry : LibraryUiEvent
}
