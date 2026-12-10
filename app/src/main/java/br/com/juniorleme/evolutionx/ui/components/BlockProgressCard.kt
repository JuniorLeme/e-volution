package br.com.juniorleme.evolutionx.ui.components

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.program.CellState
import br.com.juniorleme.evolutionx.domain.repository.BlockState
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Progresso do bloco: programa, volta atual, treinos feitos e fila (UI-26). Reutilizado em Hoje e no detalhe do bloco. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockProgressCard(block: BlockState, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val p = block.progress
    val summary = stringResource(R.string.block_lap_of, p.currentLap, p.lapsPerBlock) + ", " +
        stringResource(R.string.block_workouts_of, p.doneWorkouts.coerceAtMost(p.totalWorkouts), p.totalWorkouts) +
        ", " + stringResource(R.string.block_percent, p.percent)
    Surface(
        shape = EvolutionShapes.Hero,
        color = if (p.ready) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.block_title, block.programName, block.blockNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(if (p.ready) R.string.block_ready else R.string.block_lap_of, *lapArgs(p.ready, p.currentLap, p.lapsPerBlock)),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                if (onClick != null) Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
            Text(
                stringResource(R.string.block_workouts_of, p.doneWorkouts.coerceAtMost(p.totalWorkouts), p.totalWorkouts) +
                    " • " + stringResource(R.string.block_percent, p.percent),
                style = MaterialTheme.typography.bodyMedium,
            )
            LinearProgressIndicator(
                progress = { p.percent / 100f },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = summary },
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(min = 24.dp)) {
                p.currentLapCells.forEach { cell ->
                    val (icon, mark) = when (cell.state) {
                        CellState.DONE -> Icons.Rounded.CheckCircle to stringResource(R.string.block_cell_done)
                        CellState.NEXT -> Icons.Rounded.ChevronRight to stringResource(R.string.block_cell_next)
                        CellState.PENDING -> Icons.Rounded.RadioButtonUnchecked to stringResource(R.string.block_cell_pending)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "${cell.routineName}, $mark" },
                    ) {
                        Text(cell.routineName, style = MaterialTheme.typography.labelLarge)
                        Icon(icon, contentDescription = null, modifier = Modifier.padding(start = 2.dp))
                    }
                }
            }
        }
    }
}

private fun lapArgs(ready: Boolean, lap: Int, laps: Int): Array<Any> = if (ready) emptyArray() else arrayOf(lap, laps)
