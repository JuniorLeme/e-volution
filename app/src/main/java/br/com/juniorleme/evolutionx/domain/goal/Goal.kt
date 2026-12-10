package br.com.juniorleme.evolutionx.domain.goal

import java.time.LocalDate

enum class GoalType { LOAD_REPS, WEEKLY_FREQUENCY, BODY_WEIGHT }

data class Goal(
    val id: Long,
    val type: GoalType,
    val name: String,
    val exerciseId: String? = null,
    val targetLoadKg: Double? = null,
    val targetReps: Int? = null,
    val weeklyTarget: Int? = null,
    val targetWeightKg: Double? = null,
    /** Peso no momento da criação; define a direção (ganho ou perda) da meta de peso. */
    val startWeightKg: Double? = null,
    val deadline: LocalDate? = null,
    val createdOn: LocalDate,
    val archived: Boolean = false,
)

enum class GoalState { IN_PROGRESS, ACHIEVED, MISSED, ARCHIVED }

data class WeekResult(val weekStart: LocalDate, val done: Int, val target: Int) {
    val achieved: Boolean get() = done >= target
}

data class GoalStatus(
    val state: GoalState,
    /** 0..1 */
    val progress: Float,
    val achievedOn: LocalDate? = null,
    /** Melhor série (carga × reps) ainda aquém ou que atingiu a meta. */
    val bestLoadKg: Double? = null,
    val bestReps: Int? = null,
    val currentWeightKg: Double? = null,
    val weekDone: Int? = null,
    val weekTarget: Int? = null,
    /** Semanas já encerradas, da mais recente para a mais antiga. */
    val closedWeeks: List<WeekResult> = emptyList(),
)

data class GoalWithStatus(val goal: Goal, val status: GoalStatus)
