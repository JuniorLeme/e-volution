package br.com.juniorleme.evolutionx.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.domain.goal.GoalState
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.goal.GoalWithStatus
import br.com.juniorleme.evolutionx.domain.progress.PrDetector
import br.com.juniorleme.evolutionx.domain.repository.GoalRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockState
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val programs: ProgramRepository,
    private val sessions: SessionRepository,
    progress: ProgressRepository,
    blocks: BlockRepository,
    goals: GoalRepository,
) : ViewModel() {

    /** Meta de frequência semanal ativa, para o indicador "Nesta semana 2/3". */
    val weeklyGoal: StateFlow<GoalWithStatus?> = goals.observeStatuses()
        .map { list -> list.firstOrNull { it.goal.type == GoalType.WEEKLY_FREQUENCY && it.status.state == GoalState.IN_PROGRESS } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)


    val block: StateFlow<BlockState?> = blocks.observeActiveBlock()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Recordes dos últimos 30 dias, derivados do histórico. */
    val recentRecords: StateFlow<Int> = progress.observeAllWorkSets()
        .map { PrDetector.recordsSince(it, System.currentTimeMillis() - 30L * 86_400_000L) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val uiState: StateFlow<TodayUiState> = combine(
        programs.observePrograms(),
        sessions.observeInProgress(),
    ) { list, inProgress ->
        val active = list.firstOrNull { it.active }
        when {
            inProgress != null -> TodayUiState.InProgress(inProgress.id, inProgress.name)
            active != null && active.routines.isNotEmpty() -> ready(active)
            else -> TodayUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState.Loading)

    private val openSession = Channel<Long>(Channel.BUFFERED)
    val sessionToOpen: Flow<Long> = openSession.receiveAsFlow()

    private fun ready(program: Program): TodayUiState {
        val routines = program.routines
        val start = program.nextRoutineIndex.coerceIn(0, routines.lastIndex)
        val next = routines[start]
        val minutes = next.exercises.sumOf { (it.workSets + it.warmupSets) * (it.restSeconds + SET_SECONDS) } / 60
        val queue = (routines.indices).map { routines[(start + it) % routines.size].name }
        return TodayUiState.Ready(program.name, next.name, next.exercises.map { it.exercise.name }, minutes, queue)
    }

    fun onEvent(event: TodayUiEvent) {
        viewModelScope.launch {
            when (event) {
                // Criar programa é navegação, tratada pela tela.
                TodayUiEvent.CreateProgramClicked -> Unit
                TodayUiEvent.StartFreeWorkoutClicked -> openSession.send(sessions.startFree())
                TodayUiEvent.StartWorkoutClicked -> {
                    val program = programs.getActiveProgram() ?: return@launch
                    val routine = program.nextRoutine ?: return@launch
                    openSession.send(sessions.startFromRoutine(routine))
                }
                TodayUiEvent.ContinueWorkoutClicked -> {
                    (uiState.value as? TodayUiState.InProgress)?.let { openSession.send(it.sessionId) }
                }
            }
        }
    }

    private companion object {
        const val SET_SECONDS = 40
    }
}
