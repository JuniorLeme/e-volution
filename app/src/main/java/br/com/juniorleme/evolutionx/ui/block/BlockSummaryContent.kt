package br.com.juniorleme.evolutionx.ui.block

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.block.BlockDecision
import br.com.juniorleme.evolutionx.domain.block.BlockSummary
import br.com.juniorleme.evolutionx.domain.block.Classification
import br.com.juniorleme.evolutionx.domain.block.ExerciseBlockResult
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import br.com.juniorleme.evolutionx.ui.theme.evolution
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val ptBr = Locale("pt", "BR")
private val oneDecimal = DecimalFormat("#,##0.#", DecimalFormatSymbols(ptBr))

internal fun fmtDate(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yy", ptBr))

private data class Visual(val icon: ImageVector, val labelRes: Int, val color: Color)

@Composable
private fun Classification.visual(): Visual = when (this) {
    Classification.EVOLVED -> Visual(Icons.Rounded.ArrowUpward, R.string.class_evolved, MaterialTheme.evolution.evolution)
    Classification.STAGNATED -> Visual(Icons.Rounded.DragHandle, R.string.class_stagnated, MaterialTheme.evolution.stagnation)
    Classification.REGRESSED -> Visual(Icons.Rounded.ArrowDownward, R.string.class_regressed, MaterialTheme.evolution.regression)
    Classification.NO_COMPARISON -> Visual(Icons.Rounded.Remove, R.string.class_no_comparison, MaterialTheme.colorScheme.onSurfaceVariant)
    Classification.INSUFFICIENT_DATA -> Visual(Icons.Rounded.Info, R.string.class_insufficient, MaterialTheme.evolution.information)
}

/** Estado sempre com símbolo, texto e cor. */
@Composable
fun ClassificationLabel(classification: Classification, modifier: Modifier = Modifier) {
    val v = classification.visual()
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(v.icon, contentDescription = null, tint = v.color)
        Text(
            stringResource(v.labelRes).uppercase(ptBr),
            style = MaterialTheme.typography.labelLarge,
            color = v.color,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun recommendation(c: Classification): Int = when (c) {
    Classification.EVOLVED -> R.string.reco_evolved
    Classification.STAGNATED -> R.string.reco_stagnated
    Classification.REGRESSED -> R.string.reco_regressed
    Classification.NO_COMPARISON -> R.string.reco_no_comparison
    Classification.INSUFFICIENT_DATA -> R.string.reco_insufficient
}

/** Resumo de bloco, igual para o fechamento e para o retrato congelado. */
@Composable
fun BlockSummaryContent(
    summary: BlockSummary,
    decisions: Map<String, BlockDecision>,
    editing: Boolean,
    onDecision: (String, BlockDecision) -> Unit,
    modifier: Modifier = Modifier,
    replacementNames: Map<String, String> = emptyMap(),
    onReview: ((String) -> Unit)? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.block_summary_title, summary.blockNumber),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { },
        )
        val end = summary.closedAt?.let { fmtDate(it) } ?: stringResource(R.string.block_summary_today)
        Text(
            stringResource(R.string.block_summary_period, summary.workouts, fmtDate(summary.startedAt), end),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            summary.comparedWithBlock?.let { stringResource(R.string.block_summary_compared, it) }
                ?: stringResource(R.string.block_summary_no_previous),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Counter(summary.evolved, R.string.block_count_evolved, Classification.EVOLVED, Modifier.weight(1f))
            Counter(summary.stagnated, R.string.block_count_stagnated, Classification.STAGNATED, Modifier.weight(1f))
            Counter(summary.regressed, R.string.block_count_regressed, Classification.REGRESSED, Modifier.weight(1f))
        }
        Text(stringResource(R.string.block_summary_by_exercise), style = MaterialTheme.typography.titleMedium)
        if (summary.results.isEmpty()) {
            Text(stringResource(R.string.block_summary_empty), style = MaterialTheme.typography.bodyMedium)
        }
        summary.results.forEach { r ->
            ExerciseResultCard(
                r = r,
                decision = decisions[r.current.exerciseId] ?: r.decision,
                editing = editing,
                replacementName = replacementNames[r.current.exerciseId],
                onReview = onReview?.let { f -> { f(r.current.exerciseId) } },
                onDecision = { onDecision(r.current.exerciseId, it) },
            )
        }
    }
}

