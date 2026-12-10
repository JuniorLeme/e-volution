package br.com.juniorleme.evolutionx.ui.today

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme

@Composable
fun TodayScreen(
    onOpenSettings: () -> Unit,
    onCreateProgram: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TodayContent(
        uiState = uiState,
        onEvent = { event ->
            if (event == TodayUiEvent.CreateProgramClicked) onCreateProgram() else viewModel.onEvent(event)
        },
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
internal fun TodayContent(
    uiState: TodayUiState,
    onEvent: (TodayUiEvent) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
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
        }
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
