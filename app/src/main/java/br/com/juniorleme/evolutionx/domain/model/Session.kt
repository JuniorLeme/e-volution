package br.com.juniorleme.evolutionx.domain.model

enum class SetType { WARMUP, WORK }

enum class SessionStatus { IN_PROGRESS, COMPLETED, PARTIAL, INCOMPLETE }

/** Série confirmada e gravada no banco. */
data class LoggedSet(
    val id: Long,
    val sessionExerciseId: Long,
    val exerciseId: String,
    val setNumber: Int,
    val type: SetType,
    val weightKg: Double?,
    val reps: Int,
    val completedAt: Long,
)

data class SessionExercise(
    val id: Long,
    val sessionId: Long,
    val exercise: Exercise,
    val position: Int,
    val plannedWorkSets: Int,
    val plannedWarmupSets: Int,
    val repMin: Int,
    val repMax: Int,
    val incrementKg: Double,
    val restSeconds: Int,
    val sets: List<LoggedSet>,
)

data class Session(
    val id: Long,
    val programId: Long?,
    val routineId: Long?,
    val name: String,
    val isFree: Boolean,
    val startedAt: Long,
    val finishedAt: Long?,
    val status: SessionStatus,
    val exercises: List<SessionExercise>,
    val programName: String? = null,
)

data class SessionSummary(
    val durationMillis: Long,
    val workSets: Int,
    val volumeKg: Double,
    val exerciseCount: Int,
    /** Próximo treino da fila após finalizar; null em treino livre ou sem programa. */
    val nextRoutineName: String?,
    val wasFree: Boolean,
    val recordCount: Int = 0,
)
