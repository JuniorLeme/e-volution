package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.RoutineExercise
import br.com.juniorleme.evolutionx.domain.program.ConfigError
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfigValidator
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.library.formatKg
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Painel inferior de configuração individual (UI-12). Incremento oculto em exercícios só-reps. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineExerciseConfigSheet(
    item: RoutineExercise,
    onSave: (RoutineExerciseConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var workSets by remember { mutableStateOf(item.workSets.toString()) }
    var warmupSets by remember { mutableStateOf(item.warmupSets.toString()) }
    var repMin by remember { mutableStateOf(item.repMin.toString()) }
    var repMax by remember { mutableStateOf(item.repMax.toString()) }
    var increment by remember { mutableStateOf(formatKg(item.incrementKg)) }
    var rest by remember { mutableStateOf(item.restSeconds.toString()) }
    var errors by remember { mutableStateOf(emptySet<ConfigError>()) }
    val loadMetric = item.exercise.metric == MetricType.LOAD_REPS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = EvolutionShapes.Sheet,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.config_title), style = MaterialTheme.typography.titleLarge)
            Text(item.exercise.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField(workSets, { workSets = it }, R.string.config_work_sets, ConfigError.WORK_SETS in errors, R.string.config_error_work_sets, Modifier.weight(1f))
                NumberField(warmupSets, { warmupSets = it }, R.string.config_warmup_sets, ConfigError.WARMUP_SETS in errors, R.string.config_error_warmup_sets, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField(repMin, { repMin = it }, R.string.config_rep_min, ConfigError.REP_RANGE in errors, R.string.config_error_rep_range, Modifier.weight(1f))
                NumberField(repMax, { repMax = it }, R.string.config_rep_max, ConfigError.REP_RANGE in errors, null, Modifier.weight(1f))
            }
            if (loadMetric) {
                NumberField(increment, { increment = it }, R.string.config_increment, ConfigError.INCREMENT in errors, R.string.config_error_increment, Modifier.fillMaxWidth(), decimal = true)
            }
            NumberField(rest, { rest = it }, R.string.config_rest, ConfigError.REST in errors, R.string.config_error_rest, Modifier.fillMaxWidth())
            PrimaryActionButton(
                text = stringResource(R.string.config_save),
                onClick = {
                    val config = RoutineExerciseConfig(
                        workSets = workSets.toIntOrNull() ?: 0,
                        warmupSets = warmupSets.toIntOrNull() ?: -1,
                        repMin = repMin.toIntOrNull() ?: 0,
                        repMax = repMax.toIntOrNull() ?: 0,
                        incrementKg = if (loadMetric) increment.replace(',', '.').toDoubleOrNull() ?: 0.0 else 0.0,
                        restSeconds = rest.toIntOrNull() ?: 0,
                    )
                    errors = RoutineExerciseConfigValidator.validate(config, item.exercise.metric)
                    if (errors.isEmpty()) onSave(config)
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    isError: Boolean,
    errorRes: Int?,
    modifier: Modifier = Modifier,
    decimal: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        singleLine = true,
        isError = isError,
        supportingText = if (isError && errorRes != null) {
            { Text(stringResource(errorRes)) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        shape = EvolutionShapes.Field,
        modifier = modifier,
    )
}
