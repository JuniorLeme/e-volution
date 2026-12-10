package br.com.juniorleme.evolutionx.domain.model

/** Configuração de um exercício dentro de uma rotina. */
data class RoutineExercise(
    val id: Long,
    val routineId: Long,
    val exercise: Exercise,
    val position: Int,
    val workSets: Int,
    val warmupSets: Int,
    val repMin: Int,
    val repMax: Int,
    val incrementKg: Double,
    val restSeconds: Int,
)

data class Routine(
    val id: Long,
    val programId: Long,
    val name: String,
    val position: Int,
    val exercises: List<RoutineExercise>,
)

data class Program(
    val id: Long,
    val name: String,
    val active: Boolean,
    /** Posição da próxima rotina da fila rotativa (A→B→C). */
    val nextRoutineIndex: Int,
    val routines: List<Routine>,
    val lapsPerBlock: Int = 2,
    val blockNumber: Int = 1,
    val blockStartedAt: Long = 0,
    val blockStartIndex: Int = 0,
) {
    val nextRoutine: Routine?
        get() = routines.getOrNull(nextRoutineIndex.coerceAtLeast(0) % routines.size.coerceAtLeast(1))
}
