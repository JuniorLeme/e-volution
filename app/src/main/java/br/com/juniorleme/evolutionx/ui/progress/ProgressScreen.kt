@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package br.com.juniorleme.evolutionx.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.progress.ChartMetric
import br.com.juniorleme.evolutionx.domain.progress.ChartPeriod
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.text.DecimalFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val ptBr = Locale("pt", "BR")
private val numberFormat = DecimalFormat("#,##0.#", java.text.DecimalFormatSymbols(ptBr))
private fun fmt(v: Double): String = numberFormat.format(v)
private fun fmtDate(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yy", ptBr))

/** Destino Progresso: evolução por exercício (ticket 09). Calendário e peso corporal chegam nos tickets 10 e 16. */
@Composable
fun ProgressScreen(
    onOpenRecords: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onGoToday: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExerciseProgressViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScreenHeader(
                title = stringResource(R.string.progress_title),
                subtitle = stringResource(R.string.progress_subtitle),
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onOpenRecords, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null)
                Text(stringResource(R.string.progress_records_action), modifier = Modifier.padding(start = 4.dp))
            }
        }
        var segment by rememberSaveable { mutableIntStateOf(0) }
        val titles = listOf(
            stringResource(R.string.progress_segment_exercises),
            stringResource(R.string.progress_segment_frequency),
            stringResource(R.string.progress_segment_weight),
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            titles.forEachIndexed { i, title ->
                SegmentedButton(
                    selected = segment == i,
                    onClick = { segment = i },
                    shape = SegmentedButtonDefaults.itemShape(i, titles.size),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(title) }
            }
        }
        if (segment == 1) {
            FrequencyContent(onOpenSession = onOpenSession, onGoToday = onGoToday)
            return@Column
        }
        if (segment == 2) {
            WeightContent()
            return@Column
        }
        when (val s = state) {
            ExerciseProgressUiState.Loading -> Unit
            ExerciseProgressUiState.Error -> EmptyState(
                title = stringResource(R.string.progress_error),
                description = "",
                icon = Icons.Rounded.TrendingUp,
            )
            ExerciseProgressUiState.NoHistory -> EmptyState(
                title = stringResource(R.string.progress_no_history_title),
                description = stringResource(R.string.progress_no_history_description),
                icon = Icons.Rounded.TrendingUp,
            )
            is ExerciseProgressUiState.Content -> ExerciseProgressContent(
                state = s,
                onExercise = viewModel::selectExercise,
                onMetric = viewModel::selectMetric,
                onPeriod = viewModel::selectPeriod,
            )
        }
    }
}

