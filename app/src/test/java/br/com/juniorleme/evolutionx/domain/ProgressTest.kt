package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.progress.ChartMetric
import br.com.juniorleme.evolutionx.domain.progress.ChartPeriod
import br.com.juniorleme.evolutionx.domain.progress.OneRepMax
import br.com.juniorleme.evolutionx.domain.progress.PrDetector
import br.com.juniorleme.evolutionx.domain.progress.ProgressSeries
import br.com.juniorleme.evolutionx.domain.progress.RecordType
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressTest {
    private var id = 0L
    private fun p(session: Long, t: Long, w: Double?, r: Int, ex: String = "e", repsOnly: Boolean = false, n: Int = 1) =
        WorkSetPoint(++id, ex, session, t, n, w, r, repsOnly)

    @Test fun epley() {
        assertEquals(100 * (1 + 10 / 30.0), OneRepMax.estimate(100.0, 10)!!, 1e-9)
        assertEquals(60 * (1 + 12 / 30.0), OneRepMax.estimate(60.0, 12)!!, 1e-9)
    }

    @Test fun ignoraAcimaDeDozeRepeticoesECargaInvalida() {
        assertNull(OneRepMax.estimate(50.0, 13))
        assertNull(OneRepMax.estimate(null, 8))
        assertNull(OneRepMax.estimate(0.0, 8))
        assertNull(OneRepMax.estimate(50.0, 0))
    }

    @Test fun primeiraSerieNaoEhRecorde() {
        assertEquals(emptySet<RecordType>(), PrDetector.check(emptyList(), p(1, 1, 100.0, 5)))
    }

    @Test fun detectaRecordeDeCargaEDe1Rm() {
        val prior = listOf(p(1, 1, 80.0, 8))
        assertEquals(setOf(RecordType.LOAD, RecordType.ONE_RM), PrDetector.check(prior, p(2, 2, 85.0, 8)))
        assertEquals(setOf(RecordType.ONE_RM), PrDetector.check(prior, p(2, 2, 80.0, 10)))
        assertEquals(emptySet<RecordType>(), PrDetector.check(prior, p(2, 2, 70.0, 8)))
    }

    @Test fun somenteRepsUsaRepeticoes() {
        val prior = listOf(p(1, 1, null, 10, repsOnly = true))
        assertEquals(setOf(RecordType.REPS), PrDetector.check(prior, p(2, 2, null, 12, repsOnly = true)))
        assertEquals(emptySet<RecordType>(), PrDetector.check(prior, p(2, 2, null, 9, repsOnly = true)))
    }

    @Test fun contaExerciciosComRecordeNaSessao() {
        val all = listOf(
            p(1, 100, 80.0, 8, "a"), p(1, 100, 50.0, 8, "b"),
            p(2, 200, 85.0, 8, "a"), p(2, 200, 40.0, 8, "b"),
        )
        assertEquals(0, PrDetector.recordsInSession(all, 1))
        assertEquals(1, PrDetector.recordsInSession(all, 2))
        assertEquals(1, PrDetector.recordsSince(all, 150))
    }

    @Test fun serieAgregaPorSessaoESeparaTotais() {
        val s = ProgressSeries.bySession(listOf(p(1, 10, 60.0, 10), p(1, 10, 65.0, 8, n = 2), p(2, 20, 70.0, 6)))
        assertEquals(2, s.size)
        assertEquals(65.0, s[0].maxLoadKg!!, 0.0)
        assertEquals(18, s[0].totalReps)
        assertEquals(10, s[0].maxReps)
    }

    @Test fun periodoFiltraPorData() {
        val day = 86_400_000L
        val s = ProgressSeries.bySession(listOf(p(1, 0, 60.0, 10), p(2, 40 * day, 62.0, 10)))
        assertEquals(1, ProgressSeries.filter(s, ChartPeriod.ONE_MONTH, 41 * day).size)
        assertEquals(2, ProgressSeries.filter(s, ChartPeriod.ALL, 41 * day).size)
    }

    @Test fun ultimaEvolucao() {
        val s = ProgressSeries.bySession(listOf(p(1, 10, 60.0, 10), p(2, 20, 65.0, 10), p(3, 30, 62.0, 10)))
        val e = ProgressSeries.lastEvolution(s, ChartMetric.MAX_LOAD)
        assertNotNull(e)
        assertEquals(5.0, e!!.deltaValue, 0.0)
        assertEquals(20L, e.atMillis)
    }
}
