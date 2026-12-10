package br.com.juniorleme.evolutionx.ui.today

sealed interface TodayUiState {
    data object Loading : TodayUiState

    /** Sem programa nem sessão: primeiro acesso (UI-01). */
    data object Empty : TodayUiState
}
