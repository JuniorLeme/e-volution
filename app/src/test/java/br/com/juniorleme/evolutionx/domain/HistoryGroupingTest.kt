package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.history.HistoryGrouping
import br.com.juniorleme.evolutionx.domain.history.SessionListItem
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryGroupingTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private fun at(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
    private fun item(id: Long, t: Long) = SessionListItem(id, "A", false, null, t, t + 3_000_000, SessionStatus.COMPLETED, 10)

    @Test fun agrupaPorMesDoMaisRecenteParaOMaisAntigo() {
        val groups = HistoryGrouping.groupByMonth(
            listOf(item(1, at(2026, 11, 28)), item(2, at(2026, 12, 7)), item(3, at(2026, 12, 9))), zone,
        )
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), groups.map { it.month })
        assertEquals(listOf(3L, 2L), groups[0].sessions.map { it.id })
    }

    @Test fun duracaoNuncaNegativa() {
        val s = item(1, 1000).copy(finishedAt = 500)
        assertEquals(0, s.durationMillis)
    }
}
