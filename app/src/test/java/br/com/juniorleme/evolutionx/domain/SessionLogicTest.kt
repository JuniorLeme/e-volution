package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.SetType
import br.com.juniorleme.evolutionx.domain.session.Queue
import br.com.juniorleme.evolutionx.domain.session.SessionMetrics
import br.com.juniorleme.evolutionx.domain.session.SetPrefill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionLogicTest {
    private fun set(n: Int, type: SetType, w: Double?, r: Int) =
        LoggedSet(n.toLong(), 1, "x", n, type, w, r, 0)

    @Test fun filaGiraAbcA() {
        assertEquals(1, Queue.next(0, 3))
        assertEquals(2, Queue.next(1, 3))
        assertEquals(0, Queue.next(2, 3))
        assertEquals(0, Queue.next(0, 1))
        assertEquals(0, Queue.next(5, 0))
    }

    @Test fun volumeIgnoraAquecimento() {
        val sets = listOf(set(1, SetType.WARMUP, 20.0, 10), set(2, SetType.WORK, 60.0, 10), set(3, SetType.WORK, 60.0, 8))
        assertEquals(1080.0, SessionMetrics.volumeKg(sets), 0.0)
        assertEquals(2, SessionMetrics.workSets(sets).size)
    }

    @Test fun preenchimentoUsaUltimaSessao() {
        val prev = listOf(set(1, SetType.WORK, 60.0, 10), set(2, SetType.WORK, 62.5, 9))
        val rows = SetPrefill.drafts(0, 3, 8, MetricType.LOAD_REPS, prev)
        assertEquals(listOf(60.0, 62.5, 62.5), rows.map { it.weightKg })
        assertEquals(listOf(10, 9, 9), rows.map { it.reps })
    }

    @Test fun semHistoricoUsaRepsMinimasESemCarga() {
        val rows = SetPrefill.drafts(1, 2, 8, MetricType.LOAD_REPS, emptyList())
        assertEquals(listOf(SetType.WARMUP, SetType.WORK, SetType.WORK), rows.map { it.type })
        assertNull(rows[1].weightKg)
        assertEquals(8, rows[1].reps)
    }

    @Test fun somenteRepsNuncaTemCarga() {
        val prev = listOf(set(1, SetType.WORK, 10.0, 12))
        val rows = SetPrefill.drafts(0, 1, 8, MetricType.REPS_ONLY, prev)
        assertNull(rows[0].weightKg)
        assertEquals(12, rows[0].reps)
    }
}
