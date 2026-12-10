package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.block.BlockClassifier
import br.com.juniorleme.evolutionx.domain.block.BlockSummary
import br.com.juniorleme.evolutionx.domain.block.BlockSummaryBuilder
import br.com.juniorleme.evolutionx.domain.block.Classification
import br.com.juniorleme.evolutionx.domain.block.ExerciseBlockStats
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BlockClassifierTest {
    private fun s(
        id: String = "e", sessions: Int = 3, load: Double? = 80.0, rm: Double? = 100.0, reps: Int = 100, repsOnly: Boolean = false,
    ) = ExerciseBlockStats(id, id, repsOnly, sessions, load, rm, reps)

    private fun cls(cur: ExerciseBlockStats, prev: ExerciseBlockStats?) = BlockClassifier.compare(cur, prev).classification

    @Test fun oneRmAcimaDeUmPorCentoEvoluiu() = assertEquals(Classification.EVOLVED, cls(s(rm = 101.5), s()))
    @Test fun oneRmAbaixoDeMenosUmPorCentoRegrediu() = assertEquals(Classification.REGRESSED, cls(s(rm = 98.5), s()))

    @Test fun estavelComRepsAcimaDeCincoEvoluiu() =
        assertEquals(Classification.EVOLVED, cls(s(rm = 100.5, reps = 106), s()))

    @Test fun estavelSemMaisRepsEstagnou() =
        assertEquals(Classification.STAGNATED, cls(s(rm = 100.5, reps = 102), s()))

    @Test fun exatamenteUmPorCentoEhEstavel() =
        assertEquals(Classification.STAGNATED, cls(s(rm = 101.0), s()))

    @Test fun oneRmTemPrioridadeSobreReps() =
        assertEquals(Classification.REGRESSED, cls(s(rm = 95.0, reps = 200), s()))

    @Test fun poucasSessoesDaDadosInsuficientes() {
        assertEquals(Classification.INSUFFICIENT_DATA, cls(s(sessions = 1), s()))
        assertEquals(Classification.INSUFFICIENT_DATA, cls(s(), s(sessions = 1)))
    }

    @Test fun semBlocoAnteriorSemComparacao() = assertEquals(Classification.NO_COMPARISON, cls(s(), null))

    @Test fun poucasSessoesPesaMaisQueSemComparacao() =
        assertEquals(Classification.INSUFFICIENT_DATA, cls(s(sessions = 1), null))

    @Test fun somenteRepsComparaTotais() {
        val prev = s(load = null, rm = null, reps = 90, repsOnly = true)
        assertEquals(Classification.EVOLVED, cls(s(load = null, rm = null, reps = 102, repsOnly = true), prev))
        assertEquals(Classification.STAGNATED, cls(s(load = null, rm = null, reps = 92, repsOnly = true), prev))
        assertEquals(Classification.REGRESSED, cls(s(load = null, rm = null, reps = 80, repsOnly = true), prev))
        val c = BlockClassifier.compare(s(load = null, rm = null, reps = 102, repsOnly = true), prev)
        assertNull(c.loadDeltaPct); assertNull(c.oneRmDeltaPct)
        assertEquals(13.33, c.repsDeltaPct!!, 0.01)
    }

    @Test fun semOneRmDeixaInsuficiente() =
        assertEquals(Classification.INSUFFICIENT_DATA, cls(s(rm = null), s()))

    @Test fun nuncaCompararExerciciosDiferentes() =
        assertEquals(Classification.NO_COMPARISON, cls(s(id = "a"), s(id = "b")))

    @Test fun exemploDaEspecificacao() {
        val c = BlockClassifier.compare(s(load = 82.5, rm = 110.0, reps = 104), s(load = 80.0, rm = 101.3, reps = 96))
        assertEquals(3.1, c.loadDeltaPct!!, 0.05)
        assertEquals(8.6, c.oneRmDeltaPct!!, 0.05)
        assertEquals(8.3, c.repsDeltaPct!!, 0.05)
        assertEquals(Classification.EVOLVED, c.classification)
    }

    @Test fun construtorUsaApenasOMesmoExercicio() {
        val header = BlockSummary(1, "P", 2, 2, 6, 0, null, 1, emptyList())
        val out = BlockSummaryBuilder.build(header, listOf(s(id = "a"), s(id = "c")), listOf(s(id = "a"), s(id = "b")))
        assertEquals(Classification.STAGNATED, out.results[0].comparison.classification)
        assertEquals(Classification.NO_COMPARISON, out.results[1].comparison.classification)
    }

    private var n = 0L
    private fun p(session: Long, w: Double?, r: Int, only: Boolean = false) =
        WorkSetPoint(++n, "e", session, session, 1, w, r, only)

    @Test fun agregaPorExercicio() {
        val stats = BlockClassifier.statsFrom(listOf(p(1, 100.0, 10), p(1, 100.0, 15), p(2, 105.0, 5)), mapOf("e" to "Supino"))
        val e = stats.single()
        assertEquals("Supino", e.name)
        assertEquals(2, e.sessionCount)
        assertEquals(105.0, e.bestLoadKg!!, 0.0)
        assertEquals(30, e.totalReps)
        // 15 reps não entra no 1RM; melhor é 105 × 5 ou 100 × 10.
        assertEquals(maxOf(105.0 * (1 + 5 / 30.0), 100.0 * (1 + 10 / 30.0)), e.best1RmKg!!, 1e-9)
    }
}
