package br.com.juniorleme.evolutionx.ui.program

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.program.ProgramTemplate
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

@StringRes
private fun ProgramTemplate.titleRes() = when (this) {
    ProgramTemplate.ABC -> R.string.template_abc
    ProgramTemplate.UPPER_LOWER -> R.string.template_upper_lower
    ProgramTemplate.FULL_BODY -> R.string.template_full_body
    ProgramTemplate.BLANK -> R.string.template_blank
}

@StringRes
private fun ProgramTemplate.descRes() = when (this) {
    ProgramTemplate.ABC -> R.string.template_abc_desc
    ProgramTemplate.UPPER_LOWER -> R.string.template_upper_lower_desc
    ProgramTemplate.FULL_BODY -> R.string.template_full_body_desc
    ProgramTemplate.BLANK -> R.string.template_blank_desc
}

/** Seleção de modelo e nome (UI-08, UI-09). */
@Composable
fun NewProgramScreen(
    onNavigateBack: () -> Unit,
    onCreated: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewProgramViewModel = hiltViewModel(),
) {
    var template by rememberSaveable { mutableStateOf(ProgramTemplate.ABC) }
    var name by rememberSaveable { mutableStateOf("") }
    val defaultName = stringResource(template.titleRes())
    LaunchedEffect(Unit) { viewModel.createdProgram.collect { onCreated(it) } }

    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.program_new_title), onNavigateBack = onNavigateBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.program_new_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ProgramTemplate.entries.forEach { option ->
                val selected = option == template
                Surface(
                    shape = EvolutionShapes.Card,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { template = option }),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(option.titleRes()), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(option.descRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.program_name)) },
                placeholder = { Text(defaultName) },
                singleLine = true,
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        PrimaryActionButton(
            text = stringResource(R.string.program_create),
            onClick = { viewModel.create(template, name.ifBlank { defaultName }) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
}
