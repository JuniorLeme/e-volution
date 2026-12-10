package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseFilter
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.library.labelRes
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes

/** Seleção de exercícios para uma rotina (UI-11). */
@Composable
fun ExercisePickerScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExercisePickerViewModel = hiltViewModel(),
) {
    val all by viewModel.exercises.collectAsState(initial = emptyList())
    ExercisePickerContent(
        all = all,
        onPick = { viewModel.pick(it, onNavigateBack) },
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

/** Seleção de exercícios pesquisável (UI-11). Exercícios arquivados não aparecem. */
@Composable
fun ExercisePickerContent(
    all: List<br.com.juniorleme.evolutionx.domain.model.Exercise>,
    onPick: (br.com.juniorleme.evolutionx.domain.model.Exercise) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val items = ExerciseFilter(query = query).apply(all)

    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.picker_title), onNavigateBack = onNavigateBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.exercise_search_label)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = EvolutionShapes.Field,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (items.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.exercise_list_empty_title),
                description = stringResource(R.string.exercise_list_empty_description),
                icon = Icons.Rounded.LibraryBooks,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { exercise ->
                    Surface(
                        shape = EvolutionShapes.Card,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onPick(exercise) },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(exercise.primaryMuscle.labelRes()) + " • " + exercise.family,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
