package br.com.juniorleme.evolutionx.ui.progress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader

/** Destino Progresso. O conteúdo real chega com os tickets 09, 10 e 16. */
@Composable
fun ProgressScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.progress_title),
            subtitle = stringResource(R.string.progress_subtitle),
        )
        EmptyState(
            title = stringResource(R.string.progress_empty_title),
            description = stringResource(R.string.progress_empty_description),
            icon = Icons.Rounded.TrendingUp,
        )
    }
}
