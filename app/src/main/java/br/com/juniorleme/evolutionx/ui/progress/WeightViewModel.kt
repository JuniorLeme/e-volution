package br.com.juniorleme.evolutionx.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.repository.BodyWeightRepository
import br.com.juniorleme.evolutionx.domain.weight.BodyWeight
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import br.com.juniorleme.evolutionx.domain.weight.WeightPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeightUiState(
    val loading: Boolean = true,
    val entries: List<WeightEntry> = emptyList(),
    val current: WeightEntry? = null,
    val averageKg: Double? = null,
    val series: List<WeightPoint> = emptyList(),
)

@HiltViewModel
class WeightViewModel @Inject constructor(private val repository: BodyWeightRepository) : ViewModel() {
    val uiState: StateFlow<WeightUiState> = repository.observeEntries().map { entries ->
        WeightUiState(
            loading = false,
            entries = entries,
            current = BodyWeight.current(entries),
            averageKg = BodyWeight.movingAverage(entries, LocalDate.now()),
            series = BodyWeight.series(entries),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WeightUiState())

    /** Devolve falso se o texto não é um peso válido; a tela mantém o painel aberto. */
    fun save(id: Long?, text: String, date: LocalDate): Boolean {
        val kg = BodyWeight.parse(text) ?: return false
        viewModelScope.launch {
            if (id == null) repository.add(date, kg) else repository.update(id, date, kg)
        }
        return true
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}
