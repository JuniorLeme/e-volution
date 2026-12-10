package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.model.RoutineExercise
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.SecondaryActionButton
import br.com.juniorleme.evolutionx.ui.library.formatKg
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Editor de rotina: nome, ordem dos exercícios e configuração individual (UI-10, UI-12). */
@Composable
fun RoutineEditorScreen(
    onNavigateBack: () -> Unit,
    onAddExercise: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoutineEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.routine_editor_title), onNavigateBack = onNavigateBack)
        when (val s = state) {
            RoutineEditorUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            RoutineEditorUiState.NotFound -> EmptyState(title = stringResource(R.string.exercise_not_found), description = "")
            is RoutineEditorUiState.Content -> RoutineContent(s.routine, viewModel, onAddExercise)
        }
    }
}

@Composable
private fun RoutineContent(
    routine: Routine,
    viewModel: RoutineEditorViewModel,
    onAddExercise: (Long) -> Unit,
) {
    var name by remember(routine.id) { mutableStateOf(routine.name) }
    var configuring by remember { mutableStateOf<RoutineExercise?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; if (it.isNotBlank()) viewModel.rename(it) },
            label = { Text(stringResource(R.string.routine_name)) },
            singleLine = true,
            shape = EvolutionShapes.Field,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.routine_exercises), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.routine_exercises_count, routine.exercises.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (routine.exercises.isEmpty()) {
            Text(
                text = stringResource(R.string.routine_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        routine.exercises.forEachIndexed { index, item ->
            key(item.id) {
                ExerciseRow(
                    item = item,
                    index = index,
                    lastIndex = routine.exercises.lastIndex,
                    onMove = viewModel::move,
                    onConfigure = { configuring = item },
                    onRemove = { viewModel.remove(item.id) },
                )
            }
        }
        SecondaryActionButton(
            text = stringResource(R.string.routine_add_exercise),
            onClick = { onAddExercise(routine.id) },
            modifier = Modifier.fillMaxWidth(),
        )
    }

    configuring?.let { item ->
        RoutineExerciseConfigSheet(
            item = item,
            onSave = { viewModel.updateConfig(item.id, it); configuring = null },
            onDismiss = { configuring = null },
        )
    }
}

@Composable
private fun ExerciseRow(
    item: RoutineExercise,
    index: Int,
    lastIndex: Int,
    onMove: (Int, Int) -> Unit,
    onConfigure: () -> Unit,
    onRemove: () -> Unit,
) {
    val currentIndex by rememberUpdatedState(index)
    val currentLast by rememberUpdatedState(lastIndex)
    val stepPx = with(LocalDensity.current) { 56.dp.toPx() }
    var menu by remember { mutableStateOf(false) }
    val summary = if (item.exercise.metric == MetricType.LOAD_REPS) {
        stringResource(
            R.string.routine_exercise_summary_load,
            item.workSets, item.repMin, item.repMax, formatKg(item.incrementKg), item.restSeconds,
        )
    } else {
        stringResource(R.string.routine_exercise_summary_reps, item.workSets, item.repMin, item.repMax, item.restSeconds)
    }
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.DragHandle,
                contentDescription = stringResource(R.string.routine_drag_handle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(48.dp)
                    .padding(12.dp)
                    .pointerInput(item.id) {
                        var accumulated = 0f
                        detectDragGestures(
                            onDragEnd = { accumulated = 0f },
                            onDragCancel = { accumulated = 0f },
                        ) { change, drag ->
                            change.consume()
                            accumulated += drag.y
                            if (accumulated > stepPx && currentIndex < currentLast) {
                                onMove(currentIndex, currentIndex + 1)
                                accumulated = 0f
                            } else if (accumulated < -stepPx && currentIndex > 0) {
                                onMove(currentIndex, currentIndex - 1)
                                accumulated = 0f
                            }
                        }
                    },
            )
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(item.exercise.name, style = MaterialTheme.typography.titleMedium)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onMove(index, index - 1) }, enabled = index > 0) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = stringResource(R.string.routine_move_up))
            }
            IconButton(onClick = { onMove(index, index + 1) }, enabled = index < lastIndex) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.routine_move_down))
            }
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.cd_more_options))
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.routine_configure)) },
                        onClick = { menu = false; onConfigure() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.routine_remove)) },
                        onClick = { menu = false; onRemove() },
                    )
                }
            }
        }
    }
}
