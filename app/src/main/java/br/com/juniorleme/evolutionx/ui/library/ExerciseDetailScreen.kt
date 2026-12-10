package br.com.juniorleme.evolutionx.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.ui.components.ConfirmActionDialog
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ErrorState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.SecondaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.util.Locale

/** Detalhe do exercício (UI-04). */
@Composable
fun ExerciseDetailScreen(
    onNavigateBack: () -> Unit,
    onEdit: (String) -> Unit,
    onViewHistory: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExerciseDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var blockedMessage by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ExerciseDetailEffect.Deleted -> onNavigateBack()
                ExerciseDetailEffect.DeleteBlocked -> blockedMessage = true
            }
        }
    }
    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = stringResource(R.string.exercise_detail_title),
            onNavigateBack = onNavigateBack,
        )
        when (val state = uiState) {
            ExerciseDetailUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            ExerciseDetailUiState.Error -> ErrorState(onRetry = onNavigateBack)
            ExerciseDetailUiState.NotFound -> EmptyState(
                title = stringResource(R.string.exercise_not_found),
                description = "",
            )
            is ExerciseDetailUiState.Content -> DetailContent(
                exercise = state.exercise,
                blockedMessage = blockedMessage,
                onEdit = { onEdit(state.exercise.id) },
                onViewHistory = { onViewHistory(state.exercise.id) },
                onEvent = viewModel::onEvent,
            )
        }
    }
}

@Composable
private fun DetailContent(
    exercise: Exercise,
    blockedMessage: Boolean,
    onEdit: () -> Unit,
    onViewHistory: () -> Unit,
    onEvent: (ExerciseDetailUiEvent) -> Unit,
) {
    var confirmArchive by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmRestoreOriginal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(
                if (exercise.fromCatalog) R.string.exercise_origin_catalog else R.string.exercise_origin_custom,
            ) + if (exercise.archived) " • " + stringResource(R.string.exercise_archived_badge) else "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MetaRow(stringResource(R.string.exercise_field_muscle), stringResource(exercise.primaryMuscle.labelRes()))
                if (exercise.secondaryMuscles.isNotEmpty()) {
                    val secondaryLabels = exercise.secondaryMuscles.map { stringResource(it.labelRes()) }
                    MetaRow(
                        stringResource(R.string.exercise_field_secondary),
                        secondaryLabels.joinToString(", "),
                    )
                }
                MetaRow(stringResource(R.string.exercise_field_pattern), stringResource(exercise.pattern.labelRes()))
                MetaRow(stringResource(R.string.exercise_field_family), exercise.family)
                exercise.equipment?.let {
                    MetaRow(stringResource(R.string.exercise_field_equipment), stringResource(it.labelRes()))
                }
                MetaRow(stringResource(R.string.exercise_field_metric), stringResource(exercise.metric.labelRes()))
                if (exercise.metric == MetricType.LOAD_REPS) {
                    MetaRow(
                        stringResource(R.string.exercise_field_increment),
                        stringResource(R.string.exercise_increment_value, formatKg(exercise.defaultIncrementKg)),
                    )
                }
                if (exercise.notes.isNotBlank()) {
                    MetaRow(stringResource(R.string.exercise_field_notes), exercise.notes)
                }
            }
        }
        PrimaryActionButton(
            text = stringResource(R.string.exercise_view_history),
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth(),
        )
        SecondaryActionButton(
            text = stringResource(R.string.exercise_action_edit),
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth(),
        )
        if (exercise.fromCatalog) {
            TextButton(onClick = { confirmRestoreOriginal = true }) {
                Text(stringResource(R.string.exercise_action_restore_original))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (exercise.archived) {
                TextButton(onClick = { onEvent(ExerciseDetailUiEvent.Restore) }) {
                    Text(stringResource(R.string.exercise_action_restore))
                }
            } else {
                TextButton(onClick = { confirmArchive = true }) {
                    Text(stringResource(R.string.exercise_action_archive))
                }
            }
            TextButton(onClick = { confirmDelete = true }) {
                Text(stringResource(R.string.exercise_action_delete), color = MaterialTheme.colorScheme.error)
            }
        }
        if (blockedMessage) {
            Text(
                text = stringResource(R.string.exercise_delete_blocked),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    if (confirmArchive) {
        ConfirmActionDialog(
            title = stringResource(R.string.exercise_archive_title),
            message = stringResource(R.string.exercise_archive_message),
            onConfirm = { confirmArchive = false; onEvent(ExerciseDetailUiEvent.Archive) },
            onDismiss = { confirmArchive = false },
        )
    }
    if (confirmRestoreOriginal) {
        ConfirmActionDialog(
            title = stringResource(R.string.exercise_restore_original_title),
            message = stringResource(R.string.exercise_restore_original_message),
            onConfirm = { confirmRestoreOriginal = false; onEvent(ExerciseDetailUiEvent.RestoreOriginal) },
            onDismiss = { confirmRestoreOriginal = false },
        )
    }
    if (confirmDelete) {
        ConfirmActionDialog(
            title = stringResource(R.string.exercise_delete_title),
            message = stringResource(R.string.exercise_delete_message),
            onConfirm = { confirmDelete = false; onEvent(ExerciseDetailUiEvent.Delete) },
            onDismiss = { confirmDelete = false },
            destructive = true,
        )
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

internal fun formatKg(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale("pt", "BR"), "%.1f", value)
