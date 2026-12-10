package br.com.juniorleme.evolutionx.ui.goals

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.domain.goal.GoalError
import br.com.juniorleme.evolutionx.domain.goal.GoalState
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.goal.GoalValidator
import br.com.juniorleme.evolutionx.domain.goal.GoalWithStatus
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.repository.BodyWeightRepository
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import br.com.juniorleme.evolutionx.domain.repository.GoalRepository
import br.com.juniorleme.evolutionx.domain.weight.BodyWeight
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GoalTab { ACTIVE, DONE, ARCHIVED }

data class GoalsUiState(
    val loading: Boolean = true,
    val tab: GoalTab = GoalTab.ACTIVE,
    val goals: List<GoalWithStatus> = emptyList(),
    /** Até 3 metas em andamento com prazo, da mais próxima à mais distante. */
    val nearest: List<GoalWithStatus> = emptyList(),
    val exerciseNames: Map<String, String> = emptyMap(),
    val totalCount: Int = 0,
)

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val repository: GoalRepository,
    exercises: ExerciseRepository,
) : ViewModel() {
    private val tab = MutableStateFlow(GoalTab.ACTIVE)

    val uiState: StateFlow<GoalsUiState> = kotlinx.coroutines.flow.combine(
        repository.observeStatuses(), exercises.observeAll(), tab,
    ) { all, exerciseList, selected ->
        val visible = all.filter {
            when (selected) {
                GoalTab.ACTIVE -> it.status.state == GoalState.IN_PROGRESS || it.status.state == GoalState.MISSED
                GoalTab.DONE -> it.status.state == GoalState.ACHIEVED
                GoalTab.ARCHIVED -> it.status.state == GoalState.ARCHIVED
            }
        }
        GoalsUiState(
            loading = false,
            tab = selected,
            goals = visible,
            nearest = all.filter { it.status.state == GoalState.IN_PROGRESS && it.goal.deadline != null }
                .sortedBy { it.goal.deadline }.take(3),
            exerciseNames = exerciseList.associate { it.id to it.name },
            totalCount = all.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    fun selectTab(t: GoalTab) { tab.value = t }
    fun extend(id: Long, date: LocalDate) { viewModelScope.launch { repository.extendDeadline(id, date) } }
    fun archive(id: Long) { viewModelScope.launch { repository.setArchived(id, true) } }
    fun restore(id: Long) { viewModelScope.launch { repository.setArchived(id, false) } }
    fun delete(id: Long) { viewModelScope.launch { repository.delete(id) } }
}

data class GoalFormUiState(
    val type: GoalType,
    val name: String = "",
    val exerciseId: String? = null,
    val load: String = "",
    val reps: String = "",
    val weekly: String = "3",
    val targetWeight: String = "",
    val currentWeight: String = "",
    val deadline: LocalDate? = null,
    val exercises: List<Exercise> = emptyList(),
    val errors: Set<GoalError> = emptySet(),
    val showErrors: Boolean = false,
)

@HiltViewModel
class GoalFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: GoalRepository,
    exercises: ExerciseRepository,
    private val weights: BodyWeightRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(
        GoalFormUiState(type = GoalType.valueOf(checkNotNull(savedStateHandle["type"]))),
    )
    val uiState: StateFlow<GoalFormUiState> = _state

    private val saved = Channel<Unit>(Channel.BUFFERED)
    val savedEvents: Flow<Unit> = saved.receiveAsFlow()

    init {
        viewModelScope.launch {
            val list = exercises.observeAll().first().filter { !it.archived && it.metric == MetricType.LOAD_REPS }.sortedBy { it.name }
            val latest = BodyWeight.current(weights.observeEntries().first())
            _state.update { it.copy(exercises = list, currentWeight = latest?.let { w -> w.weightKg.toString().replace('.', ',') } ?: it.currentWeight) }
        }
    }

    fun update(transform: (GoalFormUiState) -> GoalFormUiState) = _state.update(transform)

    fun save() {
        val s = _state.value
        val today = LocalDate.now()
        val goal = Goal(
            id = 0, type = s.type, name = s.name.trim(),
            exerciseId = s.exerciseId,
            targetLoadKg = if (s.type == GoalType.LOAD_REPS) BodyWeight.parseDecimal(s.load) else null,
            targetReps = if (s.type == GoalType.LOAD_REPS) s.reps.trim().toIntOrNull() else null,
            weeklyTarget = if (s.type == GoalType.WEEKLY_FREQUENCY) s.weekly.trim().toIntOrNull() else null,
            targetWeightKg = if (s.type == GoalType.BODY_WEIGHT) BodyWeight.parseDecimal(s.targetWeight) else null,
            startWeightKg = if (s.type == GoalType.BODY_WEIGHT) BodyWeight.parseDecimal(s.currentWeight) else null,
            deadline = if (s.type == GoalType.WEEKLY_FREQUENCY) null else s.deadline,
            createdOn = today,
        )
        val errors = GoalValidator.validate(goal, today)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors, showErrors = true) }
            return
        }
        viewModelScope.launch {
            repository.create(goal)
            saved.send(Unit)
        }
    }
}
