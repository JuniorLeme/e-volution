package br.com.juniorleme.evolutionx.ui.block

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import br.com.juniorleme.evolutionx.domain.block.BlockDecision
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Fechamento do bloco: resumo, "Aceitar e iniciar próximo bloco" e "Editar sugestões" (UI-28, UI-31). */
@Composable
fun BlockCloseScreen(
    onNavigateBack: () -> Unit,
    onAccepted: () -> Unit,
    viewModel: BlockCloseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.accepted.collect { onAccepted() } }
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.block_close_title), onNavigateBack = onNavigateBack)
        val summary = state.summary
        val reviewing = state.reviewing
        when {
            state.loading -> Unit
            reviewing != null -> ReviewExerciseScreen(
                exercise = reviewing,
                variations = state.variations,
                onBack = viewModel::closeReview,
                onKeep = { viewModel.keepCurrent(reviewing.id) },
                onApply = { viewModel.applyVariation(reviewing.id, it) },
            )
            summary == null -> EmptyState(
                title = stringResource(if (state.error) R.string.block_close_error else R.string.block_none_title),
                description = stringResource(R.string.block_none_description),
            )
            else -> {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BlockSummaryContent(
                        summary = summary,
                        decisions = state.decisions.mapValues { it.value.decision },
                        editing = state.editing,
                        onDecision = { id, d -> viewModel.setDecision(id, d) },
                        replacementNames = state.decisions.mapNotNull { (id, d) ->
                            d.replacementExerciseId?.let { r -> state.names[r]?.let { id to it } }
                        }.toMap(),
                        onReview = viewModel::review,
                    )
                    if (state.error) {
                        Text(stringResource(R.string.block_close_error), color = MaterialTheme.colorScheme.error)
                    }
                }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryActionButton(
                        text = stringResource(R.string.block_accept),
                        onClick = viewModel::accept,
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = viewModel::toggleEditing,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(if (state.editing) R.string.block_edit_done else R.string.block_edit))
                    }
                }
            }
        }
    }
}

/** Retrato congelado de um bloco aceito, com reabertura manual (UI-32). */
@Composable
fun BlockSnapshotScreen(onNavigateBack: () -> Unit, viewModel: BlockSnapshotViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmRefresh by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.block_snapshot_title), onNavigateBack = onNavigateBack)
        val summary = state.summary
        when {
            state.loading -> Unit
            summary == null -> EmptyState(
                title = stringResource(R.string.exercise_not_found),
                description = "",
            )
            else -> Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(R.string.block_snapshot_frozen),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.historyChanged) {
                    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(R.string.block_snapshot_changed), style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { confirmRefresh = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.block_snapshot_refresh))
                            }
                        }
                    }
                }
                BlockSummaryContent(
                    summary = summary,
                    decisions = emptyMap(),
                    editing = false,
                    onDecision = { _, _ -> },
                )
            }
        }
    }
    if (confirmRefresh) {
        AlertDialog(
            onDismissRequest = { confirmRefresh = false },
            title = { Text(stringResource(R.string.block_snapshot_refresh_title)) },
            text = { Text(stringResource(R.string.block_snapshot_refresh_text)) },
            confirmButton = {
                TextButton(onClick = { confirmRefresh = false; viewModel.refresh() }) {
                    Text(stringResource(R.string.block_snapshot_refresh_confirm))
                }
            },
            dismissButton = { TextButton(onClick = { confirmRefresh = false }) { Text(stringResource(R.string.action_close)) } },
        )
    }
}

/** Histórico de blocos fechados (UI-32). */
@Composable
fun BlockHistoryScreen(
    onNavigateBack: () -> Unit,
    onOpenSnapshot: (Long) -> Unit,
    viewModel: BlockHistoryViewModel = hiltViewModel(),
) {
    val list by viewModel.snapshots.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.block_history_title), onNavigateBack = onNavigateBack)
        val items = list
        when {
            items == null -> Unit
            items.isEmpty() -> EmptyState(
                title = stringResource(R.string.block_history_empty_title),
                description = stringResource(R.string.block_history_empty_description),
                icon = Icons.Rounded.History,
            )
            else -> LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { h ->
                    Surface(
                        shape = EvolutionShapes.Card,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable { onOpenSnapshot(h.id) },
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(stringResource(R.string.block_title, h.programName, h.blockNumber), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.block_history_item, h.workouts, fmtDate(h.closedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
