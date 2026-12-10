package br.com.juniorleme.evolutionx.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.ui.components.ConfirmActionDialog
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ErrorState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.SecondaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Execução do treino em tela cheia (UI-14, UI-15). */
@Composable
fun ExecutionScreen(
    onLeave: () -> Unit,
    onAddExercise: (Long) -> Unit,
    onFinished: (Long) -> Unit,
    sessionId: Long,
    modifier: Modifier = Modifier,
    viewModel: ExecutionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val elapsed by viewModel.elapsedMillis.collectAsStateWithLifecycle()
    val rest by viewModel.rest.collectAsStateWithLifecycle()
    var confirmFinish by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { viewModel.finishedSession.collect { onFinished(it) } }

    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = state.title.ifBlank { stringResource(R.string.workout_free_title) },
            onNavigateBack = onLeave,
            actions = {
                Column(modifier = Modifier.padding(end = 12.dp), horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.workout_elapsed, formatElapsed(elapsed)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        stringResource(R.string.workout_sets_done, state.setsDone),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
        state.recordBanner?.let { PersonalRecordBanner(it) }
        when {
            state.loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            state.error -> ErrorState(onRetry = { viewModel.onEvent(ExecutionUiEvent.Retry) })
            else -> {
                if (state.saveFailedKey != null) {
                    SaveErrorBar(
                        onRetry = { viewModel.onEvent(ExecutionUiEvent.RetrySave) },
                        onDismiss = { viewModel.onEvent(ExecutionUiEvent.DismissSaveError) },
                    )
                }
                val current = state.current
                if (current == null) {
                    EmptyState(
                        title = stringResource(R.string.workout_free_empty_title),
                        description = stringResource(R.string.workout_free_empty_description),
                    ) {
                        PrimaryActionButton(
                            text = stringResource(R.string.workout_add_exercise),
                            onClick = { onAddExercise(sessionId) },
                        )
                    }
                } else {
                    ExerciseContent(
                        state = state,
                        current = current,
                        modifier = Modifier.weight(1f),
                        onEvent = viewModel::onEvent,
                        onAddExercise = { onAddExercise(sessionId) },
                    )
                }
                NotificationPermissionBanner()
                rest?.let { RestPanel(it, onAdjust = viewModel::adjustRest, onSkip = viewModel::skipRest) }
                BottomActions(
                    state = state,
                    onEvent = viewModel::onEvent,
                    onFinish = { confirmFinish = true },
                )
            }
        }
    }
    if (confirmFinish) {
        val analysis = remember { viewModel.analysis() }
        when {
            analysis.shouldDiscard -> ConfirmActionDialog(
                title = stringResource(R.string.workout_discard_title),
                message = stringResource(R.string.workout_discard_message),
                confirmLabel = stringResource(R.string.workout_discard_confirm),
                onConfirm = { confirmFinish = false; viewModel.discard(onLeave) },
                onDismiss = { confirmFinish = false },
                destructive = true,
            )
            analysis.isPartial -> ConfirmActionDialog(
                title = stringResource(R.string.workout_partial_title),
                message = stringResource(
                    R.string.workout_partial_message,
                    analysis.completedExercises, analysis.plannedExercises,
                    analysis.preservedSets, analysis.skippedExercises,
                ),
                confirmLabel = stringResource(R.string.workout_partial_confirm),
                dismissLabel = stringResource(R.string.workout_partial_continue),
                onConfirm = { confirmFinish = false; viewModel.finish() },
                onDismiss = { confirmFinish = false },
            )
            else -> ConfirmActionDialog(
                title = stringResource(R.string.workout_finish_title),
                message = stringResource(R.string.workout_finish_message),
                onConfirm = { confirmFinish = false; viewModel.finish() },
                onDismiss = { confirmFinish = false },
            )
        }
    }
}

@Composable
private fun SaveErrorBar(onRetry: () -> Unit, onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.workout_save_error),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_retry))
            }
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

