package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.rest.RestTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestTimerTest {
    @Test fun iniciaComTempoPadrao() {
        val t = RestTimer.start(now = 1_000, seconds = 120)
        assertEquals(120_000, t.remainingMillis(1_000))
        assertEquals(120_000, t.totalMillis)
        assertFalse(t.isFinished(1_000))
    }

    @Test fun contaRegressivaEFinaliza() {
        val t = RestTimer.start(0, 60)
        assertEquals(30_000, t.remainingMillis(30_000))
        assertTrue(t.isFinished(60_000))
        assertEquals(0, t.remainingMillis(90_000))
    }

    @Test fun ajustaMaisEMenosQuinzeSegundos() {
        val t = RestTimer.start(0, 60)
        val mais = t.adjust(15, now = 10_000)
        assertEquals(65_000, mais.remainingMillis(10_000))
        assertEquals(75_000, mais.totalMillis)
        val menos = t.adjust(-15, now = 10_000)
        assertEquals(35_000, menos.remainingMillis(10_000))
    }

    @Test fun ajusteNegativoNuncaPassaDeZero() {
        val t = RestTimer.start(0, 10).adjust(-15, now = 5_000)
        assertEquals(0, t.remainingMillis(5_000))
        assertTrue(t.isFinished(5_000))
    }

    @Test fun reiniciarSubstituiOTemporizador() {
        val first = RestTimer.start(0, 90)
        val second = RestTimer.start(50_000, 90)
        assertEquals(90_000, second.remainingMillis(50_000))
        assertTrue(first.remainingMillis(50_000) < second.remainingMillis(50_000))
    }
}
