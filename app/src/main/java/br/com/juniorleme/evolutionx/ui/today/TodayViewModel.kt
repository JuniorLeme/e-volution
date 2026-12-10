package br.com.juniorleme.evolutionx.ui.today

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class TodayViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<TodayUiState>(TodayUiState.Empty)
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    fun onEvent(event: TodayUiEvent) {
        when (event) {
            // Ligados aos tickets 04 (criar programa) e 05 (treino livre).
            TodayUiEvent.CreateProgramClicked -> Unit
            TodayUiEvent.StartFreeWorkoutClicked -> Unit
        }
    }
}
