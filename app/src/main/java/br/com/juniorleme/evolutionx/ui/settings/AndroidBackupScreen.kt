package br.com.juniorleme.evolutionx.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar

/**
 * Informações sobre o backup automático do Android (UI-41). O app não consegue confirmar se o backup
 * está ligado nem quando foi feito, por isso a tela só explica e nunca mostra um status.
 */
@Composable
fun AndroidBackupScreen(onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        EvolutionTopAppBar(title = stringResource(R.string.android_backup_title), onNavigateBack = onNavigateBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            listOf(R.string.android_backup_what, R.string.android_backup_how, R.string.android_backup_limits, R.string.android_backup_export_tip)
                .forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@androidx.compose.ui.tooling.preview.PreviewLightDark
@Composable
private fun AndroidBackupScreenPreview() {
    br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            AndroidBackupScreen(onNavigateBack = {})
        }
    }
}
