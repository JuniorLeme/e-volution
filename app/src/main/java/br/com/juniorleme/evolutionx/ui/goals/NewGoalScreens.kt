@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.juniorleme.evolutionx.ui.goals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.goal.GoalError
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.ui.components.DatePickerDialogHost
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Seleção do tipo de meta (UI-36). */
@Composable
fun NewGoalTypeScreen(onNavigateBack: () -> Unit, onPick: (GoalType) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.goal_new_title), onNavigateBack = onNavigateBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.goal_new_question), style = MaterialTheme.typography.headlineSmall)
            TypeRow("CR", R.string.goal_type_load_reps, R.string.goal_type_load_reps_desc) { onPick(GoalType.LOAD_REPS) }
            TypeRow("FS", R.string.goal_type_weekly, R.string.goal_type_weekly_desc) { onPick(GoalType.WEEKLY_FREQUENCY) }
            TypeRow("PC", R.string.goal_type_weight, R.string.goal_type_weight_desc) { onPick(GoalType.BODY_WEIGHT) }
        }
    }
}

@Composable
private fun TypeRow(badge: String, title: Int, description: Int, onClick: () -> Unit) {
    Surface(
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = EvolutionShapes.Field, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(badge, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Formulário específico por tipo (UI-37 a UI-39). */
@Composable
fun GoalFormScreen(
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: GoalFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.savedEvents.collect { onSaved() } }
    var pickDate by remember { mutableStateOf(false) }
    val titleRes = when (state.type) {
        GoalType.LOAD_REPS -> R.string.goal_type_load_reps
        GoalType.WEEKLY_FREQUENCY -> R.string.goal_type_weekly
        GoalType.BODY_WEIGHT -> R.string.goal_type_weight
    }
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(titleRes), onNavigateBack = onNavigateBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            fun err(e: GoalError) = state.showErrors && e in state.errors
            OutlinedTextField(
                value = state.name,
                onValueChange = { v -> viewModel.update { it.copy(name = v) } },
                label = { Text(stringResource(R.string.goal_field_name)) },
                isError = err(GoalError.NAME_REQUIRED),
                supportingText = { if (err(GoalError.NAME_REQUIRED)) Text(stringResource(R.string.goal_error_name)) },
                singleLine = true,
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
            when (state.type) {
                GoalType.LOAD_REPS -> {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = state.exercises.firstOrNull { it.id == state.exerciseId }?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.goal_field_exercise)) },
                            isError = err(GoalError.EXERCISE_REQUIRED),
                            supportingText = { if (err(GoalError.EXERCISE_REQUIRED)) Text(stringResource(R.string.goal_error_exercise)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            shape = EvolutionShapes.Field,
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            state.exercises.forEach { ex ->
                                DropdownMenuItem(
                                    text = { Text(ex.name) },
                                    onClick = { viewModel.update { it.copy(exerciseId = ex.id) }; expanded = false },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = state.load,
                            onValueChange = { v -> viewModel.update { it.copy(load = v) } },
                            label = { Text(stringResource(R.string.goal_field_load)) },
                            suffix = { Text("kg") },
                            isError = err(GoalError.LOAD_INVALID),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = EvolutionShapes.Field,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = state.reps,
                            onValueChange = { v -> viewModel.update { it.copy(reps = v.filter(Char::isDigit)) } },
                            label = { Text(stringResource(R.string.goal_field_reps)) },
                            isError = err(GoalError.REPS_INVALID),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = EvolutionShapes.Field,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        stringResource(R.string.goal_load_reps_explain),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DeadlineField(state.deadline, required = true, error = err(GoalError.DEADLINE_REQUIRED) || err(GoalError.DEADLINE_PAST)) { pickDate = true }
                }
                GoalType.WEEKLY_FREQUENCY -> {
                    OutlinedTextField(
                        value = state.weekly,
                        onValueChange = { v -> viewModel.update { it.copy(weekly = v.filter(Char::isDigit).take(1)) } },
                        label = { Text(stringResource(R.string.goal_field_weekly)) },
                        isError = err(GoalError.WEEKLY_INVALID),
                        supportingText = { Text(stringResource(if (err(GoalError.WEEKLY_INVALID)) R.string.goal_error_weekly else R.string.goal_weekly_hint)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = EvolutionShapes.Field,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(R.string.goal_weekly_explain), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                GoalType.BODY_WEIGHT -> {
                    OutlinedTextField(
                        value = state.currentWeight,
                        onValueChange = { v -> viewModel.update { it.copy(currentWeight = v) } },
                        label = { Text(stringResource(R.string.goal_field_current_weight)) },
                        suffix = { Text("kg") },
                        isError = err(GoalError.CURRENT_WEIGHT_INVALID),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = EvolutionShapes.Field,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.targetWeight,
                        onValueChange = { v -> viewModel.update { it.copy(targetWeight = v) } },
                        label = { Text(stringResource(R.string.goal_field_target_weight)) },
                        suffix = { Text("kg") },
                        isError = err(GoalError.TARGET_WEIGHT_INVALID) || err(GoalError.SAME_WEIGHT),
                        supportingText = { if (err(GoalError.SAME_WEIGHT)) Text(stringResource(R.string.goal_error_same_weight)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = EvolutionShapes.Field,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DeadlineField(state.deadline, required = false, error = err(GoalError.DEADLINE_PAST)) { pickDate = true }
                    Text(stringResource(R.string.goal_weight_explain), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        PrimaryActionButton(
            text = stringResource(R.string.goal_save),
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
    if (pickDate) {
        DatePickerDialogHost(
            initial = state.deadline ?: LocalDate.now().plusDays(30),
            onSelect = { d -> viewModel.update { it.copy(deadline = d) } },
            onDismiss = { pickDate = false },
        )
    }
}

@Composable
private fun DeadlineField(deadline: LocalDate?, required: Boolean, error: Boolean, onClick: () -> Unit) {
    val text = deadline?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale("pt", "BR")))
        ?: stringResource(if (required) R.string.goal_deadline_choose else R.string.goal_deadline_optional)
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(stringResource(R.string.goal_deadline_label, text), color = if (error) MaterialTheme.colorScheme.error else Color.Unspecified)
    }
    if (error) Text(stringResource(R.string.goal_error_deadline), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
