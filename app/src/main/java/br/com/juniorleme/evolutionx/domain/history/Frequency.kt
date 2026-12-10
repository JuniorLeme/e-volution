package br.com.juniorleme.evolutionx.domain.history

import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/** Dia do calendário com as sessões encerradas nele. */
data class CalendarDay(val date: LocalDate, val sessions: List<SessionListItem>) {
    /** Melhor estado do dia: completo > parcial > incompleto. */
    val status: SessionStatus? = sessions.map { it.status }.minByOrNull { rank(it) }

    private fun rank(s: SessionStatus) = when (s) {
        SessionStatus.COMPLETED -> 0
        SessionStatus.PARTIAL -> 1
        SessionStatus.INCOMPLETE -> 2
        SessionStatus.IN_PROGRESS -> 3
    }
}

object Frequency {
    /** Células do mês, começando na segunda-feira; null preenche dias fora do mês. */
    fun monthGrid(month: YearMonth, items: List<SessionListItem>, zone: ZoneId): List<CalendarDay?> {
        val byDay = items.filter { it.status != SessionStatus.IN_PROGRESS }
            .groupBy { Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate() }
        val leading = month.atDay(1).dayOfWeek.value - DayOfWeek.MONDAY.value
        val cells = MutableList<CalendarDay?>(leading) { null }
        for (d in 1..month.lengthOfMonth()) {
            val date = month.atDay(d)
            cells += CalendarDay(date, (byDay[date] ?: emptyList()).sortedBy { it.startedAt })
        }
        while (cells.size % 7 != 0) cells += null
        return cells
    }

    fun trainedDays(month: YearMonth, items: List<SessionListItem>, zone: ZoneId): Int =
        monthGrid(month, items, zone).count { it != null && it.sessions.isNotEmpty() }

    fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
}