@Composable
private fun ExerciseProgressContent(
    state: ExerciseProgressUiState.Content,
    onExercise: (String) -> Unit,
    onMetric: (ChartMetric) -> Unit,
    onPeriod: (ChartPeriod) -> Unit,
) {
    val unit = if (state.repsOnly) R.string.progress_value_reps else R.string.progress_value_kg
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = state.selected.name,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.progress_exercise_label)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                shape = EvolutionShapes.Field,
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.exercises.forEach { ex ->
                    DropdownMenuItem(
                        text = { Text(ex.name) },
                        onClick = { onExercise(ex.id); expanded = false },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }
        val metrics = if (state.repsOnly) listOf(ChartMetric.MAX_REPS, ChartMetric.TOTAL_REPS)
        else listOf(ChartMetric.MAX_LOAD, ChartMetric.ONE_RM)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            metrics.forEach { m ->
                FilterChip(
                    selected = state.metric == m,
                    onClick = { onMetric(m) },
                    label = { Text(stringResource(m.labelRes())) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChartPeriod.entries.forEach { p ->
                FilterChip(
                    selected = state.period == p,
                    onClick = { onPeriod(p) },
                    label = { Text(stringResource(p.labelRes())) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        val metricLabel = stringResource(state.metric.labelRes())
        ProgressChart(state.points, metricLabel, state.selected.name, valueText = { v -> fmt(v) + if (state.repsOnly) "" else " kg" })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            val none = stringResource(R.string.progress_card_none)
            InfoCard(
                stringResource(if (state.metric == ChartMetric.ONE_RM) R.string.progress_card_one_rm else R.string.progress_card_current),
                state.current?.let { stringResource(unit, fmt(it)) } ?: none,
                Modifier.weight(1f),
            )
            InfoCard(
                stringResource(R.string.progress_card_record),
                state.record?.let { stringResource(unit, fmt(it.value)) } ?: none,
                Modifier.weight(1f),
                detail = state.record?.let { listOfNotNull(it.detail, fmtDate(it.atMillis)).joinToString(" • ") },
            )
        }
        InfoCard(
            stringResource(R.string.progress_card_evolution),
            state.evolution?.let { stringResource(R.string.progress_evolution_value, fmt(it.deltaValue), fmtDate(it.atMillis)) }
                ?: stringResource(R.string.progress_card_none),
            Modifier.fillMaxWidth(),
        )
    }
}

private fun ChartMetric.labelRes() = when (this) {
    ChartMetric.MAX_LOAD -> R.string.progress_metric_max_load
    ChartMetric.ONE_RM -> R.string.progress_metric_one_rm
    ChartMetric.MAX_REPS -> R.string.progress_metric_max_reps
    ChartMetric.TOTAL_REPS -> R.string.progress_metric_total_reps
}

private fun ChartPeriod.labelRes() = when (this) {
    ChartPeriod.ONE_MONTH -> R.string.progress_period_1m
    ChartPeriod.THREE_MONTHS -> R.string.progress_period_3m
    ChartPeriod.SIX_MONTHS -> R.string.progress_period_6m
    ChartPeriod.ONE_YEAR -> R.string.progress_period_1y
    ChartPeriod.ALL -> R.string.progress_period_all
}

@Composable
private fun InfoCard(title: String, value: String, modifier: Modifier, detail: String? = null) {
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Gráfico de linha; tocar perto de um ponto mostra o valor. Há descrição textual para o TalkBack. */
@Composable
private fun ProgressChart(points: List<ChartPoint>, metricLabel: String, exerciseName: String, valueText: (Double) -> String) {
    if (points.isEmpty()) {
        Text(stringResource(R.string.progress_chart_empty), style = MaterialTheme.typography.bodyMedium)
        return
    }
    var selected by remember(points) { mutableStateOf<Int?>(points.lastIndex) }
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = stringResource(
        R.string.progress_chart_description, metricLabel, exerciseName, points.size,
        valueText(points.first().value), valueText(points.last().value),
    )
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            val sel = selected?.let { points.getOrNull(it) }
            Text(
                text = sel?.let { stringResource(R.string.progress_chart_selected, fmtDate(it.atMillis), valueText(it.value)) } ?: "",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.heightIn(min = 24.dp),
            )
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = description },
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize().pointerInput(points) {
                        detectTapGestures { tap ->
                            val xs = xPositions(points, size.width.toFloat())
                            selected = xs.indices.minByOrNull { abs(xs[it] - tap.x) }
                        }
                    },
                ) {
                    val min = points.minOf { it.value }
                    val max = points.maxOf { it.value }
                    val span = (max - min).takeIf { it > 0 } ?: 1.0
                    val pad = 12.dp.toPx()
                    val xs = xPositions(points, size.width)
                    fun y(v: Double) = pad + (size.height - 2 * pad) * (1f - ((v - min) / span).toFloat())
                    for (i in 0..2) {
                        val gy = pad + (size.height - 2 * pad) * i / 2f
                        drawLine(grid, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.dp.toPx())
                    }
                    val path = Path()
                    points.forEachIndexed { i, p ->
                        if (i == 0) path.moveTo(xs[i], y(p.value)) else path.lineTo(xs[i], y(p.value))
                    }
                    drawPath(path, line, style = Stroke(width = 3.dp.toPx()))
                    points.forEachIndexed { i, p ->
                        drawCircle(line, radius = if (i == selected) 7.dp.toPx() else 4.dp.toPx(), center = Offset(xs[i], y(p.value)))
                    }
                }
            }
        }
    }
}

private fun xPositions(points: List<ChartPoint>, width: Float): List<Float> {
    val pad = 12f
    if (points.size == 1) return listOf(width / 2f)
    val t0 = points.first().atMillis.toDouble()
    val span = (points.last().atMillis - points.first().atMillis).toDouble().takeIf { it > 0 } ?: 1.0
    return points.map { (pad + (width - 2 * pad) * ((it.atMillis - t0) / span)).toFloat() }
}

/** Tela de recordes pessoais (UI-23). */
@Composable
fun RecordsScreen(
    onNavigateBack: () -> Unit,
    viewModel: RecordsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.records_title), onNavigateBack = onNavigateBack)
        val s = state
        if (s is RecordsUiState.Content) {
            if (s.records.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.records_empty_title),
                    description = stringResource(R.string.records_empty_description),
                    icon = Icons.Rounded.EmojiEvents,
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(s.records, key = { it.exercise.id }) { r ->
                        Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(r.exercise.name, style = MaterialTheme.typography.titleMedium)
                                val lines = listOfNotNull(
                                    r.bestOneRm?.let { stringResource(R.string.records_item_one_rm, fmt(it)) },
                                    r.bestLoad?.let { stringResource(R.string.records_item_load, fmt(it)) },
                                    r.bestReps?.let { stringResource(R.string.records_item_reps, it) },
                                )
                                lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                                Text(fmtDate(r.atMillis), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
