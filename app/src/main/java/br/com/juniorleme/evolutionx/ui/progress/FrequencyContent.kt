@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.juniorleme.evolutionx.ui.progress

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.history.CalendarDay
import br.com.juniorleme.evolutionx.domain.history.VolumeGrouping
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.library.labelRes
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale("pt", "BR")
private val tonnageFormat = DecimalFormat("#,##0", DecimalFormatSymbols(ptBr))

@Composable
fun FrequencyContent(
    onOpenSession: (Long) -> Unit,
    onGoToday: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FrequencyViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dayDialog by remember { mutableStateOf<CalendarDay?>(null) }
    if (state.loading) return
    if (!state.hasAnySession) {
        EmptyState(
            title = stringResource(R.string.frequency_empty_title),
            description = stringResource(R.string.frequency_empty_description),
            icon = Icons.Rounded.CalendarMonth,
        ) {
            PrimaryActionButton(text = stringResource(R.string.frequency_empty_action), onClick = onGoToday)
        }
        return
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val monthTitle = state.month.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", ptBr)).replaceFirstChar { it.uppercase() }
        Navigator(
            title = monthTitle,
            previousDescription = stringResource(R.string.frequency_prev_month),
            nextDescription = stringResource(R.string.frequency_next_month),
            onPrevious = { viewModel.shiftMonth(-1) },
            onNext = { viewModel.shiftMonth(1) },
        )
        Text(
            pluralStringResource(R.plurals.frequency_trained_days, state.trainedDays, state.trainedDays),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CalendarGrid(state.cells, onDay = { day ->
            if (day.sessions.size == 1) onOpenSession(day.sessions.first().id) else if (day.sessions.size > 1) dayDialog = day
        })
        Legend()

        val weekEnd = state.weekStart.plusDays(6)
        val fmt = DateTimeFormatter.ofPattern("dd/MM", ptBr)
        Navigator(
            title = stringResource(R.string.frequency_week_range, state.weekStart.format(fmt), weekEnd.format(fmt)),
            previousDescription = stringResource(R.string.frequency_prev_week),
            nextDescription = stringResource(R.string.frequency_next_week),
            onPrevious = { viewModel.shiftWeek(-1) },
            onNext = { viewModel.shiftWeek(1) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.grouping == VolumeGrouping.MUSCLE,
                onClick = { viewModel.setGrouping(VolumeGrouping.MUSCLE) },
                label = { Text(stringResource(R.string.frequency_by_muscle)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            FilterChip(
                selected = state.grouping == VolumeGrouping.FAMILY,
                onClick = { viewModel.setGrouping(VolumeGrouping.FAMILY) },
                label = { Text(stringResource(R.string.frequency_by_family)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            FilterChip(
                selected = state.showTonnage,
                onClick = { viewModel.setTonnage(!state.showTonnage) },
                label = { Text(stringResource(R.string.frequency_tonnage)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        if (state.volume.isEmpty()) {
            Text(stringResource(R.string.frequency_week_empty), style = MaterialTheme.typography.bodyMedium)
        } else {
            val labels = state.volume.map { row ->
                if (state.grouping == VolumeGrouping.MUSCLE) {
                    runCatching { MuscleGroup.valueOf(row.key) }.getOrNull()?.let { stringResource(it.labelRes()) } ?: row.key
                } else {
                    row.key
                }
            }
            state.volume.forEachIndexed { i, row ->
                Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(labels[i], style = MaterialTheme.typography.titleMedium)
                            if (state.showTonnage) {
                                Text(
                                    row.tonnageKg?.let { stringResource(R.string.frequency_tonnage_value, tonnageFormat.format(it)) }
                                        ?: stringResource(R.string.frequency_tonnage_na),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            pluralStringResource(R.plurals.frequency_sets, row.workSets, row.workSets),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
    dayDialog?.let { day ->
        AlertDialog(
            onDismissRequest = { dayDialog = null },
            title = { Text(day.date.format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM", ptBr))) },
            text = {
                Column {
                    day.sessions.forEach { s ->
                        TextButton(
                            onClick = { dayDialog = null; onOpenSession(s.id) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text(s.name, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dayDialog = null }) { Text(stringResource(R.string.action_close)) } },
        )
    }
}

@Composable
private fun Navigator(
    title: String,
    previousDescription: String,
    nextDescription: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onPrevious, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = previousDescription)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        IconButton(onClick = onNext, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = nextDescription)
        }
    }
}

@Composable
private fun CalendarGrid(cells: List<CalendarDay?>, onDay: (CalendarDay) -> Unit) {
    val headers = stringResource(R.string.frequency_weekdays).split(",")
    Row(modifier = Modifier.fillMaxWidth()) {
        headers.forEach {
            Text(
                it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    cells.chunked(7).forEach { week ->
        Row(modifier = Modifier.fillMaxWidth()) {
            week.forEach { day ->
                Box(modifier = Modifier.weight(1f).aspectRatio(1f).heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                    if (day != null) DayCell(day, onDay)
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: CalendarDay, onDay: (CalendarDay) -> Unit) {
    val status = day.status
    val statusText = status?.let { stringResource(it.labelRes()) }
    val description = listOfNotNull(day.date.dayOfMonth.toString(), statusText).joinToString(", ")
    val tint = when (status) {
        SessionStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        SessionStatus.PARTIAL -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .then(if (status != null) Modifier.clickable { onDay(day) } else Modifier)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(2.dp),
    ) {
        Text(day.date.dayOfMonth.toString(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.clearAndSetSemantics {})
        if (status != null) {
            Icon(status.icon(), contentDescription = null, tint = tint, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun Legend() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(SessionStatus.COMPLETED, SessionStatus.PARTIAL, SessionStatus.INCOMPLETE).forEach { st ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(st.icon(), contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                Text(stringResource(st.labelRes()), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun SessionStatus.icon(): ImageVector = when (this) {
    SessionStatus.COMPLETED -> Icons.Rounded.CheckCircle
    SessionStatus.PARTIAL -> Icons.Rounded.Adjust
    else -> Icons.Rounded.RadioButtonUnchecked
}

private fun SessionStatus.labelRes(): Int = when (this) {
    SessionStatus.COMPLETED -> R.string.status_completed
    SessionStatus.PARTIAL -> R.string.status_partial
    SessionStatus.INCOMPLETE -> R.string.status_incomplete
    SessionStatus.IN_PROGRESS -> R.string.status_in_progress
}
