package br.com.juniorleme.evolutionx.data

import br.com.juniorleme.evolutionx.data.reminder.ReminderScheduler
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderSchedulerTest {
    private val ten = LocalTime.of(10, 0)

    @Test fun mensalNoMesmoMesQuandoODiaAindaNaoPassou() {
        // 20/12 às 08h, alvo dia 28 às 10h
        val now = LocalDateTime.of(2026, 12, 20, 8, 0)
        assertEquals(Duration.ofDays(8).plusHours(2), ReminderScheduler.delayUntilNextMonthDay(now, 28, ten))
    }

    @Test fun mensalVaiParaOMesSeguinteQuandoJaPassou() {
        val now = LocalDateTime.of(2026, 12, 10, 9, 0)
        // próximo dia 1 às 10h: 01/01/2027
        assertEquals(Duration.between(now, LocalDateTime.of(2027, 1, 1, 10, 0)), ReminderScheduler.delayUntilNextMonthDay(now, 1, ten))
    }

    @Test fun mensalNoInstanteExatoVaiParaOMesSeguinte() {
        val now = LocalDateTime.of(2026, 3, 1, 10, 0)
        assertEquals(Duration.between(now, LocalDateTime.of(2026, 4, 1, 10, 0)), ReminderScheduler.delayUntilNextMonthDay(now, 1, ten))
    }

    @Test fun mensalLimitaODiaA28ParaFevereiro() {
        val now = LocalDateTime.of(2026, 2, 1, 0, 0)
        assertEquals(Duration.between(now, LocalDateTime.of(2026, 2, 28, 10, 0)), ReminderScheduler.delayUntilNextMonthDay(now, 31, ten))
    }

    @Test fun mensalViraOAno() {
        val now = LocalDateTime.of(2026, 12, 15, 12, 0)
        assertEquals(Duration.between(now, LocalDateTime.of(2027, 1, 1, 10, 0)), ReminderScheduler.delayUntilNextMonthDay(now, 1, ten))
    }

    @Test fun semanalContinuaFuncionando() {
        val monday = LocalDateTime.of(2026, 12, 7, 9, 0) // segunda
        assertEquals(Duration.ofDays(7).minusHours(1), ReminderScheduler.delayUntil(monday, DayOfWeek.MONDAY, LocalTime.of(8, 0)))
    }
}
