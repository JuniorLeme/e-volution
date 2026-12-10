package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import br.com.juniorleme.evolutionx.domain.session.SessionRules
import br.com.juniorleme.evolutionx.domain.session.SessionRules.StaleAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRulesTest {
    private val hour = 60 * 60 * 1000L

    @Test fun sessaoRecenteContinuaAberta() {
        assertEquals(StaleAction.KEEP_OPEN, SessionRules.staleAction(0, 6 * hour, hasAnySets = true))
        assertEquals(StaleAction.KEEP_OPEN, SessionRules.staleAction(0, hour, hasAnySets = false))
    }

    @Test fun maisDeSeisHorasComSeriesViraIncompleta() {
        assertEquals(StaleAction.CLOSE_INCOMPLETE, SessionRules.staleAction(0, 6 * hour + 1, hasAnySets = true))
    }

    @Test fun maisDeSeisHorasSemSeriesEhDescartada() {
        assertEquals(StaleAction.DISCARD, SessionRules.staleAction(0, 7 * hour, hasAnySets = false))
    }

    @Test fun todosExerciciosFeitosEhCompleta() {
        val a = SessionRules.analyze(listOf(3, 2, 4), warmupSets = 1)
        assertEquals(SessionStatus.COMPLETED, a.status)
        assertEquals(3, a.completedExercises)
        assertEquals(0, a.skippedExercises)
        assertEquals(10, a.preservedSets)
        assertTrue(a.countsForQueue)
        assertFalse(a.isPartial)
    }

    @Test fun exerciciosPulados() {
        val a = SessionRules.analyze(listOf(3, 0, 0, 2))
        assertEquals(SessionStatus.PARTIAL, a.status)
        assertEquals(2, a.completedExercises)
        assertEquals(2, a.skippedExercises)
        assertEquals(5, a.preservedSets)
        assertTrue(a.countsForQueue)
        assertTrue(a.isPartial)
    }

    @Test fun semSeriesDeTrabalhoDescartaENaoContaParaAFila() {
        val a = SessionRules.analyze(listOf(0, 0))
        assertTrue(a.shouldDiscard)
        assertFalse(a.countsForQueue)
    }
}
