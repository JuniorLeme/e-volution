package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import br.com.juniorleme.evolutionx.domain.program.BlockProgress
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.ui.components.ConfirmActionDialog
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.SecondaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Editor do programa: nome, rotinas e ativação (UI-09). */
@Composable
fun ProgramEditorScreen(
    onNavigateBack: () -> Unit,
    onOpenRoutine: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgramEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.programDeleted.collect { onNavigateBack() } }
    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.program_editor_title), onNavigateBack = onNavigateBack)
        when (val s = state) {
            ProgramEditorUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            ProgramEditorUiState.NotFound -> EmptyState(
                title = stringResource(R.string.exercise_not_found),
                description = "",
            )
            is ProgramEditorUiState.Content -> EditorContent(s.program, viewModel, onOpenRoutine)
        }
    }
}

@Composable
private fun EditorContent(
    program: Program,
    viewModel: ProgramEditorViewModel,
    onOpenRoutine: (Long) -> Unit,
) {
    var name by remember(program.id) { mutableStateOf(program.name) }
    var routineToDelete by remember { mutableStateOf<Long?>(null) }
    var confirmDeleteProgram by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; if (it.isNotBlank()) viewModel.rename(it) },
            label = { Text(stringResource(R.string.program_name)) },
            singleLine = true,
            shape = EvolutionShapes.Field,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.block_laps_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BlockProgress.ALLOWED_LAPS.forEach { laps ->
                FilterChip(
                    selected = program.lapsPerBlock == laps,
                    onClick = { viewModel.setLaps(laps) },
                    label = { Text(stringResource(R.string.block_laps_option, laps)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Text(
            text = stringResource(R.string.block_laps_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.program_routines),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        program.routines.forEach { routine ->
            Surface(
                shape = EvolutionShapes.Card,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable { onOpenRoutine(routine.id) },
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(routine.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.routine_exercises_count, routine.exercises.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { routineToDelete = routine.id }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                    }
                }
            }
        }
        val routineName = stringResource(R.string.program_routine_default_name, ('A' + program.routines.size).toString())
        SecondaryActionButton(
            text = stringResource(R.string.program_add_routine),
            onClick = { viewModel.addRoutine(routineName) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (program.active) {
            Text(
                text = stringResource(R.string.program_is_active),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            PrimaryActionButton(
                text = stringResource(R.string.program_activate),
                onClick = viewModel::activate,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        TextButton(onClick = { confirmDeleteProgram = true }) {
            Text(stringResource(R.string.program_delete), color = MaterialTheme.colorScheme.error)
        }
    }

    routineToDelete?.let { id ->
        ConfirmActionDialog(
            title = stringResource(R.string.routine_delete_title),
            message = stringResource(R.string.routine_delete_message),
            onConfirm = { routineToDelete = null; viewModel.deleteRoutine(id) },
            onDismiss = { routineToDelete = null },
            destructive = true,
        )
    }
    if (confirmDeleteProgram) {
        ConfirmActionDialog(
            title = stringResource(R.string.program_delete_title),
            message = stringResource(R.string.program_delete_message),
            onConfirm = { confirmDeleteProgram = false; viewModel.deleteProgram() },
            onDismiss = { confirmDeleteProgram = false },
            destructive = true,
        )
    }
}
