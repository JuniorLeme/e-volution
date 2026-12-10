package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.progression.DoubleProgression
import br.com.juniorleme.evolutionx.domain.progression.ProgressionResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubleProgressionTest {
    private var id = 0L
    private fun work(w: Double?, r: Int) = LoggedSet(++id, 1, "e", id.toInt(), SetType.WORK, w, r, 0)
    private fun warm(w: Double, r: Int) = LoggedSet(++id, 1, "e", id.toInt(), SetType.WARMUP, w, r, 0)

    @Test fun topoEmTodasAsSeriesSobeUmIncremento() {
        val r = DoubleProgression.suggest(listOf(work(80.0, 12), work(80.0, 12), work(80.0, 12)), 3, 12, 2.5)
        assertEquals(ProgressionResult.Increase(80.0, 82.5), r)
        assertEquals(2.5, (r as ProgressionResult.Increase).deltaKg, 1e-9)
    }

    @Test fun umaSerieAbaixoDoTopoMantem() {
        val r = DoubleProgression.suggest(listOf(work(80.0, 12), work(80.0, 11), work(80.0, 10)), 3, 12, 2.5)
        assertEquals(ProgressionResult.Hold(80.0), r)
    }

    @Test fun semHistoricoNaoSugere() {
        assertEquals(ProgressionResult.NoHistory, DoubleProgression.suggest(emptyList(), 3, 12, 2.5))
    }

    @Test fun aquecimentoEhIgnorado() {
        val r = DoubleProgression.suggest(listOf(warm(40.0, 12), work(80.0, 12), work(80.0, 12)), 2, 12, 2.5)
        assertEquals(ProgressionResult.Increase(80.0, 82.5), r)
        // Só aquecimento: sem histórico de trabalho.
        assertEquals(ProgressionResult.NoHistory, DoubleProgression.suggest(listOf(warm(40.0, 12)), 2, 12, 2.5))
    }

    @Test fun seriesFaltandoMantem() {
        val r = DoubleProgression.suggest(listOf(work(80.0, 12), work(80.0, 12)), 3, 12, 2.5)
        assertEquals(ProgressionResult.Hold(80.0), r)
    }

    @Test fun repeticoesAcimaDoTopoContam() {
        val r = DoubleProgression.suggest(listOf(work(60.0, 13), work(60.0, 12)), 2, 12, 5.0)
        assertEquals(ProgressionResult.Increase(60.0, 65.0), r)
    }

    @Test fun incrementoIrregularVoltaParaAGrade() {
        assertEquals(82.5, DoubleProgression.nextValidLoad(81.0, 2.5), 1e-9)
        assertEquals(85.0, DoubleProgression.nextValidLoad(82.5, 2.5), 1e-9)
        assertEquals(12.0, DoubleProgression.nextValidLoad(10.0, 2.0), 1e-9)
    }

    @Test fun incrementoZeroOuSemCargaNaoSobe() {
        assertTrue(DoubleProgression.suggest(listOf(work(80.0, 12)), 1, 12, 0.0) is ProgressionResult.Hold)
        assertEquals(ProgressionResult.NoHistory, DoubleProgression.suggest(listOf(work(null, 12)), 1, 12, 2.5))
        assertEquals(ProgressionResult.NoHistory, DoubleProgression.suggest(listOf(work(0.0, 12)), 1, 12, 2.5))
    }

    @Test fun faixaMinimaIgualAoTopo() {
        val r = DoubleProgression.suggest(listOf(work(100.0, 5), work(100.0, 5)), 2, 5, 2.5)
        assertEquals(ProgressionResult.Increase(100.0, 102.5), r)
    }
}
