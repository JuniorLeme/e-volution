package br.com.juniorleme.evolutionx.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.model.SessionSummary
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import br.com.juniorleme.evolutionx.ui.components.LoadingSkeleton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.components.ScreenHeader
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: SessionRepository,
) : ViewModel() {
    private val _summary = MutableStateFlow<SessionSummary?>(null)
    val summary: StateFlow<SessionSummary?> = _summary.asStateFlow()

    init {
        val id: Long = checkNotNull(savedStateHandle["sessionId"])
        viewModelScope.launch { _summary.value = repository.getSummary(id) }
    }
}

/** Resumo da sessão (UI-17). A contagem de recordes entra com o ticket 09. */
@Composable
fun SummaryScreen(
    onBackToToday: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SummaryViewModel = hiltViewModel(),
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(title = stringResource(R.string.summary_title))
        val s = summary
        if (s == null) {
            LoadingSkeleton(modifier = Modifier.padding(16.dp))
        } else {
            Column(
                modifier = Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Metric(
                        stringResource(R.string.summary_duration),
                        stringResource(R.string.summary_duration_value, (s.durationMillis / 60_000).toInt()),
                        Modifier.weight(1f),
                    )
                    Metric(stringResource(R.string.summary_sets), s.workSets.toString(), Modifier.weight(1f))
                }
                Metric(
                    stringResource(R.string.summary_volume),
                    stringResource(R.string.summary_volume_value, String.format(Locale("pt", "BR"), "%,.0f", s.volumeKg)),
                    Modifier.fillMaxWidth(),
                )
                val note = if (s.wasFree) {
                    stringResource(R.string.summary_free_note)
                } else {
                    s.nextRoutineName?.let { stringResource(R.string.summary_next, it) }
                }
                if (s.recordCount > 0) {
                    Metric(
                        stringResource(R.string.summary_records),
                        pluralStringResource(R.plurals.summary_records_value, s.recordCount, s.recordCount),
                        Modifier.fillMaxWidth(),
                    )
                }
                note?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        PrimaryActionButton(
            text = stringResource(R.string.summary_back_today),
            onClick = onBackToToday,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Surface(shape = EvolutionShapes.Hero, color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
