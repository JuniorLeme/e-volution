package br.com.juniorleme.evolutionx.ui.block

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.block.BlockDecision
import br.com.juniorleme.evolutionx.domain.block.BlockSummary
import br.com.juniorleme.evolutionx.domain.block.VariationSuggester
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.repository.BlockCloseRepository
import br.com.juniorleme.evolutionx.domain.repository.ExerciseRepository
import br.com.juniorleme.evolutionx.domain.repository.ProgramRepository
import br.com.juniorleme.evolutionx.domain.repository.ExerciseDecision
import br.com.juniorleme.evolutionx.domain.repository.SnapshotHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BlockCloseUiState(
    val loading: Boolean = true,
    val summary: BlockSummary? = null,
    val editing: Boolean = false,
    val decisions: Map<String, ExerciseDecision> = emptyMap(),
    val saving: Boolean = false,
    val error: Boolean = false,
    /** Exercício em revisão (UI-30) e suas variações. */
    val reviewing: Exercise? = null,
    val variations: List<Exercise> = emptyList(),
    val names: Map<String, String> = emptyMap(),
)

@HiltViewModel
class BlockCloseViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BlockCloseRepository,
    private val exercises: ExerciseRepository,
    private val programs: ProgramRepository,
) : ViewModel() {
    private val programId: Long = checkNotNull(savedStateHandle["programId"])
    private val _uiState = MutableStateFlow(BlockCloseUiState())
    val uiState: StateFlow<BlockCloseUiState> = _uiState

    private val done = Channel<Long>(Channel.BUFFERED)
    val accepted: Flow<Long> = done.receiveAsFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            runCatching { repository.preview(programId) }
                .onSuccess { s -> _uiState.update { it.copy(loading = false, summary = s, error = false) } }
                .onFailure { _uiState.update { it.copy(loading = false, error = true) } }
        }
    }

    /** Abre "Revisar exercício" com 2–3 variações da mesma família e padrão. */
    fun review(exerciseId: String) {
        viewModelScope.launch {
            val all = exercises.observeAll().first()
            val current = all.firstOrNull { it.id == exerciseId } ?: return@launch
            val inProgram = programs.observeProgram(programId).first()?.routines.orEmpty().flatMap { r -> r.exercises.map { it.exercise.id } }.toSet()
            val options = VariationSuggester.suggest(current, all, excludeIds = inProgram)
            _uiState.update { it.copy(reviewing = current, variations = options, names = all.associate { e -> e.id to e.name }) }
        }
    }

    fun closeReview() = _uiState.update { it.copy(reviewing = null, variations = emptyList()) }

    /** "Aplicar ao próximo bloco": o próximo bloco já usa a variação. */
    fun applyVariation(exerciseId: String, replacementId: String) {
        setDecision(exerciseId, BlockDecision.REPLACE, replacementId)
        closeReview()
    }

    fun keepCurrent(exerciseId: String) {
        setDecision(exerciseId, BlockDecision.KEEP)
        closeReview()
    }

    fun toggleEditing() = _uiState.update { it.copy(editing = !it.editing) }

    fun setDecision(exerciseId: String, decision: BlockDecision, replacementId: String? = null) = _uiState.update {
        it.copy(decisions = it.decisions + (exerciseId to ExerciseDecision(decision, replacementId)))
    }

    /** Aceita todas as sugestões (ou as edições feitas) e inicia o próximo bloco. */
    fun accept() {
        val state = _uiState.value
        if (state.saving || state.summary == null) return
        _uiState.update { it.copy(saving = true) }
        viewModelScope.launch {
            runCatching { repository.accept(programId, state.decisions) }
                .onSuccess { done.send(it) }
                .onFailure { _uiState.update { s -> s.copy(saving = false, error = true) } }
        }
    }
}

data class SnapshotUiState(
    val loading: Boolean = true,
    val summary: BlockSummary? = null,
    val historyChanged: Boolean = false,
)

@HiltViewModel
class BlockSnapshotViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BlockCloseRepository,
) : ViewModel() {
    private val snapshotId: Long = checkNotNull(savedStateHandle["snapshotId"])
    private val _uiState = MutableStateFlow(SnapshotUiState())
    val uiState: StateFlow<SnapshotUiState> = _uiState

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val s = repository.getSnapshot(snapshotId)
            val changed = s != null && repository.historyChangedSince(snapshotId)
            _uiState.value = SnapshotUiState(loading = false, summary = s, historyChanged = changed)
        }
    }

    /** Reabertura manual: só acontece quando o usuário confirma. */
    fun refresh() {
        viewModelScope.launch {
            repository.refreshSnapshot(snapshotId)
            load()
        }
    }
}

@HiltViewModel
class BlockHistoryViewModel @Inject constructor(repository: BlockCloseRepository) : ViewModel() {
    val snapshots: StateFlow<List<SnapshotHeader>?> = repository.observeSnapshots()
        .map { it as List<SnapshotHeader>? }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
