package br.com.juniorleme.evolutionx.domain.model

enum class MuscleGroup {
    CHEST, BACK, SHOULDERS, BICEPS, TRICEPS, FOREARMS,
    QUADS, HAMSTRINGS, GLUTES, CALVES, ABS, LOWER_BACK,
}

enum class MovementPattern {
    HORIZONTAL_PUSH, VERTICAL_PUSH, HORIZONTAL_PULL, VERTICAL_PULL,
    SQUAT, HIP_HINGE, ISOLATION, CORE,
}

enum class Equipment { BARBELL, DUMBBELL, MACHINE, CABLE, BODYWEIGHT, KETTLEBELL, OTHER }

enum class MetricType { LOAD_REPS, REPS_ONLY }

/** Exercício do catálogo ou criado pelo usuário. [id] é estável e nunca muda. */
data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: Set<MuscleGroup> = emptySet(),
    val pattern: MovementPattern,
    val family: String,
    val equipment: Equipment? = null,
    val metric: MetricType = MetricType.LOAD_REPS,
    /** Incremento padrão de carga em kg. Irrelevante (0) para exercícios só-reps. */
    val defaultIncrementKg: Double = 2.5,
    val notes: String = "",
    val archived: Boolean = false,
    val fromCatalog: Boolean = false,
    /** Ordem de dificuldade dentro da família (1 = mais fácil). 0 quando não se aplica. Usada pelo ticket 15. */
    val difficulty: Int = 0,
)
