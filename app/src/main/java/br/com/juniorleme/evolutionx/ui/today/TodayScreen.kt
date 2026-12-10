package br.com.juniorleme.evolutionx.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import br.com.juniorleme.evolutionx.domain.repository.BlockState
import br.com.juniorleme.evolutionx.ui.components.BlockProgressCard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.SecondaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme

@Composable
fun TodayScreen(
    onOpenSettings: () -> Unit,
    onCreateProgram: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onOpenBlock: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val records by viewModel.recentRecords.collectAsStateWithLifecycle()
    val block by viewModel.block.collectAsStateWithLifecycle()
    val weeklyGoal by viewModel.weeklyGoal.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.sessionToOpen.collect { onOpenSession(it) } }
    TodayContent(
        uiState = uiState,
        onEvent = { event ->
            if (event == TodayUiEvent.CreateProgramClicked) onCreateProgram() else viewModel.onEvent(event)
        },
        onOpenSettings = onOpenSettings,
        recentRecords = records,
        block = block,
        onOpenBlock = onOpenBlock,
        weekDone = weeklyGoal?.status?.weekDone,
        weekTarget = weeklyGoal?.status?.weekTarget,
        modifier = modifier,
    )
}

@Composable
internal fun TodayContent(
    uiState: TodayUiState,
    onEvent: (TodayUiEvent) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    recentRecords: Int = 0,
    block: BlockState? = null,
    onOpenBlock: (Long, Boolean) -> Unit = { _, _ -> },
    weekDone: Int? = null,
    weekTarget: Int? = null,
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (weekDone != null && weekTarget != null) {
            Text(
                text = stringResource(R.string.today_week_goal, weekDone, weekTarget),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
            )
        }
        if (recentRecords > 0) {
            Text(
                text = pluralStringResource(R.plurals.today_records, recentRecords, recentRecords),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.today_title),
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_open_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        when (uiState) {
            TodayUiState.Loading -> LoadingSkeleton()
            TodayUiState.Empty -> EmptyState(
                title = stringResource(R.string.today_empty_title),
                description = stringResource(R.string.today_empty_description),
            ) {
                PrimaryActionButton(
                    text = stringResource(R.string.today_action_create_program),
                    onClick = { onEvent(TodayUiEvent.CreateProgramClicked) },
                )
                SecondaryActionButton(
                    text = stringResource(R.string.today_action_start_free_workout),
                    onClick = { onEvent(TodayUiEvent.StartFreeWorkoutClicked) },
                )
            }
            is TodayUiState.Ready -> ReadyContent(uiState, onEvent, block, onOpenBlock)
            is TodayUiState.InProgress -> InProgressContent(uiState, onEvent)
        }
    }
}

@Composable
private fun ReadyContent(
    state: TodayUiState.Ready,
    onEvent: (TodayUiEvent) -> Unit,
    block: BlockState?,
    onOpenBlock: (Long, Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        block?.let { BlockProgressCard(it, onClick = { onOpenBlock(it.programId, it.progress.ready) }) }
        Surface(shape = EvolutionShapes.Hero, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.today_next_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    state.routineName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    stringResource(R.string.today_next_summary, state.exerciseNames.size, state.estimatedMinutes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    state.programName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Text(
            text = state.exerciseNames.joinToString(" • "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.queue.size > 1) {
            Text(
                text = stringResource(R.string.today_queue, state.queue.joinToString(" → ")),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PrimaryActionButton(
            text = stringResource(R.string.today_action_start_workout),
            onClick = { onEvent(TodayUiEvent.StartWorkoutClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        SecondaryActionButton(
            text = stringResource(R.string.today_action_start_free_workout),
            onClick = { onEvent(TodayUiEvent.StartFreeWorkoutClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun InProgressContent(state: TodayUiState.InProgress, onEvent: (TodayUiEvent) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(shape = EvolutionShapes.Hero, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.today_in_progress_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    state.name.ifBlank { stringResource(R.string.workout_free_title) },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        PrimaryActionButton(
            text = stringResource(R.string.today_action_continue),
            onClick = { onEvent(TodayUiEvent.ContinueWorkoutClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@PreviewLightDark
@Composable
private fun TodayEmptyPreview() {
    EvolutionTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        TodayContent(
            uiState = TodayUiState.Empty,
            onEvent = {},
            onOpenSettings = {},
        )
    }
}
