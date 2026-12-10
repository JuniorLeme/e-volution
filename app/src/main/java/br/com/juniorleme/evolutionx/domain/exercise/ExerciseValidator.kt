package br.com.juniorleme.evolutionx.domain.exercise

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType

enum class ExerciseError { NAME_REQUIRED, NAME_TOO_LONG, NAME_DUPLICATE, INCREMENT_INVALID }

object ExerciseValidator {
    const val MAX_NAME_LENGTH = 60
    const val MAX_INCREMENT_KG = 50.0

    /** [others] são os demais exercícios (sem o que está sendo editado). */
    fun validate(candidate: Exercise, others: List<Exercise>): Set<ExerciseError> {
        val errors = mutableSetOf<ExerciseError>()
        val name = candidate.name.trim()
        when {
            name.isEmpty() -> errors += ExerciseError.NAME_REQUIRED
            name.length > MAX_NAME_LENGTH -> errors += ExerciseError.NAME_TOO_LONG
            others.any { it.id != candidate.id && TextNormalizer.normalize(it.name) == TextNormalizer.normalize(name) } ->
                errors += ExerciseError.NAME_DUPLICATE
        }
        if (candidate.metric == MetricType.LOAD_REPS &&
            (candidate.defaultIncrementKg <= 0.0 || candidate.defaultIncrementKg > MAX_INCREMENT_KG)
        ) {
            errors += ExerciseError.INCREMENT_INVALID
        }
        return errors
    }
}
