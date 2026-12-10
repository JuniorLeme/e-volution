package br.com.juniorleme.evolutionx.ui.goals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader

/** Destino Metas. O conteúdo real chega com os tickets 17 a 19. */
@Composable
fun GoalsScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.goals_title),
            subtitle = stringResource(R.string.goals_subtitle),
        )
        EmptyState(
            title = stringResource(R.string.goals_empty_title),
            description = stringResource(R.string.goals_empty_description),
            icon = Icons.Rounded.TrackChanges,
        )
    }
}
