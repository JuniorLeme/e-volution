package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.history.Frequency
import br.com.juniorleme.evolutionx.domain.history.SessionListItem
import br.com.juniorleme.evolutionx.domain.history.VolumeGrouping
import br.com.juniorleme.evolutionx.domain.history.WeeklyVolume
import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FrequencyTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private fun ms(d: LocalDate, hour: Int = 10) = d.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
    private fun item(id: Long, d: LocalDate, status: SessionStatus, hour: Int = 10) =
        SessionListItem(id, "T", false, null, ms(d, hour), ms(d, hour) + 1000, status, 3)

    @Test fun gradeComecaNaSegundaEPreencheComNulos() {
        val grid = Frequency.monthGrid(YearMonth.of(2026, 12), emptyList(), zone)
        // 1/12/2026 é terça-feira: uma célula vazia antes.
        assertNull(grid[0])
        assertEquals(LocalDate.of(2026, 12, 1), grid[1]!!.date)
        assertEquals(0, grid.size % 7)
    }

    @Test fun diaUsaMelhorEstadoDasSessoes() {
        val d = LocalDate.of(2026, 12, 3)
        val grid = Frequency.monthGrid(
            YearMonth.of(2026, 12),
            listOf(item(1, d, SessionStatus.INCOMPLETE), item(2, d, SessionStatus.PARTIAL, 18)),
            zone,
        )
        val day = grid.filterNotNull().first { it.date == d }
        assertEquals(2, day.sessions.size)
        assertEquals(SessionStatus.PARTIAL, day.status)
    }

    @Test fun sessaoEmAndamentoNaoContaNoCalendario() {
        val d = LocalDate.of(2026, 12, 3)
        assertEquals(0, Frequency.trainedDays(YearMonth.of(2026, 12), listOf(item(1, d, SessionStatus.IN_PROGRESS)), zone))
        assertEquals(1, Frequency.trainedDays(YearMonth.of(2026, 12), listOf(item(1, d, SessionStatus.COMPLETED)), zone))
    }

    @Test fun inicioDaSemanaEhSegunda() {
        assertEquals(LocalDate.of(2026, 12, 7), Frequency.weekStart(LocalDate.of(2026, 12, 13)))
        assertEquals(LocalDate.of(2026, 12, 7), Frequency.weekStart(LocalDate.of(2026, 12, 7)))
    }

    private var n = 0L
    private fun p(d: LocalDate, w: Double?, r: Int, muscle: String, family: String, repsOnly: Boolean = false) =
        WorkSetPoint(++n, "e$n", 1, ms(d), 1, w, r, repsOnly, muscle, family)

    @Test fun volumeSemanalPorGrupoContaSeriesEForaDaSemanaNaoEntra() {
        val mon = LocalDate.of(2026, 12, 7)
        val pts = listOf(
            p(mon, 100.0, 5, "CHEST", "supino"), p(mon.plusDays(2), 80.0, 10, "CHEST", "supino"),
            p(mon.plusDays(3), 50.0, 10, "BACK", "remada"),
            p(mon.plusDays(7), 50.0, 10, "BACK", "remada"), // semana seguinte
            p(mon.minusDays(1), 50.0, 10, "BACK", "remada"), // domingo anterior
        )
        val rows = WeeklyVolume.compute(pts, mon, VolumeGrouping.MUSCLE, zone)
        assertEquals(listOf("CHEST", "BACK"), rows.map { it.key })
        assertEquals(2, rows[0].workSets)
        assertEquals(100.0 * 5 + 80.0 * 10, rows[0].tonnageKg!!, 0.0)
        assertEquals(1, rows[1].workSets)
    }

    @Test fun tonelagemSoParaExerciciosComCarga() {
        val mon = LocalDate.of(2026, 12, 7)
        val pts = listOf(p(mon, null, 15, "CHEST", "flexao", repsOnly = true))
        val rows = WeeklyVolume.compute(pts, mon, VolumeGrouping.FAMILY, zone)
        assertEquals(1, rows[0].workSets)
        assertNull(rows[0].tonnageKg)
    }
}
