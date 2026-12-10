package br.com.juniorleme.evolutionx.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.history.CalendarDay
import br.com.juniorleme.evolutionx.domain.history.Frequency
import br.com.juniorleme.evolutionx.domain.history.VolumeGrouping
import br.com.juniorleme.evolutionx.domain.history.VolumeRow
import br.com.juniorleme.evolutionx.domain.history.WeeklyVolume
import br.com.juniorleme.evolutionx.domain.repository.ProgressRepository
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class FrequencyUiState(
    val loading: Boolean = true,
    val month: YearMonth = YearMonth.now(),
    val cells: List<CalendarDay?> = emptyList(),
    val trainedDays: Int = 0,
    val weekStart: LocalDate = Frequency.weekStart(LocalDate.now()),
    val grouping: VolumeGrouping = VolumeGrouping.MUSCLE,
    val showTonnage: Boolean = false,
    val volume: List<VolumeRow> = emptyList(),
    val hasAnySession: Boolean = false,
)

@HiltViewModel
class FrequencyViewModel @Inject constructor(
    sessions: SessionRepository,
    progress: ProgressRepository,
) : ViewModel() {
    private val zone: ZoneId = ZoneId.systemDefault()
    private data class Nav(
        val month: YearMonth,
        val week: LocalDate,
        val grouping: VolumeGrouping,
        val tonnage: Boolean,
    )

    private val nav = MutableStateFlow(Nav(YearMonth.now(), Frequency.weekStart(LocalDate.now()), VolumeGrouping.MUSCLE, false))

    val uiState: StateFlow<FrequencyUiState> = combine(sessions.observeHistory(), progress.observeAllWorkSets(), nav) { history, points, n ->
        FrequencyUiState(
            loading = false,
            month = n.month,
            cells = Frequency.monthGrid(n.month, history, zone),
            trainedDays = Frequency.trainedDays(n.month, history, zone),
            weekStart = n.week,
            grouping = n.grouping,
            showTonnage = n.tonnage,
            volume = WeeklyVolume.compute(points, n.week, n.grouping, zone),
            hasAnySession = history.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FrequencyUiState())

    fun shiftMonth(delta: Long) = nav.update { it.copy(month = it.month.plusMonths(delta)) }
    fun shiftWeek(delta: Long) = nav.update { it.copy(week = it.week.plusWeeks(delta)) }
    fun setGrouping(g: VolumeGrouping) = nav.update { it.copy(grouping = g) }
    fun setTonnage(on: Boolean) = nav.update { it.copy(tonnage = on) }
}
