package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ErrorState
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Segmento "Programas" da Biblioteca (UI-07). */
@Composable
fun ProgramsContent(
    onOpenProgram: (Long) -> Unit,
    onNewProgram: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgramsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(modifier = modifier.fillMaxSize()) {
        when (val s = state) {
            ProgramsUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
            ProgramsUiState.Error -> ErrorState(onRetry = viewModel::retry)
            is ProgramsUiState.Content -> if (s.programs.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.programs_empty_title),
                    description = stringResource(R.string.programs_empty_description),
                    icon = Icons.Rounded.LibraryBooks,
                    actions = {
                        PrimaryActionButton(
                            text = stringResource(R.string.program_create),
                            onClick = onNewProgram,
                        )
                    },
                )
            } else {
                ProgramList(s.programs, onOpenProgram)
            }
        }
        if ((state as? ProgramsUiState.Content)?.programs?.isNotEmpty() == true) {
            ExtendedFloatingActionButton(
                onClick = onNewProgram,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.programs_new)) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }
}

@Composable
private fun ProgramList(programs: List<Program>, onOpenProgram: (Long) -> Unit) {
    val active = programs.firstOrNull { it.active }
    val others = programs.filter { !it.active }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (active != null) {
            item { SectionLabel(stringResource(R.string.programs_active_label)) }
            item { ProgramCard(active, highlighted = true, onClick = { onOpenProgram(active.id) }) }
        }
        if (others.isNotEmpty()) {
            item { SectionLabel(stringResource(R.string.programs_other_label)) }
            items(others, key = { it.id }) { ProgramCard(it, highlighted = false, onClick = { onOpenProgram(it.id) }) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun ProgramCard(program: Program, highlighted: Boolean, onClick: () -> Unit) {
    Surface(
        shape = if (highlighted) EvolutionShapes.Hero else EvolutionShapes.Card,
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = program.name,
                style = MaterialTheme.typography.titleLarge,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    R.string.programs_summary,
                    program.routines.size,
                    program.routines.sumOf { it.exercises.size },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = program.routines.joinToString("  •  ") { it.name },
                style = MaterialTheme.typography.bodySmall,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