@Composable
private fun ExerciseContent(
    state: ExecutionUiState,
    current: ExerciseUi,
    modifier: Modifier,
    onEvent: (ExecutionUiEvent) -> Unit,
    onAddExercise: () -> Unit,
) {
    val stacked = LocalDensity.current.fontScale > 1.3f
    val focus = LocalFocusManager.current
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.workout_exercise_of, state.currentIndex + 1, state.exercises.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(current.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(
            "${current.repMin}–${current.repMax} reps",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        current.suggestion?.let {
            ProgressionSuggestionCard(
                suggestion = it,
                onKeepPrevious = { onEvent(ExecutionUiEvent.RevertSuggestion(current.sessionExerciseId)) },
            )
        }
        current.repsHint?.let { hint ->
            Surface(shape = EvolutionShapes.Hero, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(if (hint == RepsHint.ADD_REP) R.string.reps_hint_add else R.string.reps_hint_top),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        if (!stacked) TableHeader(current.metric)
        var workNumber = 0
        current.rows.forEach { row ->
            if (row.type == SetType.WORK) workNumber++
            val number = workNumber
            SetRow(
                row = row,
                workNumber = number,
                metric = current.metric,
                stacked = stacked,
                onWeight = { onEvent(ExecutionUiEvent.WeightChanged(row.key, it)) },
                onReps = { onEvent(ExecutionUiEvent.RepsChanged(row.key, it)) },
                onConfirm = {
                    val wasConfirmed = row.confirmed
                    onEvent(ExecutionUiEvent.ToggleConfirm(row.key))
                    if (!wasConfirmed) focus.moveFocus(FocusDirection.Next)
                },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryActionButton(
                text = stringResource(R.string.workout_add_set),
                onClick = { onEvent(ExecutionUiEvent.AddSet(SetType.WORK)) },
                modifier = Modifier.weight(1f),
            )
            SecondaryActionButton(
                text = stringResource(R.string.workout_add_warmup),
                onClick = { onEvent(ExecutionUiEvent.AddSet(SetType.WARMUP)) },
                modifier = Modifier.weight(1f),
            )
        }
        TextButton(onClick = onAddExercise, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.workout_add_exercise))
        }
    }
}

@Composable
private fun TableHeader(metric: MetricType) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        val style = MaterialTheme.typography.labelMedium
        val color = MaterialTheme.colorScheme.onSurfaceVariant
        Text(stringResource(R.string.workout_col_set), style = style, color = color, modifier = Modifier.width(44.dp))
        Text(stringResource(R.string.workout_col_previous), style = style, color = color, modifier = Modifier.weight(1f))
        if (metric == MetricType.LOAD_REPS) {
            Text(stringResource(R.string.workout_col_weight), style = style, color = color, modifier = Modifier.width(88.dp))
        }
        Text(stringResource(R.string.workout_col_reps), style = style, color = color, modifier = Modifier.width(76.dp))
        Text(stringResource(R.string.workout_col_ok), style = style, color = color, modifier = Modifier.width(48.dp))
    }
}

@Composable
private fun SetRow(
    row: SetRowUi,
    workNumber: Int,
    metric: MetricType,
    stacked: Boolean,
    onWeight: (String) -> Unit,
    onReps: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    val warmup = row.type == SetType.WARMUP
    val label = if (warmup) stringResource(R.string.workout_warmup_label) else workNumber.toString()
    val description = if (warmup) {
        stringResource(R.string.workout_set_label_warmup)
    } else {
        stringResource(R.string.workout_set_label_work, workNumber)
    }
    val background = when {
        row.confirmed -> MaterialTheme.colorScheme.primaryContainer
        warmup -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val stateText = stringResource(if (row.confirmed) R.string.workout_set_confirmed else R.string.workout_set_pending)
    Surface(
        shape = EvolutionShapes.Card,
        color = background,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = description; stateDescription = stateText },
    ) {
        if (stacked) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(description, style = MaterialTheme.typography.titleMedium)
                if (row.previous.isNotBlank()) {
                    Text(
                        stringResource(R.string.workout_previous_inline, row.previous),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (metric == MetricType.LOAD_REPS) {
                    NumberInput(row.weight, onWeight, stringResource(R.string.workout_col_weight), true, row.invalid, Modifier.fillMaxWidth())
                }
                NumberInput(row.reps, onReps, stringResource(R.string.workout_col_reps), false, row.invalid, Modifier.fillMaxWidth())
                ConfirmButton(row.confirmed, onConfirm)
            }
        } else {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    modifier = Modifier.width(32.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (warmup) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    row.previous,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (metric == MetricType.LOAD_REPS) {
                    NumberInput(row.weight, onWeight, stringResource(R.string.workout_col_weight), true, row.invalid, Modifier.width(84.dp))
                }
                NumberInput(row.reps, onReps, stringResource(R.string.workout_col_reps), false, row.invalid, Modifier.width(72.dp).padding(start = 4.dp))
                ConfirmButton(row.confirmed, onConfirm)
            }
        }
    }
}

@Composable
private fun NumberInput(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    decimal: Boolean,
    invalid: Boolean,
    modifier: Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        isError = invalid,
        label = if (invalid) null else null,
        placeholder = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = ImeAction.Next,
        ),
        keyboardActions = KeyboardActions.Default,
        textStyle = MaterialTheme.typography.titleMedium,
        shape = EvolutionShapes.Field,
        modifier = modifier.heightIn(min = 56.dp).semantics { contentDescription = label },
    )
}

@Composable
private fun ConfirmButton(confirmed: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.width(48.dp).heightIn(min = 48.dp)) {
        Icon(
            imageVector = if (confirmed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = stringResource(if (confirmed) R.string.workout_unconfirm_set else R.string.workout_confirm_set),
            tint = if (confirmed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BottomActions(
    state: ExecutionUiState,
    onEvent: (ExecutionUiEvent) -> Unit,
    onFinish: () -> Unit,
) {
    val last = state.currentIndex >= state.exercises.lastIndex
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.currentIndex > 0) {
            SecondaryActionButton(
                text = stringResource(R.string.workout_previous_exercise),
                onClick = { onEvent(ExecutionUiEvent.SelectExercise(state.currentIndex - 1)) },
                modifier = Modifier.weight(1f),
            )
        }
        if (!last) {
            PrimaryActionButton(
                text = stringResource(R.string.workout_next_exercise),
                onClick = { onEvent(ExecutionUiEvent.SelectExercise(state.currentIndex + 1)) },
                modifier = Modifier.weight(1f),
            )
        } else {
            PrimaryActionButton(
                text = stringResource(R.string.workout_finish),
                onClick = onFinish,
                modifier = Modifier.weight(1f),
                enabled = state.exercises.isNotEmpty(),
            )
        }
    }
}

internal fun formatElapsed(millis: Long): String {
    val total = (millis / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
