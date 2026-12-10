package br.com.juniorleme.evolutionx.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseError
import br.com.juniorleme.evolutionx.domain.exercise.TextNormalizer
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import br.com.juniorleme.evolutionx.ui.components.EvolutionDropdownField
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Formulário criar/editar exercício (UI-05). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseFormScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExerciseFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.saved.collect { onNavigateBack() } }
    val required = stringResource(R.string.exercise_error_required_field)
    val noneLabel = stringResource(R.string.exercise_form_none)

    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = stringResource(
                if (state.isEditing) R.string.exercise_form_edit_title else R.string.exercise_form_new_title,
            ),
            onNavigateBack = onNavigateBack,
        )
        if (state.loading) {
            LoadingSkeleton(modifier = Modifier.padding(16.dp))
            return@Column
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val nameError = state.errors.firstOrNull {
                it == ExerciseError.NAME_REQUIRED || it == ExerciseError.NAME_TOO_LONG || it == ExerciseError.NAME_DUPLICATE
            }
            OutlinedTextField(
                value = state.name,
                onValueChange = { viewModel.onEvent(ExerciseFormUiEvent.NameChanged(it)) },
                label = { Text(stringResource(R.string.exercise_form_name)) },
                singleLine = true,
                isError = nameError != null,
                supportingText = nameError?.let { { Text(stringResource(it.messageRes())) } },
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
            EvolutionDropdownField(
                label = stringResource(R.string.exercise_field_muscle),
                options = MuscleGroup.entries,
                selected = state.primaryMuscle,
                optionLabel = { stringResource(it.labelRes()) },
                onSelected = { viewModel.onEvent(ExerciseFormUiEvent.MuscleChanged(it)) },
                isError = state.missingMuscle,
                supportingText = if (state.missingMuscle) required else null,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.exercise_form_secondary_hint),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MuscleGroup.entries.filter { it != state.primaryMuscle }.forEach { muscle ->
                    FilterChip(
                        selected = muscle in state.secondaryMuscles,
                        onClick = { viewModel.onEvent(ExerciseFormUiEvent.SecondaryToggled(muscle)) },
                        label = { Text(stringResource(muscle.labelRes())) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            EvolutionDropdownField(
                label = stringResource(R.string.exercise_field_pattern),
                options = MovementPattern.entries,
                selected = state.pattern,
                optionLabel = { stringResource(it.labelRes()) },
                onSelected = { viewModel.onEvent(ExerciseFormUiEvent.PatternChanged(it)) },
                isError = state.missingPattern,
                supportingText = if (state.missingPattern) required else null,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.family,
                onValueChange = { viewModel.onEvent(ExerciseFormUiEvent.FamilyChanged(it)) },
                label = { Text(stringResource(R.string.exercise_field_family)) },
                singleLine = true,
                isError = state.missingFamily,
                supportingText = {
                    Text(if (state.missingFamily) required else stringResource(R.string.exercise_form_family_hint))
                },
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
            val typed = TextNormalizer.normalize(state.family)
            val suggestions = state.families
                .filter { typed.isEmpty() || TextNormalizer.normalize(it).contains(typed) }
                .filter { !it.equals(state.family.trim(), ignoreCase = true) }
                .take(8)
            if (suggestions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { family ->
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.onEvent(ExerciseFormUiEvent.FamilyChanged(family)) },
                            label = { Text(family) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
            EvolutionDropdownField(
                label = stringResource(R.string.exercise_field_equipment) +
                    " (" + stringResource(R.string.exercise_form_optional).lowercase() + ")",
                options = Equipment.entries,
                selected = state.equipment,
                optionLabel = { stringResource(it.labelRes()) },
                onSelected = { viewModel.onEvent(ExerciseFormUiEvent.EquipmentChanged(it)) },
                clearLabel = noneLabel,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.exercise_field_metric),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MetricType.entries.forEachIndexed { index, metric ->
                    SegmentedButton(
                        selected = state.metric == metric,
                        onClick = { viewModel.onEvent(ExerciseFormUiEvent.MetricChanged(metric)) },
                        shape = SegmentedButtonDefaults.itemShape(index, MetricType.entries.size),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(stringResource(metric.labelRes())) }
                }
            }
            if (state.metric == MetricType.LOAD_REPS) {
                val incrementError = ExerciseError.INCREMENT_INVALID in state.errors
                OutlinedTextField(
                    value = state.incrementText,
                    onValueChange = { viewModel.onEvent(ExerciseFormUiEvent.IncrementChanged(it)) },
                    label = { Text(stringResource(R.string.exercise_form_increment)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = incrementError,
                    supportingText = if (incrementError) {
                        { Text(stringResource(ExerciseError.INCREMENT_INVALID.messageRes())) }
                    } else {
                        null
                    },
                    shape = EvolutionShapes.Field,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.onEvent(ExerciseFormUiEvent.NotesChanged(it)) },
                label = {
                    Text(
                        stringResource(R.string.exercise_field_notes) +
                            " (" + stringResource(R.string.exercise_form_optional).lowercase() + ")",
                    )
                },
                minLines = 3,
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        PrimaryActionButton(
            text = stringResource(R.string.exercise_form_save),
            onClick = { viewModel.onEvent(ExerciseFormUiEvent.Save) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
}
