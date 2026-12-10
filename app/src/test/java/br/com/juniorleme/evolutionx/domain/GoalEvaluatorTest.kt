package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.goal.Goal
import br.com.juniorleme.evolutionx.domain.goal.GoalEvaluator
import br.com.juniorleme.evolutionx.domain.goal.GoalState
import br.com.juniorleme.evolutionx.domain.goal.GoalType
import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalEvaluatorTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val created = LocalDate.of(2026, 12, 1) // terça-feira
    private val today = LocalDate.of(2026, 12, 10)
    private var n = 0L
    private fun ms(d: LocalDate) = d.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
    private fun set(session: Long, d: LocalDate, w: Double?, r: Int, ex: String = "sup") =
        WorkSetPoint(++n, ex, session, ms(d), 1, w, r, false)

    private fun loadGoal(deadline: LocalDate? = today.plusDays(10), archived: Boolean = false) =
        Goal(1, GoalType.LOAD_REPS, "Supino 100x5", "sup", 100.0, 5, null, null, null, deadline, created, archived)

    private fun eval(g: Goal, sets: List<WorkSetPoint> = emptyList(), w: List<WeightEntry> = emptyList(), t: LocalDate = today) =
        GoalEvaluator.evaluate(g, sets, w, t, zone)

    // --- carga × reps
    @Test fun produtoIgualOuMaiorDoQueOAlvoAtinge() {
        val s = eval(loadGoal(), listOf(set(1, created.plusDays(2), 125.0, 4))) // 500 = 100 × 5
        assertEquals(GoalState.ACHIEVED, s.state)
        assertEquals(created.plusDays(2), s.achievedOn)
        assertEquals(1f, s.progress, 0f)
    }

    @Test fun combinacoesDiferentesValemOMesmoProduto() {
        assertEquals(GoalState.ACHIEVED, eval(loadGoal(), listOf(set(1, created, 50.0, 10))).state)
    }

    @Test fun abaixoDoAlvoFicaEmAndamentoComProgresso() {
        val s = eval(loadGoal(), listOf(set(1, created.plusDays(1), 80.0, 5)))
        assertEquals(GoalState.IN_PROGRESS, s.state)
        assertEquals(0.8f, s.progress, 1e-6f)
        assertEquals(80.0, s.bestLoadKg!!, 0.0)
        assertEquals(5, s.bestReps)
    }

    @Test fun primeiraSerieQueAtingeDefineAData() {
        val s = eval(loadGoal(), listOf(set(2, created.plusDays(5), 110.0, 5), set(1, created.plusDays(3), 100.0, 5)))
        assertEquals(created.plusDays(3), s.achievedOn)
    }

    @Test fun serieAnteriorACriacaoNaoConta() {
        val s = eval(loadGoal(), listOf(set(1, created.minusDays(3), 200.0, 5)))
        assertEquals(GoalState.IN_PROGRESS, s.state)
    }

    @Test fun outroExercicioNaoConta() {
        assertEquals(GoalState.IN_PROGRESS, eval(loadGoal(), listOf(set(1, created, 200.0, 5, ex = "outro"))).state)
    }

    @Test fun prazoVencidoSemAtingirNaoEhFracassoMasMissed() {
        val s = eval(loadGoal(deadline = today.minusDays(1)), listOf(set(1, created, 50.0, 5)))
        assertEquals(GoalState.MISSED, s.state)
    }

    @Test fun atingidaDepoisDoPrazoAindaContaComoAtingida() {
        val s = eval(loadGoal(deadline = today.minusDays(1)), listOf(set(1, today, 100.0, 5)))
        assertEquals(GoalState.ACHIEVED, s.state)
    }

    @Test fun arquivadaTemPrioridade() {
        assertEquals(GoalState.ARCHIVED, eval(loadGoal(archived = true), listOf(set(1, created, 200.0, 5))).state)
    }

    @Test fun reavaliaAposEdicaoRetroativa() {
        val before = eval(loadGoal(), listOf(set(1, created, 100.0, 5)))
        val after = eval(loadGoal(), listOf(set(1, created, 100.0, 3)))
        assertEquals(GoalState.ACHIEVED, before.state)
        assertEquals(GoalState.IN_PROGRESS, after.state)
        assertNull(after.achievedOn)
    }

    // --- frequência semanal
    private fun freqGoal() = Goal(2, GoalType.WEEKLY_FREQUENCY, "3 por semana", weeklyTarget = 3, createdOn = created)

    @Test fun contaSessoesDistintasNaSemanaAtual() {
        // today = quinta 10/12; semana começa segunda 7/12
        val sets = listOf(
            set(1, LocalDate.of(2026, 12, 7), 50.0, 8), set(1, LocalDate.of(2026, 12, 7), 50.0, 8),
            set(2, LocalDate.of(2026, 12, 9), 50.0, 8),
        )
        val s = eval(freqGoal(), sets)
        assertEquals(2, s.weekDone)
        assertEquals(3, s.weekTarget)
        assertEquals(2 / 3f, s.progress, 1e-6f)
        assertEquals(GoalState.IN_PROGRESS, s.state)
    }

    @Test fun fechamentoDeSemanaRegistraAtingidaOuNao() {
        val sets = listOf(
            set(1, LocalDate.of(2026, 12, 1), 1.0, 1), set(2, LocalDate.of(2026, 12, 2), 1.0, 1), set(3, LocalDate.of(2026, 12, 4), 1.0, 1),
            set(4, LocalDate.of(2026, 12, 8), 1.0, 1),
        )
        val s = eval(freqGoal(), sets)
        // semana de 30/11 (criação em 1/12) fechou com 3 de 3; semana atual tem 1.
        assertEquals(1, s.closedWeeks.size)
        assertEquals(LocalDate.of(2026, 11, 30), s.closedWeeks[0].weekStart)
        assertTrue(s.closedWeeks[0].achieved)
        assertEquals(1, s.weekDone)
    }

    @Test fun semanaIncompletaNaoAtingida() {
        val s = eval(freqGoal(), listOf(set(1, LocalDate.of(2026, 12, 2), 1.0, 1)))
        assertFalse(s.closedWeeks.single().achieved)
        assertEquals(1, s.closedWeeks.single().done)
    }

    @Test fun viradaDeSemanaZeraAContagem() {
        val sets = listOf(set(1, LocalDate.of(2026, 12, 9), 1.0, 1))
        val sunday = eval(freqGoal(), sets, t = LocalDate.of(2026, 12, 13))
        val monday = eval(freqGoal(), sets, t = LocalDate.of(2026, 12, 14))
        assertEquals(1, sunday.weekDone)
        assertEquals(0, monday.weekDone)
        assertEquals(1, monday.closedWeeks.first().done)
    }

    @Test fun treinoAnteriorACriacaoNaoContaEFrequenciaNuncaVenceEmFracasso() {
        val s = eval(freqGoal(), listOf(set(1, created.minusDays(2), 1.0, 1)), t = today.plusYears(1))
        assertEquals(GoalState.IN_PROGRESS, s.state)
        assertEquals(0, s.weekDone)
    }

    // --- peso
    private fun weightGoal(start: Double, target: Double, deadline: LocalDate? = null) =
        Goal(3, GoalType.BODY_WEIGHT, "Peso", targetWeightKg = target, startWeightKg = start, deadline = deadline, createdOn = created)

    private var wid = 0L
    private fun w(d: LocalDate, kg: Double) = WeightEntry(++wid, d, kg)

    @Test fun perdaAtingidaQuandoPesoChegaOuPassaDoAlvo() {
        val g = weightGoal(80.2, 78.0)
        val s = eval(g, w = listOf(w(created.plusDays(2), 79.0), w(created.plusDays(8), 77.9)))
        assertEquals(GoalState.ACHIEVED, s.state)
        assertEquals(created.plusDays(8), s.achievedOn)
    }

    @Test fun ganhoUsaADirecaoOpostaENaoConfundeComPerda() {
        val g = weightGoal(70.0, 75.0)
        assertEquals(GoalState.IN_PROGRESS, eval(g, w = listOf(w(created.plusDays(1), 65.0))).state)
        assertEquals(GoalState.ACHIEVED, eval(g, w = listOf(w(created.plusDays(1), 75.5))).state)
    }

    @Test fun progressoDeUmaPerda() {
        val s = eval(weightGoal(80.0, 78.0), w = listOf(w(created.plusDays(1), 79.0)))
        assertEquals(0.5f, s.progress, 1e-6f)
        assertEquals(79.0, s.currentWeightKg!!, 0.0)
    }

    @Test fun movimentoContrarioNaoGeraProgressoNegativo() {
        val s = eval(weightGoal(80.0, 78.0), w = listOf(w(created.plusDays(1), 82.0)))
        assertEquals(0f, s.progress, 0f)
    }

    @Test fun pesoComPrazoVencidoSemAtingirEMissed() {
        val s = eval(weightGoal(80.0, 78.0, today.minusDays(1)), w = listOf(w(created.plusDays(1), 79.0)))
        assertEquals(GoalState.MISSED, s.state)
    }

    @Test fun registroAnteriorACriacaoNaoAtinge() {
        val s = eval(weightGoal(80.0, 78.0), w = listOf(w(created.minusDays(5), 70.0)))
        assertEquals(GoalState.IN_PROGRESS, s.state)
    }
}
