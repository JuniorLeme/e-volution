package br.com.juniorleme.evolutionx.domain.goal

import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlin.math.max
import kotlin.math.min

/**
 * Estado das metas derivado do histórico a cada consulta, nunca guardado. Assim, edições retroativas
 * reavaliam as metas automaticamente. A linguagem do estado é neutra: prazo vencido nunca é "fracasso".
 */
object GoalEvaluator {
    fun evaluate(
        goal: Goal,
        workSets: List<WorkSetPoint>,
        weights: List<WeightEntry>,
        today: LocalDate,
        zone: ZoneId,
    ): GoalStatus = when (goal.type) {
        GoalType.LOAD_REPS -> loadReps(goal, workSets, today, zone)
        GoalType.WEEKLY_FREQUENCY -> weekly(goal, workSets, today, zone)
        GoalType.BODY_WEIGHT -> bodyWeight(goal, weights, today)
    }

    private fun sessionDate(p: WorkSetPoint, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(p.startedAt).atZone(zone).toLocalDate()

    private fun finalState(goal: Goal, achieved: Boolean, today: LocalDate): GoalState = when {
        goal.archived -> GoalState.ARCHIVED
        achieved -> GoalState.ACHIEVED
        goal.deadline != null && today.isAfter(goal.deadline) -> GoalState.MISSED
        else -> GoalState.IN_PROGRESS
    }

    /** Atingida na primeira série de trabalho com carga × reps ≥ alvo (combinações diferentes valem o mesmo produto). */
    private fun loadReps(goal: Goal, sets: List<WorkSetPoint>, today: LocalDate, zone: ZoneId): GoalStatus {
        val target = (goal.targetLoadKg ?: 0.0) * (goal.targetReps ?: 0)
        val eligible = sets
            .filter { it.exerciseId == goal.exerciseId && (it.weightKg ?: 0.0) > 0.0 && !sessionDate(it, zone).isBefore(goal.createdOn) }
            .sortedWith(compareBy({ it.startedAt }, { it.sessionId }, { it.setNumber }, { it.setId }))
        val first = if (target > 0) eligible.firstOrNull { it.weightKg!! * it.reps >= target } else null
        val best = eligible.maxByOrNull { it.weightKg!! * it.reps }
        val progress = if (first != null) 1f else if (best == null || target <= 0) 0f else min(1.0, best.weightKg!! * best.reps / target).toFloat()
        return GoalStatus(
            state = finalState(goal, first != null, today),
            progress = progress,
            achievedOn = first?.let { sessionDate(it, zone) },
            bestLoadKg = (first ?: best)?.weightKg,
            bestReps = (first ?: best)?.reps,
        )
    }

    private fun weekStart(d: LocalDate): LocalDate = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /**
     * X de Y treinos por semana. Conta sessões (completas, parciais e treino livre) com pelo menos uma série de
     * trabalho. O ciclo semanal começa na segunda-feira; a semana de criação conta a partir do dia da criação.
     */
    private fun weekly(goal: Goal, sets: List<WorkSetPoint>, today: LocalDate, zone: ZoneId): GoalStatus {
        val target = goal.weeklyTarget ?: 1
        val sessionDates = sets.map { it.sessionId to sessionDate(it, zone) }.distinctBy { it.first }
            .map { it.second }.filter { !it.isBefore(goal.createdOn) }
        val perWeek = sessionDates.groupingBy { weekStart(it) }.eachCount()
        val currentWeek = weekStart(today)
        val firstWeek = weekStart(goal.createdOn)
        val closed = generateSequence(currentWeek.minusWeeks(1)) { it.minusWeeks(1) }
            .takeWhile { !it.isBefore(firstWeek) }
            .map { WeekResult(it, perWeek[it] ?: 0, target) }
            .toList()
        val done = perWeek[currentWeek] ?: 0
        return GoalStatus(
            state = if (goal.archived) GoalState.ARCHIVED else GoalState.IN_PROGRESS,
            progress = min(1f, done.toFloat() / max(1, target)),
            weekDone = done,
            weekTarget = target,
            closedWeeks = closed,
        )
    }

    /** Verificada a cada registro; ganho e perda são tratados pela direção entre o peso inicial e o desejado. */
    private fun bodyWeight(goal: Goal, weights: List<WeightEntry>, today: LocalDate): GoalStatus {
        val target = goal.targetWeightKg ?: 0.0
        val start = goal.startWeightKg ?: target
        val losing = target < start
        val current = weights.maxWithOrNull(compareBy({ it.date }, { it.id }))
        val reached = weights.filter { !it.date.isBefore(goal.createdOn) }
            .sortedWith(compareBy({ it.date }, { it.id }))
            .firstOrNull { if (losing) it.weightKg <= target else it.weightKg >= target }
        val progress = when {
            reached != null -> 1f
            current == null || start == target -> 0f
            else -> ((start - current.weightKg) / (start - target)).coerceIn(0.0, 1.0).toFloat()
        }
        return GoalStatus(
            state = finalState(goal, reached != null, today),
            progress = progress,
            achievedOn = reached?.date,
            currentWeightKg = current?.weightKg,
        )
    }
}
