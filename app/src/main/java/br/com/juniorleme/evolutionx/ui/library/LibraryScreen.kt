package br.com.juniorleme.evolutionx.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseFilter
import br.com.juniorleme.evolutionx.domain.exercise.StatusFilter
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ErrorState
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Destino Biblioteca: segmentos Exercícios / Programas / Histórico (UI-03). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onOpenExercise: (String) -> Unit,
    onCreateExercise: () -> Unit,
    modifier: Modifier = Modifier,
    programsContent: @Composable () -> Unit = { ComingSoon() },
    historyContent: @Composable () -> Unit = { ComingSoon() },
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var segment by rememberSaveable { mutableStateOf(LibrarySegment.EXERCISES) }
    val segments = listOf(
        LibrarySegment.EXERCISES to R.string.library_segment_exercises,
        LibrarySegment.PROGRAMS to R.string.library_segment_programs,
        LibrarySegment.HISTORY to R.string.library_segment_history,
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = stringResource(R.string.library_title),
                subtitle = stringResource(R.string.library_subtitle),
            )
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                segments.forEachIndexed { index, (value, labelRes) ->
                    SegmentedButton(
                        selected = segment == value,
                        onClick = { segment = value },
                        shape = SegmentedButtonDefaults.itemShape(index, segments.size),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(stringResource(labelRes)) }
                }
            }
            when (segment) {
                LibrarySegment.EXERCISES -> ExercisesTab(
                    uiState = uiState,
                    onEvent = viewModel::onEvent,
                    onOpenExercise = onOpenExercise,
                )
                LibrarySegment.PROGRAMS -> programsContent()
                LibrarySegment.HISTORY -> historyContent()
            }
        }
        if (segment == LibrarySegment.EXERCISES) {
            ExtendedFloatingActionButton(
                onClick = onCreateExercise,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.exercise_new)) },
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .padding(16.dp),
            )
        }
    }
}

@Composable
fun ComingSoon(modifier: Modifier = Modifier) {
    EmptyState(
        title = stringResource(R.string.library_soon_title),
        description = stringResource(R.string.library_soon_description),
        icon = Icons.Rounded.LibraryBooks,
        modifier = modifier,
    )
}

@Composable
private fun ExercisesTab(
    uiState: LibraryUiState,
    onEvent: (LibraryUiEvent) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    when (uiState) {
        LibraryUiState.Loading -> LoadingSkeleton(modifier = Modifier.padding(16.dp))
        LibraryUiState.Error -> ErrorState(onRetry = { onEvent(LibraryUiEvent.Retry) })
        is LibraryUiState.Content -> ExerciseList(uiState, onEvent, onOpenExercise)
    }
}

@Composable
private fun ExerciseList(
    state: LibraryUiState.Content,
    onEvent: (LibraryUiEvent) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    val filter = state.filter
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = filter.query,
            onValueChange = { onEvent(LibraryUiEvent.QueryChanged(it)) },
            label = { Text(stringResource(R.string.exercise_search_label)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default,
            shape = EvolutionShapes.Field,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        FilterRow(state, onEvent)
        if (state.items.isEmpty()) {
            val archivedView = filter.status == StatusFilter.ARCHIVED
            EmptyState(
                title = stringResource(
                    if (archivedView) R.string.exercise_archived_empty_title else R.string.exercise_list_empty_title,
                ),
                description = stringResource(
                    if (archivedView) R.string.exercise_archived_empty_description else R.string.exercise_list_empty_description,
                ),
                icon = Icons.Rounded.LibraryBooks,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.items, key = { it.id }) { exercise ->
                    ExerciseRow(exercise = exercise, onClick = { onOpenExercise(exercise.id) })
                }
            }
        }
    }
}

@Composable
private fun FilterRow(state: LibraryUiState.Content, onEvent: (LibraryUiEvent) -> Unit) {
    val filter = state.filter
    fun change(f: ExerciseFilter) = onEvent(LibraryUiEvent.FilterChanged(f))
    val allLabel = stringResource(R.string.exercise_filter_all)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = filter.status == StatusFilter.ARCHIVED,
                onClick = {
                    change(
                        filter.copy(
                            status = if (filter.status == StatusFilter.ARCHIVED) StatusFilter.ACTIVE else StatusFilter.ARCHIVED,
                        ),
                    )
                },
                label = { Text(stringResource(R.string.exercise_filter_archived)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        item {
            ChoiceChip(
                title = stringResource(R.string.exercise_filter_muscle),
                allLabel = allLabel,
                options = br.com.juniorleme.evolutionx.domain.model.MuscleGroup.entries,
                selected = filter.muscle,
                label = { stringResource(it.labelRes()) },
                onSelected = { change(filter.copy(muscle = it)) },
            )
        }
        item {
            ChoiceChip(
                title = stringResource(R.string.exercise_filter_pattern),
                allLabel = allLabel,
                options = br.com.juniorleme.evolutionx.domain.model.MovementPattern.entries,
                selected = filter.pattern,
                label = { stringResource(it.labelRes()) },
                onSelected = { change(filter.copy(pattern = it)) },
            )
        }
        item {
            ChoiceChip(
                title = stringResource(R.string.exercise_filter_family),
                allLabel = allLabel,
                options = state.families,
                selected = filter.family,
                label = { it },
                onSelected = { change(filter.copy(family = it)) },
            )
        }
        item {
            ChoiceChip(
                title = stringResource(R.string.exercise_filter_metric),
                allLabel = allLabel,
                options = br.com.juniorleme.evolutionx.domain.model.MetricType.entries,
                selected = filter.metric,
                label = { stringResource(it.labelRes()) },
                onSelected = { change(filter.copy(metric = it)) },
            )
        }
        if (filter != ExerciseFilter(status = filter.status).copy(query = filter.query)) {
            item {
                FilterChip(
                    selected = false,
                    onClick = { onEvent(LibraryUiEvent.ClearFilters) },
                    label = { Text(stringResource(R.string.exercise_clear_filters)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
    }
}

@Composable
private fun <T> ChoiceChip(
    title: String,
    allLabel: String,
    options: List<T>,
    selected: T?,
    label: @Composable (T) -> String,
    onSelected: (T?) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(if (selected != null) label(selected) else title) },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(allLabel) },
                onClick = { onSelected(null); expanded = false },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(label(option)) },
                    onClick = { onSelected(option); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun ExerciseRow(exercise: Exercise, onClick: () -> Unit) {
    Surface(
        shape = EvolutionShapes.Card,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(exercise.primaryMuscle.labelRes()) + " • " + exercise.family,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (exercise.archived) {
                Text(
                    text = stringResource(R.string.exercise_archived_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
