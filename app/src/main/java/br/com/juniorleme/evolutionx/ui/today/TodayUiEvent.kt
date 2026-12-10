package br.com.juniorleme.evolutionx.ui.today

sealed interface TodayUiEvent {
    data object CreateProgramClicked : TodayUiEvent
    data object StartFreeWorkoutClicked : TodayUiEvent
    data object StartWorkoutClicked : TodayUiEvent
    data object ContinueWorkoutClicked : TodayUiEvent
}
