package br.com.juniorleme.evolutionx.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.ui.components.DatePickerDialogHost
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader
import java.time.LocalDate

/** Aba Metas: Ativas, Concluídas e Arquivadas, com as três metas de prazo mais próximo em destaque (UI-35). */
@Composable
fun GoalsScreen(
    onNewGoal: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GoalsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var extending by remember { mutableStateOf<Goal?>(null) }
    var deleting by remember { mutableStateOf<Goal?>(null) }
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = stringResource(R.string.goals_title), subtitle = stringResource(R.string.goals_subtitle))
            if (!state.loading && state.totalCount == 0) {
                EmptyState(
                    title = stringResource(R.string.goals_empty_title),
                    description = stringResource(R.string.goals_empty_description),
                    icon = Icons.Rounded.TrackChanges,
                ) { PrimaryActionButton(text = stringResource(R.string.goals_new), onClick = onNewGoal) }
            } else if (!state.loading) {
                val tabs = listOf(
                    GoalTab.ACTIVE to R.string.goals_tab_active,
                    GoalTab.DONE to R.string.goals_tab_done,
                    GoalTab.ARCHIVED to R.string.goals_tab_archived,
                )
                TabRow(selectedTabIndex = tabs.indexOfFirst { it.first == state.tab }) {
                    tabs.forEach { (tab, label) ->
                        Tab(
                            selected = state.tab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            text = { Text(stringResource(label)) },
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.tab == GoalTab.ACTIVE && state.nearest.isNotEmpty()) {
                        item(key = "nearest-title") {
                            Text(stringResource(R.string.goals_nearest), style = MaterialTheme.typography.titleMedium)
                        }
                        items(state.nearest, key = { "n-${it.goal.id}" }) { item ->
                            GoalCard(item, state.exerciseNames[item.goal.exerciseId])
                        }
                        item(key = "all-title") {
                            Text(stringResource(R.string.goals_all), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    if (state.goals.isEmpty()) {
                        item(key = "empty") {
                            Text(stringResource(R.string.goals_tab_empty), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    items(state.goals, key = { it.goal.id }) { item ->
                        GoalCard(
                            item = item,
                            exerciseName = state.exerciseNames[item.goal.exerciseId],
                            onExtend = { extending = item.goal },
                            onArchive = { viewModel.archive(item.goal.id) },
                            onRestore = { viewModel.restore(item.goal.id) },
                            onDelete = { deleting = item.goal },
                        )
                    }
                }
            }
        }
        if (state.totalCount > 0) {
            ExtendedFloatingActionButton(
                onClick = onNewGoal,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.goals_new)) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }
    extending?.let { g ->
        DatePickerDialogHost(
            initial = g.deadline?.takeIf { !it.isBefore(LocalDate.now()) } ?: LocalDate.now().plusDays(30),
            onSelect = { viewModel.extend(g.id, it) },
            onDismiss = { extending = null },
        )
    }
    deleting?.let { g ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.goal_delete_title)) },
            text = { Text(stringResource(R.string.goal_delete_text, g.name)) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(g.id); deleting = null }) {
                    Text(stringResource(R.string.goal_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_close)) } },
        )
    }
}
