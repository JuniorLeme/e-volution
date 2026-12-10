package br.com.juniorleme.evolutionx.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.history.MonthGroup
import br.com.juniorleme.evolutionx.domain.history.SessionListItem
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ErrorState
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale("pt", "BR")

/** Segmento "Histórico" da Biblioteca (UI-20). */
@Composable
fun HistoryContent(
    onOpenSession: (Long) -> Unit,
    onGoToday: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        HistoryUiState.Loading -> LoadingSkeleton(modifier = modifier.padding(16.dp))
        HistoryUiState.Error -> ErrorState(onRetry = viewModel::retry, modifier = modifier)
        is HistoryUiState.Content -> if (s.months.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.history_empty_title),
                description = stringResource(R.string.history_empty_description),
                icon = Icons.Rounded.History,
                modifier = modifier,
            ) {
                PrimaryActionButton(text = stringResource(R.string.history_empty_action), onClick = onGoToday)
            }
        } else {
            HistoryList(s.months, onOpenSession, modifier)
        }
    }
}

@Composable
private fun HistoryList(months: List<MonthGroup>, onOpenSession: (Long) -> Unit, modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        months.forEach { group ->
            item(key = "m-${group.month}") {
                Text(
                    text = group.month.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", ptBr)).uppercase(ptBr),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(group.sessions, key = { it.id }) { SessionRow(it) { onOpenSession(it.id) } }
        }
    }
}

@Composable
private fun SessionRow(item: SessionListItem, onClick: () -> Unit) {
    val date = Instant.ofEpochMilli(item.startedAt).atZone(ZoneId.systemDefault())
    Surface(
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(date.format(DateTimeFormatter.ofPattern("dd")), style = MaterialTheme.typography.titleLarge)
                Text(
                    date.format(DateTimeFormatter.ofPattern("EEE", ptBr)).uppercase(ptBr),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    item.name.ifBlank { stringResource(R.string.workout_free_title) },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    stringResource(
                        R.string.history_item_summary,
                        (item.durationMillis / 60_000).toInt(),
                        item.workSets,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusLabel(item.status)
            }
        }
    }
}

/** Estado sempre com texto + símbolo + cor. */
@Composable
fun StatusLabel(status: SessionStatus, modifier: Modifier = Modifier) {
    val (icon, text) = statusVisual(status)
    val color = when (status) {
        SessionStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        SessionStatus.PARTIAL -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.width(16.dp))
        Text(text, modifier = Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun statusVisual(status: SessionStatus): Pair<ImageVector, String> = when (status) {
    SessionStatus.COMPLETED -> Icons.Rounded.CheckCircle to stringResource(R.string.status_completed)
    SessionStatus.PARTIAL -> Icons.Rounded.Adjust to stringResource(R.string.status_partial)
    SessionStatus.INCOMPLETE -> Icons.Rounded.RadioButtonUnchecked to stringResource(R.string.status_incomplete)
    SessionStatus.IN_PROGRESS -> Icons.Rounded.Adjust to stringResource(R.string.status_in_progress)
}
