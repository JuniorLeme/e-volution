package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.weight.BodyWeight
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BodyWeightTest {
    private val d = LocalDate.of(2026, 12, 10)
    private fun e(id: Long, day: Long, kg: Double) = WeightEntry(id, d.minusDays(day), kg)

    @Test fun mediaDosRegistrosDisponiveisNaJanela() {
        val list = listOf(e(1, 0, 80.0), e(2, 3, 82.0), e(3, 6, 81.0))
        assertEquals(81.0, BodyWeight.movingAverage(list, d)!!, 1e-9)
    }

    @Test fun registroForaDosSeteDiasNaoEntra() {
        val list = listOf(e(1, 0, 80.0), e(2, 7, 100.0))
        assertEquals(80.0, BodyWeight.movingAverage(list, d)!!, 1e-9)
    }

    @Test fun semRegistrosNaJanelaNaoHaMedia() {
        assertNull(BodyWeight.movingAverage(listOf(e(1, 10, 80.0)), d))
        assertNull(BodyWeight.movingAverage(emptyList(), d))
    }

    @Test fun umUnicoRegistroEhAPropriaMedia() {
        assertEquals(79.5, BodyWeight.movingAverage(listOf(e(1, 0, 79.5)), d)!!, 1e-9)
    }

    @Test fun registrosFuturosNaoContam() {
        val list = listOf(e(1, 0, 80.0), e(2, -1, 90.0))
        assertEquals(80.0, BodyWeight.movingAverage(list, d)!!, 1e-9)
    }

    @Test fun pesoAtualEhOMaisRecente() {
        val list = listOf(e(1, 5, 82.0), e(2, 0, 80.0), e(3, 0, 79.5))
        assertEquals(3L, BodyWeight.current(list)!!.id)
        assertNull(BodyWeight.current(emptyList()))
    }

    @Test fun serieOrdenadaPorDataComMediaPropria() {
        val s = BodyWeight.series(listOf(e(2, 0, 80.0), e(1, 2, 82.0)))
        assertEquals(listOf(82.0, 80.0), s.map { it.weightKg })
        assertEquals(82.0, s[0].averageKg, 1e-9)
        assertEquals(81.0, s[1].averageKg, 1e-9)
    }

    @Test fun parseAceitaVirgulaEPonto() {
        assertEquals(80.5, BodyWeight.parse("80,5")!!, 0.0)
        assertEquals(80.5, BodyWeight.parse(" 80.5 ")!!, 0.0)
        assertNull(BodyWeight.parse(""))
        assertNull(BodyWeight.parse("abc"))
        assertNull(BodyWeight.parse("5"))
        assertNull(BodyWeight.parse("999"))
    }
}
