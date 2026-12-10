package br.com.juniorleme.evolutionx.domain.exercise

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup

enum class StatusFilter { ACTIVE, ARCHIVED }

data class ExerciseFilter(
    val query: String = "",
    val muscle: MuscleGroup? = null,
    val pattern: MovementPattern? = null,
    val family: String? = null,
    val metric: MetricType? = null,
    val status: StatusFilter = StatusFilter.ACTIVE,
) {
    fun apply(exercises: List<Exercise>): List<Exercise> {
        val q = TextNormalizer.normalize(query)
        return exercises
            .filter { (status == StatusFilter.ARCHIVED) == it.archived }
            .filter { muscle == null || it.primaryMuscle == muscle || muscle in it.secondaryMuscles }
            .filter { pattern == null || it.pattern == pattern }
            .filter { family == null || it.family.equals(family, ignoreCase = true) }
            .filter { metric == null || it.metric == metric }
            .filter {
                q.isEmpty() ||
                    TextNormalizer.normalize(it.name).contains(q) ||
                    TextNormalizer.normalize(it.family).contains(q)
            }
            .sortedBy { TextNormalizer.normalize(it.name) }
    }
}
