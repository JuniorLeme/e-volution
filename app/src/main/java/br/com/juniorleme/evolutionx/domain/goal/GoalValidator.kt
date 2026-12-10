package br.com.juniorleme.evolutionx.domain.goal

import br.com.juniorleme.evolutionx.domain.weight.BodyWeight
import java.time.LocalDate

enum class GoalError {
    NAME_REQUIRED, EXERCISE_REQUIRED, LOAD_INVALID, REPS_INVALID, DEADLINE_REQUIRED, DEADLINE_PAST,
    WEEKLY_INVALID, TARGET_WEIGHT_INVALID, CURRENT_WEIGHT_INVALID, SAME_WEIGHT,
}

object GoalValidator {
    const val MAX_REPS = 100

    fun validate(goal: Goal, today: LocalDate): Set<GoalError> {
        val errors = mutableSetOf<GoalError>()
        if (goal.name.isBlank()) errors += GoalError.NAME_REQUIRED
        when (goal.type) {
            GoalType.LOAD_REPS -> {
                if (goal.exerciseId.isNullOrBlank()) errors += GoalError.EXERCISE_REQUIRED
                if ((goal.targetLoadKg ?: 0.0) <= 0.0) errors += GoalError.LOAD_INVALID
                if ((goal.targetReps ?: 0) !in 1..MAX_REPS) errors += GoalError.REPS_INVALID
                when {
                    goal.deadline == null -> errors += GoalError.DEADLINE_REQUIRED
                    goal.deadline.isBefore(today) -> errors += GoalError.DEADLINE_PAST
                }
            }
            GoalType.WEEKLY_FREQUENCY -> if ((goal.weeklyTarget ?: 0) !in 1..7) errors += GoalError.WEEKLY_INVALID
            GoalType.BODY_WEIGHT -> {
                val target = goal.targetWeightKg
                val start = goal.startWeightKg
                if (target == null || target !in BodyWeight.MIN_KG..BodyWeight.MAX_KG) errors += GoalError.TARGET_WEIGHT_INVALID
                if (start == null || start !in BodyWeight.MIN_KG..BodyWeight.MAX_KG) errors += GoalError.CURRENT_WEIGHT_INVALID
                if (target != null && start != null && target == start) errors += GoalError.SAME_WEIGHT
                if (goal.deadline != null && goal.deadline.isBefore(today)) errors += GoalError.DEADLINE_PAST
            }
        }
        return errors
    }
}
