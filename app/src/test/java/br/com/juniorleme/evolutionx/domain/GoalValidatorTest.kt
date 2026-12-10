package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.domain.goal.GoalError
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.goal.GoalValidator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class GoalValidatorTest {
    private val today = LocalDate.of(2026, 12, 10)
    private fun load(name: String = "Meta", ex: String? = "sup", w: Double? = 100.0, r: Int? = 5, d: LocalDate? = today) =
        Goal(0, GoalType.LOAD_REPS, name, ex, w, r, null, null, null, d, today)

    @Test fun cargaValidaNaoTemErros() = assertEquals(emptySet<GoalError>(), GoalValidator.validate(load(), today))

    @Test fun cargaComVariosErros() {
        val e = GoalValidator.validate(load(name = " ", ex = null, w = 0.0, r = 0, d = null), today)
        assertEquals(
            setOf(GoalError.NAME_REQUIRED, GoalError.EXERCISE_REQUIRED, GoalError.LOAD_INVALID, GoalError.REPS_INVALID, GoalError.DEADLINE_REQUIRED),
            e,
        )
    }

    @Test fun prazoNoPassadoEhRecusado() =
        assertEquals(setOf(GoalError.DEADLINE_PAST), GoalValidator.validate(load(d = today.minusDays(1)), today))

    @Test fun frequenciaDeUmASete() {
        fun f(n: Int?) = Goal(0, GoalType.WEEKLY_FREQUENCY, "F", weeklyTarget = n, createdOn = today)
        assertEquals(emptySet<GoalError>(), GoalValidator.validate(f(3), today))
        assertEquals(setOf(GoalError.WEEKLY_INVALID), GoalValidator.validate(f(0), today))
        assertEquals(setOf(GoalError.WEEKLY_INVALID), GoalValidator.validate(f(8), today))
    }

    @Test fun pesoPrecisaDeAtualEDesejadoDiferentes() {
        fun p(t: Double?, s: Double?, d: LocalDate? = null) =
            Goal(0, GoalType.BODY_WEIGHT, "P", targetWeightKg = t, startWeightKg = s, deadline = d, createdOn = today)
        assertEquals(emptySet<GoalError>(), GoalValidator.validate(p(78.0, 80.2), today))
        assertEquals(setOf(GoalError.SAME_WEIGHT), GoalValidator.validate(p(80.0, 80.0), today))
        assertEquals(setOf(GoalError.TARGET_WEIGHT_INVALID), GoalValidator.validate(p(5.0, 80.0), today))
        assertEquals(setOf(GoalError.CURRENT_WEIGHT_INVALID), GoalValidator.validate(p(78.0, null), today))
        assertEquals(setOf(GoalError.DEADLINE_PAST), GoalValidator.validate(p(78.0, 80.0, today.minusDays(1)), today))
    }
}
