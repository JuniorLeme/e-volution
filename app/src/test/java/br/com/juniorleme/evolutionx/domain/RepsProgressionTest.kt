package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.block.BlockClassifier
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.progression.RepsProgression
import br.com.juniorleme.evolutionx.domain.progression.RepsProgressionResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepsProgressionTest {
    private var id = 0L
    private fun work(r: Int) = LoggedSet(++id, 1, "e", id.toInt(), SetType.WORK, null, r, 0)

    @Test fun maisUmaRepeticaoPorSerie() {
        val r = RepsProgression.suggest(listOf(work(8), work(7), work(6)), 3, 6, 12)
        assertEquals(RepsProgressionResult.AddRep(listOf(9, 8, 7)), r)
    }

    @Test fun nuncaPassaDoTopo() {
        val r = RepsProgression.suggest(listOf(work(12), work(11)), 2, 6, 12)
        assertEquals(RepsProgressionResult.AddRep(listOf(12, 12)), r)
    }

    @Test fun todasNoTopoPedeVariacaoMaisDificil() {
        assertEquals(RepsProgressionResult.TopReached, RepsProgression.suggest(listOf(work(12), work(12)), 2, 6, 12))
    }

    @Test fun semHistoricoNaoSugere() {
        assertEquals(RepsProgressionResult.NoHistory, RepsProgression.suggest(emptyList(), 3, 6, 12))
    }

    @Test fun serieFaltandoRepeteAUltima() {
        val r = RepsProgression.suggest(listOf(work(8)), 3, 6, 12) as RepsProgressionResult.AddRep
        assertEquals(listOf(9, 9, 9), r.targetReps)
    }

    @Test fun cargaExtraNaoEntraNaComparacaoSoReps() {
        val pts = listOf(
            WorkSetPoint(1, "p", 1, 1, 1, 10.0, 10, true),
            WorkSetPoint(2, "p", 2, 2, 1, 15.0, 12, true),
        )
        val stats = BlockClassifier.statsFrom(pts, mapOf("p" to "Flexão")).single()
        assertNull(stats.bestLoadKg)
        assertNull(stats.best1RmKg)
        assertEquals(22, stats.totalReps)
    }
}
