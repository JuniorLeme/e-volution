package br.com.juniorleme.evolutionx.ui.workout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.ui.program.ExercisePickerContent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@HiltViewModel
class SessionExercisePickerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    exerciseRepository: ExerciseRepository,
    private val sessions: SessionRepository,
) : ViewModel() {
    private val sessionId: Long = checkNotNull(savedStateHandle["sessionId"])
    val exercises: Flow<List<Exercise>> = exerciseRepository.observeAll()

    fun pick(exercise: Exercise, onDone: () -> Unit) {
        viewModelScope.launch {
            sessions.addExercise(sessionId, exercise)
            onDone()
        }
    }
}

/** Adiciona exercício a uma sessão em andamento (treino livre ou extra). */
@Composable
fun SessionExercisePickerScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionExercisePickerViewModel = hiltViewModel(),
) {
    val all by viewModel.exercises.collectAsState(initial = emptyList())
    ExercisePickerContent(
        all = all,
        onPick = { viewModel.pick(it, onNavigateBack) },
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}
