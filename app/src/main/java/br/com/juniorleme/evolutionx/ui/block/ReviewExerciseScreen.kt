package br.com.juniorleme.evolutionx.ui.block

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.block.Classification
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.library.labelRes
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Revisar exercício estagnado: 2–3 variações da mesma família e padrão de movimento (UI-30). */
@Composable
fun ReviewExerciseScreen(
    exercise: Exercise,
    variations: List<Exercise>,
    onBack: () -> Unit,
    onKeep: () -> Unit,
    onApply: (String) -> Unit,
) {
    var selected by remember(exercise.id) { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.review_title), onNavigateBack = onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ClassificationLabel(Classification.STAGNATED)
            Text(exercise.name, style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.review_no_evolution), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.review_variations_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.review_variations_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (variations.isEmpty()) {
                Text(stringResource(R.string.review_no_variations), style = MaterialTheme.typography.bodyMedium)
            }
            variations.forEach { v -> VariationCard(v, v.id == selected) { selected = v.id } }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryActionButton(
                text = stringResource(R.string.review_apply),
                onClick = { selected?.let(onApply) },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = onKeep, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.review_keep))
            }
        }
    }
}

@Composable
private fun VariationCard(exercise: Exercise, selected: Boolean, onSelect: () -> Unit) {
    Surface(
        shape = EvolutionShapes.Card,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
    ) {
        Row(modifier = Modifier.padding(12.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                val parts = listOfNotNull(
                    stringResource(exercise.primaryMuscle.labelRes()),
                    exercise.equipment?.let { stringResource(it.labelRes()) },
                )
                Text(parts.joinToString(" • "), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
