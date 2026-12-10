package br.com.juniorleme.evolutionx.ui.today

sealed interface TodayUiState {
    data object Loading : TodayUiState

    /** Sem programa nem sessão: primeiro acesso (UI-01). */
    data object Empty : TodayUiState

    /** Programa ativo: próximo treino da fila (UI-13). */
    data class Ready(
        val programName: String,
        val routineName: String,
        val exerciseNames: List<String>,
        val estimatedMinutes: Int,
        /** Nomes das rotinas na ordem da fila, começando pela próxima. */
        val queue: List<String>,
    ) : TodayUiState

    /** Há uma sessão aberta para continuar. */
    data class InProgress(val sessionId: Long, val name: String) : TodayUiState
}
