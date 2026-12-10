package br.com.juniorleme.evolutionx.ui.program

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.program.CellState
import br.com.juniorleme.evolutionx.domain.repository.BlockRepository
import br.com.juniorleme.evolutionx.domain.repository.BlockState
import br.com.juniorleme.evolutionx.ui.components.BlockProgressCard
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.EvolutionTopAppBar
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class BlockDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: BlockRepository,
) : ViewModel() {
    private val programId: Long = checkNotNull(savedStateHandle["programId"])
    val block: StateFlow<BlockState?> = repository.observeBlock(programId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

/** Detalhe do bloco: grade de voltas × treinos com Feito, Próximo e Pendente (UI-26). */
@Composable
fun BlockDetailScreen(
    onNavigateBack: () -> Unit,
    onCloseBlock: (Long) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: BlockDetailViewModel = hiltViewModel()) {
    val block by viewModel.block.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        EvolutionTopAppBar(
            title = stringResource(R.string.block_detail_title),
            onNavigateBack = onNavigateBack,
            actions = {
                TextButton(onClick = onOpenHistory, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.block_history_action))
                }
            },
        )
        val b = block
        if (b == null) {
            EmptyState(title = stringResource(R.string.block_none_title), description = stringResource(R.string.block_none_description))
            return@Column
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BlockProgressCard(b)
            if (b.progress.ready) {
                PrimaryActionButton(
                    text = stringResource(R.string.block_close_action),
                    onClick = { onCloseBlock(b.programId) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            (1..b.progress.lapsPerBlock).forEach { lap ->
                Text(
                    stringResource(R.string.block_lap_header, lap),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                b.progress.cells.filter { it.lap == lap }.forEach { cell ->
                    val (icon, label) = when (cell.state) {
                        CellState.DONE -> Icons.Rounded.CheckCircle to stringResource(R.string.block_cell_done)
                        CellState.NEXT -> Icons.Rounded.ChevronRight to stringResource(R.string.block_cell_next)
                        CellState.PENDING -> Icons.Rounded.RadioButtonUnchecked to stringResource(R.string.block_cell_pending)
                    }
                    val tint = if (cell.state == CellState.DONE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Surface(
                        shape = EvolutionShapes.Card,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .semantics(mergeDescendants = true) { contentDescription = "${cell.routineName}, $label" },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cell.routineName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Icon(icon, contentDescription = null, tint = tint)
                            Text(label, style = MaterialTheme.typography.labelLarge, color = tint, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
