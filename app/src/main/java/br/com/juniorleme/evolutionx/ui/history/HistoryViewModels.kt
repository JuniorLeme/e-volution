package br.com.juniorleme.evolutionx.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.history.HistoryGrouping
import br.com.juniorleme.evolutionx.domain.history.MonthGroup
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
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

sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Error : HistoryUiState
    data class Content(val months: List<MonthGroup>) : HistoryUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(repository: SessionRepository) : ViewModel() {
    private val attempt = MutableStateFlow(0)

    val uiState: StateFlow<HistoryUiState> = attempt.flatMapLatest {
        repository.observeHistory()
            .map { HistoryUiState.Content(HistoryGrouping.groupByMonth(it, ZoneId.systemDefault())) as HistoryUiState }
            .onStart { emit(HistoryUiState.Loading) }
            .catch { emit(HistoryUiState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState.Loading)

    fun retry() = attempt.update { it + 1 }
}

sealed interface SessionDetailUiState {
    data object Loading : SessionDetailUiState
    data object NotFound : SessionDetailUiState
    data class Content(val session: Session) : SessionDetailUiState
}

@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: SessionRepository,
) : ViewModel() {
    private val sessionId: Long = checkNotNull(savedStateHandle["sessionId"])

    val uiState: StateFlow<SessionDetailUiState> = repository.observeSession(sessionId)
        .map { s -> if (s == null) SessionDetailUiState.NotFound else SessionDetailUiState.Content(s) as SessionDetailUiState }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionDetailUiState.Loading)

    private val deleted = Channel<Unit>(Channel.BUFFERED)
    val sessionDeleted: Flow<Unit> = deleted.receiveAsFlow()

    fun editSet(setId: Long, weightKg: Double?, reps: Int, type: SetType) {
        viewModelScope.launch { repository.editSet(setId, weightKg, reps, type) }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch { repository.deleteSet(setId) }
    }

    fun deleteSession() {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            deleted.send(Unit)
        }
    }
}
