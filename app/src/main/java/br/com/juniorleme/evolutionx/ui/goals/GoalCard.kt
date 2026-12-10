@file:OptIn(ExperimentalLayoutApi::class)

package br.com.juniorleme.evolutionx.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.goal.GoalState
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.goal.GoalWithStatus
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import br.com.juniorleme.evolutionx.ui.theme.evolution
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale("pt", "BR")
private val kgFormat = DecimalFormat("#,##0.#", DecimalFormatSymbols(ptBr))
private fun kg(v: Double) = kgFormat.format(v)
private fun fmt(d: LocalDate) = d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", ptBr))

/** Cartão de meta reutilizável. Estado sempre com texto, símbolo e cor; linguagem neutra para prazo vencido. */
@Composable
fun GoalCard(
    item: GoalWithStatus,
    exerciseName: String?,
    modifier: Modifier = Modifier,
    onExtend: (() -> Unit)? = null,
    onArchive: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val g = item.goal
    val s = item.status
    val (icon, label, color) = stateVisual(s.state)
    val stateText = stringResource(label)
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color)
                Text(stateText.uppercase(ptBr), style = MaterialTheme.typography.labelLarge, color = color, modifier = Modifier.padding(start = 4.dp))
            }
            Text(g.name, style = MaterialTheme.typography.titleMedium)
            val details = when (g.type) {
                GoalType.LOAD_REPS -> listOfNotNull(
                    exerciseName,
                    stringResource(R.string.goal_target_load_reps, kg(g.targetLoadKg ?: 0.0), g.targetReps ?: 0),
                    s.bestLoadKg?.let { stringResource(R.string.goal_best_so_far, kg(it), s.bestReps ?: 0) },
                )
                GoalType.WEEKLY_FREQUENCY -> listOfNotNull(
                    stringResource(R.string.goal_week_done, s.weekDone ?: 0, s.weekTarget ?: 0),
                    s.closedWeeks.firstOrNull()?.let { stringResource(R.string.goal_last_week, it.done, it.target) },
                )
                GoalType.BODY_WEIGHT -> listOfNotNull(
                    stringResource(R.string.goal_reach_weight, kg(g.targetWeightKg ?: 0.0)),
                    s.currentWeightKg?.let { stringResource(R.string.goal_current_weight, kg(it)) },
                )
            }
            details.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            g.deadline?.let {
                Text(stringResource(R.string.goal_deadline, fmt(it)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (s.state == GoalState.ACHIEVED && s.achievedOn != null) {
                Text(stringResource(R.string.goal_achieved_on, fmt(s.achievedOn)), style = MaterialTheme.typography.bodyMedium, color = color)
            }
            if (s.state == GoalState.MISSED) {
                Text(stringResource(R.string.goal_missed_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (s.state != GoalState.ARCHIVED) {
                val percent = (s.progress * 100).toInt()
                LinearProgressIndicator(
                    progress = { s.progress },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "$stateText, $percent%" },
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onExtend != null && (s.state == GoalState.MISSED || (s.state == GoalState.IN_PROGRESS && g.deadline != null))) {
                    TextButton(onClick = onExtend, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_extend)) }
                }
                if (onArchive != null && s.state != GoalState.ARCHIVED) {
                    TextButton(onClick = onArchive, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_archive)) }
                }
                if (onRestore != null && s.state == GoalState.ARCHIVED) {
                    TextButton(onClick = onRestore, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.goal_restore)) }
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.goal_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun stateVisual(state: GoalState): Triple<ImageVector, Int, Color> = when (state) {
    GoalState.IN_PROGRESS -> Triple(Icons.Rounded.TrackChanges, R.string.goal_state_in_progress, MaterialTheme.evolution.information)
    GoalState.ACHIEVED -> Triple(Icons.Rounded.CheckCircle, R.string.goal_state_achieved, MaterialTheme.evolution.evolution)
    GoalState.MISSED -> Triple(Icons.Rounded.Schedule, R.string.goal_state_missed, MaterialTheme.evolution.stagnation)
    GoalState.ARCHIVED -> Triple(Icons.Rounded.Archive, R.string.goal_state_archived, MaterialTheme.colorScheme.onSurfaceVariant)
}
