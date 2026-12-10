package br.com.juniorleme.evolutionx.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader

/** Destino Biblioteca. O conteúdo real chega com os tickets 02, 04 e 08. */
@Composable
fun LibraryScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.library_title),
            subtitle = stringResource(R.string.library_subtitle),
        )
        EmptyState(
            title = stringResource(R.string.library_empty_title),
            description = stringResource(R.string.library_empty_description),
            icon = Icons.Rounded.LibraryBooks,
        )
    }
}
