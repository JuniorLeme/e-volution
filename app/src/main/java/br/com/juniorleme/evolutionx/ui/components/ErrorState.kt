package br.com.juniorleme.evolutionx.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import br.com.juniorleme.evolutionx.R

/** Falha ao carregar: explica o problema e oferece tentar de novo. */
@Composable
fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.error_title),
    description: String = stringResource(R.string.error_description),
) {
    EmptyState(
        title = title,
        description = description,
        modifier = modifier,
        icon = Icons.Rounded.Warning,
    ) {
        PrimaryActionButton(
            text = stringResource(R.string.action_retry),
            onClick = onRetry,
        )
    }
}
