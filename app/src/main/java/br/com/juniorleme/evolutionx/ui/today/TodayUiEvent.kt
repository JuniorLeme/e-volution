package br.com.juniorleme.evolutionx.ui.today

sealed interface TodayUiEvent {
    data object CreateProgramClicked : TodayUiEvent

    data object StartFreeWorkoutClicked : TodayUiEvent
}
