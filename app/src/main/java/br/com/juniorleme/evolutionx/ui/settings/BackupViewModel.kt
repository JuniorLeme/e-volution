package br.com.juniorleme.evolutionx.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.backup.BackupInspection
import br.com.juniorleme.evolutionx.domain.repository.BackupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface BackupUiState {
    data object Idle : BackupUiState
    data object Working : BackupUiState
    data object ExportDone : BackupUiState

    /** Falha ao exportar; "Tentar novamente" repete o último destino escolhido. */
    data object ExportFailed : BackupUiState

    /** Arquivo validado, aguardando a confirmação para substituir tudo. */
    data class ImportPreview(
        val inspection: BackupInspection.Valid,
        val json: String,
        val exportedCurrent: Boolean = false,
        val exportFailed: Boolean = false,
    ) : BackupUiState

    data class ImportRejected(val inspection: BackupInspection) : BackupUiState
    data object ImportFailed : BackupUiState
    data object ImportDone : BackupUiState
}

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: BackupRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val state: StateFlow<BackupUiState> = _state

    private var lastExportUri: Uri? = null

    private suspend fun writeExport(uri: Uri) {
        val json = repository.exportJson()
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                ?: error("Sem destino")
        }
    }

    /** Grava o JSON no arquivo escolhido pelo seletor nativo (Storage Access Framework). */
    fun export(uri: Uri) {
        lastExportUri = uri
        _state.value = BackupUiState.Working
        viewModelScope.launch {
            runCatching { writeExport(uri) }
                .onSuccess { _state.value = BackupUiState.ExportDone }
                .onFailure { _state.value = BackupUiState.ExportFailed }
        }
    }

    fun retryExport() { lastExportUri?.let(::export) }

    /** Lê e valida o arquivo; nada é gravado até a confirmação. */
    fun inspect(uri: Uri) {
        _state.value = BackupUiState.Working
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: error("Sem arquivo")
                }
            }.onSuccess { text ->
                when (val result = repository.inspect(text)) {
                    is BackupInspection.Valid -> _state.value = BackupUiState.ImportPreview(result, text)
                    else -> _state.value = BackupUiState.ImportRejected(result)
                }
            }.onFailure { _state.value = BackupUiState.ImportFailed }
        }
    }

    /** "Exportar dados atuais" na tela de substituição: a prévia continua aberta. */
    fun exportCurrentBeforeReplace(uri: Uri) {
        val preview = _state.value as? BackupUiState.ImportPreview ?: return
        viewModelScope.launch {
            val ok = runCatching { writeExport(uri) }.isSuccess
            _state.value = preview.copy(exportedCurrent = ok, exportFailed = !ok)
        }
    }

    fun confirmReplace() {
        val preview = _state.value as? BackupUiState.ImportPreview ?: return
        _state.value = BackupUiState.Working
        viewModelScope.launch {
            runCatching { repository.replaceAll(preview.json) }
                .onSuccess { _state.value = BackupUiState.ImportDone }
                .onFailure { _state.value = BackupUiState.ImportFailed }
        }
    }

    fun dismiss() { _state.value = BackupUiState.Idle }
}