@Composable
private fun Counter(value: Int, labelRes: Int, c: Classification, modifier: Modifier) {
    val v = c.visual()
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, color = v.color)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(v.icon, contentDescription = null, tint = v.color)
                Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseResultCard(
    r: ExerciseBlockResult,
    decision: BlockDecision,
    editing: Boolean,
    replacementName: String?,
    onReview: (() -> Unit)?,
    onDecision: (BlockDecision) -> Unit,
) {
    var expanded by rememberSaveable(r.current.exerciseId) { mutableStateOf(false) }
    val c = r.comparison.classification
    Surface(
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ClassificationLabel(c)
            Text(r.current.name, style = MaterialTheme.typography.titleMedium)
            Text(headline(r), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(recommendation(c)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (expanded) ComparisonTable(r)
            if (c == Classification.STAGNATED && onReview != null) {
                TextButton(onClick = onReview, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.review_see_variations))
                }
            }
            if (decision == BlockDecision.REPLACE && replacementName != null) {
                Text(
                    stringResource(R.string.decision_replace_note, replacementName),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (editing) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = decision == BlockDecision.KEEP,
                        onClick = { onDecision(BlockDecision.KEEP) },
                        label = { Text(stringResource(R.string.decision_keep)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    FilterChip(
                        selected = decision == BlockDecision.REMOVE,
                        onClick = { onDecision(BlockDecision.REMOVE) },
                        label = { Text(stringResource(R.string.decision_remove)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            } else if (decision == BlockDecision.REMOVE) {
                Text(stringResource(R.string.decision_remove_note), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun headline(r: ExerciseBlockResult): String {
    val cur = r.current
    val prev = r.previous
    return if (cur.repsOnly) {
        if (prev != null) stringResource(R.string.block_headline_reps, prev.totalReps, cur.totalReps)
        else stringResource(R.string.block_headline_reps_only, cur.totalReps)
    } else {
        val a = prev?.bestLoadKg
        val b = cur.bestLoadKg
        if (a != null && b != null) stringResource(R.string.block_headline_load, oneDecimal.format(a), oneDecimal.format(b))
        else if (b != null) stringResource(R.string.block_headline_load_only, oneDecimal.format(b))
        else stringResource(R.string.block_missing)
    }
}

@Composable
private fun ComparisonTable(r: ExerciseBlockResult) {
    val dash = stringResource(R.string.block_missing)
    fun kg(v: Double?) = v?.let { oneDecimal.format(it) + " kg" } ?: dash
    fun pct(v: Double?) = v?.let { (if (it >= 0) "+" else "−") + oneDecimal.format(abs(it)) + "%" } ?: dash
    val rows = buildList {
        if (!r.current.repsOnly) {
            add(Triple(R.string.table_best_load, kg(r.previous?.bestLoadKg) to kg(r.current.bestLoadKg), pct(r.comparison.loadDeltaPct)))
            add(Triple(R.string.table_one_rm, kg(r.previous?.best1RmKg) to kg(r.current.best1RmKg), pct(r.comparison.oneRmDeltaPct)))
        }
        add(Triple(R.string.table_total_reps, (r.previous?.totalReps?.toString() ?: dash) to r.current.totalReps.toString(), pct(r.comparison.repsDeltaPct)))
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(top = 4.dp)) {
        Row {
            Text("", modifier = Modifier.weight(1.4f))
            listOf(R.string.table_previous, R.string.table_current, R.string.table_variation).forEach {
                Text(stringResource(it), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
            }
        }
        rows.forEach { (label, values, delta) ->
            Row {
                Text(stringResource(label), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f))
                Text(values.first, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(values.second, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(delta, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            }
        }
        Text(
            stringResource(R.string.table_sessions, r.current.sessionCount, r.previous?.sessionCount?.toString() ?: dash),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
