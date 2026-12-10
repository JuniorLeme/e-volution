package br.com.juniorleme.evolutionx.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import br.com.juniorleme.evolutionx.domain.backup.BackupInspection
import br.com.juniorleme.evolutionx.domain.backup.InvalidReason
import java.text.DateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

/** Exportar e importar dados em JSON pelo seletor nativo de arquivos (UI-42, UI-43). Sem permissão de armazenamento. */
@Composable
fun DataSecuritySection(
    modifier: Modifier = Modifier,
    autoExport: Boolean = false,
    viewModel: BackupViewModel = hiltViewModel(),
    extraRows: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val fileName = "e-volution-backup-${LocalDate.now()}.json"
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.export(uri)
    }
    val exportBeforeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportCurrentBeforeReplace(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.inspect(uri)
    }

    // Vindo da notificação do lembrete: abre direto o seletor de arquivo, uma única vez.
    var autoExportDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(autoExport) {
        if (autoExport && !autoExportDone) {
            autoExportDone = true
            exportLauncher.launch(fileName)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionRow(stringResource(R.string.settings_export), stringResource(R.string.settings_export_desc)) { exportLauncher.launch(fileName) }
        ActionRow(stringResource(R.string.settings_import), stringResource(R.string.settings_import_desc)) {
            importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
        }
        extraRows()
    }

    when (val s = state) {
        BackupUiState.Idle, BackupUiState.Working -> Unit
        BackupUiState.ExportDone -> InfoDialog(R.string.export_done_title, stringResource(R.string.export_done_text), viewModel::dismiss)
        BackupUiState.ExportFailed -> AlertDialog(
            onDismissRequest = viewModel::dismiss,
            title = { Text(stringResource(R.string.export_failed_title)) },
            text = { Text(stringResource(R.string.export_failed_text)) },
            confirmButton = { TextButton(onClick = viewModel::retryExport) { Text(stringResource(R.string.try_again)) } },
            dismissButton = { TextButton(onClick = viewModel::dismiss) { Text(stringResource(R.string.action_close)) } },
        )
        is BackupUiState.ImportPreview -> {
            val sum = s.inspection.summary
            AlertDialog(
                onDismissRequest = viewModel::dismiss,
                title = { Text(stringResource(R.string.import_replace_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.import_replace_text))
                        Text(
                            stringResource(
                                R.string.import_summary, sum.schemaVersion, sum.programs, sum.sessions, sum.sets, sum.goals,
                                DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("pt", "BR")).format(Date(sum.exportedAt)),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        TextButton(
                            onClick = { exportBeforeLauncher.launch(fileName) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.import_export_current)) }
                        if (s.exportedCurrent) Text(stringResource(R.string.import_exported_ok), style = MaterialTheme.typography.labelLarge)
                        if (s.exportFailed) Text(stringResource(R.string.export_failed_text), color = MaterialTheme.colorScheme.error)
                    }
                },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmReplace) {
                        Text(stringResource(R.string.import_replace_confirm), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = { TextButton(onClick = viewModel::dismiss) { Text(stringResource(R.string.import_cancel)) } },
            )
        }
        is BackupUiState.ImportRejected -> InfoDialog(R.string.import_rejected_title, stringResource(rejectionMessage(s.inspection)), viewModel::dismiss)
        BackupUiState.ImportFailed -> InfoDialog(R.string.import_failed_title, stringResource(R.string.import_failed_text), viewModel::dismiss)
        BackupUiState.ImportDone -> InfoDialog(R.string.import_done_title, stringResource(R.string.import_done_text), viewModel::dismiss)
    }
}

private fun rejectionMessage(i: BackupInspection): Int = when (i) {
    is BackupInspection.FutureVersion -> R.string.import_error_future
    is BackupInspection.Invalid -> when (i.reason) {
        InvalidReason.NOT_JSON -> R.string.import_error_not_json
        InvalidReason.MISSING_VERSION -> R.string.import_error_version
        InvalidReason.WRONG_APP -> R.string.import_error_wrong_app
        InvalidReason.BAD_STRUCTURE -> R.string.import_error_structure
        InvalidReason.BROKEN_REFERENCES -> R.string.import_error_references
    }
    is BackupInspection.Valid -> R.string.import_failed_text
}

@Composable
private fun ActionRow(title: String, value: String, onClick: () -> Unit) = SettingsRow(title = title, value = value, onClick = onClick)

@Composable
private fun InfoDialog(title: Int, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}
