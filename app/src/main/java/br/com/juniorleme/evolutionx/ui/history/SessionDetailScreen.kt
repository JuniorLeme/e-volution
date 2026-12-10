package br.com.juniorleme.evolutionx.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SessionExercise
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.ui.components.ConfirmActionDialog
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.library.formatKg
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Detalhe da sessão com edição e exclusão retroativas (UI-21). */
@Composable
fun SessionDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDeleteSession by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { viewModel.sessionDeleted.collect { onNavigateBack() } }

    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = stringResource(R.string.session_detail_title),
            onNavigateBack = onNavigateBack,
            actions = {
                if (state is SessionDetailUiState.Content) {
                    IconButton(onClick = { confirmDeleteSession = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.session_delete))
                    }
                }
            },
        )
        when (val s = state) {
            SessionDetailUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            SessionDetailUiState.NotFound -> EmptyState(title = stringResource(R.string.session_not_found), description = "")
            is SessionDetailUiState.Content -> DetailContent(s.session, viewModel)
        }
    }
    if (confirmDeleteSession) {
        ConfirmActionDialog(
            title = stringResource(R.string.session_delete_title),
            message = stringResource(R.string.session_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { confirmDeleteSession = false; viewModel.deleteSession() },
            onDismiss = { confirmDeleteSession = false },
            destructive = true,
        )
    }
}

@Composable
private fun DetailContent(session: Session, viewModel: SessionDetailViewModel) {
    val start = Instant.ofEpochMilli(session.startedAt).atZone(ZoneId.systemDefault())
    val locale = Locale("pt", "BR")
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            session.name.ifBlank { stringResource(R.string.workout_free_title) },
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            start.format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy • HH:mm", locale)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            listOfNotNull(
                session.programName,
                session.finishedAt?.let { stringResource(R.string.summary_duration_value, ((it - session.startedAt) / 60_000).toInt()) },
            ).joinToString(" • "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StatusLabel(session.status)
        session.exercises.forEach { ExerciseCard(it, viewModel) }
    }
}

@Composable
private fun ExerciseCard(item: SessionExercise, viewModel: SessionDetailViewModel) {
    var expanded by rememberSaveable(item.id) { mutableStateOf(true) }
    var editing by remember { mutableStateOf<LoggedSet?>(null) }
    var deleting by remember { mutableStateOf<LoggedSet?>(null) }
    val skipped = item.sets.none { it.type == SetType.WORK }

    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { expanded = !expanded }.padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.exercise.name, style = MaterialTheme.typography.titleMedium)
                    if (skipped) {
                        Text(
                            stringResource(R.string.session_exercise_skipped),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                )
            }
            if (expanded) {
                item.sets.sortedBy { it.setNumber }.forEach { set ->
                    SetLine(
                        set = set,
                        metric = item.exercise.metric,
                        onEdit = { editing = set },
                        onDelete = { deleting = set },
                    )
                }
            }
        }
    }
    editing?.let { set ->
        EditSetDialog(
            set = set,
            metric = item.exercise.metric,
            onSave = { w, r, t -> viewModel.editSet(set.id, w, r, t); editing = null },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { set ->
        ConfirmActionDialog(
            title = stringResource(R.string.set_delete_title),
            message = stringResource(R.string.set_delete_message),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { deleting = null; viewModel.deleteSet(set.id) },
            onDismiss = { deleting = null },
            destructive = true,
        )
    }
}

@Composable
private fun SetLine(set: LoggedSet, metric: MetricType, onEdit: () -> Unit, onDelete: () -> Unit) {
    val warmup = set.type == SetType.WARMUP
    val text = if (metric == MetricType.LOAD_REPS) {
        "${set.weightKg?.let { formatKg(it) } ?: "—"} kg × ${set.reps}"
    } else {
        "${set.reps} reps"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (warmup) stringResource(R.string.workout_set_label_warmup) else stringResource(R.string.workout_set_label_work, set.setNumber),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (warmup) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text, style = MaterialTheme.typography.titleSmall)
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.set_edit)) }
        IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.set_delete)) }
    }
}

@Composable
private fun EditSetDialog(
    set: LoggedSet,
    metric: MetricType,
    onSave: (Double?, Int, SetType) -> Unit,
    onDismiss: () -> Unit,
) {
    var weight by remember { mutableStateOf(set.weightKg?.let { formatKg(it) }.orEmpty()) }
    var reps by remember { mutableStateOf(set.reps.toString()) }
    var type by remember { mutableStateOf(set.type) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = EvolutionShapes.Card,
        title = { Text(stringResource(R.string.set_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (metric == MetricType.LOAD_REPS) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it; invalid = false },
                        label = { Text(stringResource(R.string.workout_col_weight)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = EvolutionShapes.Field,
                    )
                }
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it; invalid = false },
                    label = { Text(stringResource(R.string.workout_col_reps)) },
                    singleLine = true,
                    isError = invalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = EvolutionShapes.Field,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == SetType.WORK, onClick = { type = SetType.WORK },
                        label = { Text(stringResource(R.string.set_type_work)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = type == SetType.WARMUP, onClick = { type = SetType.WARMUP },
                        label = { Text(stringResource(R.string.set_type_warmup)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                if (invalid) {
                    Text(
                        stringResource(R.string.workout_invalid_value),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val r = reps.trim().toIntOrNull()?.takeIf { it >= 1 }
                    val w = if (metric == MetricType.LOAD_REPS) weight.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 } else null
                    if (r == null || (metric == MetricType.LOAD_REPS && w == null)) invalid = true else onSave(w, r, type)
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(stringResource(R.string.exercise_form_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
