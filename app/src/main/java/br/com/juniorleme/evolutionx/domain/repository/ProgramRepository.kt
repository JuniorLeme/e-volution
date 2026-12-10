package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.Program
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.program.ProgramTemplate
import br.com.juniorleme.evolutionx.domain.program.RoutineExerciseConfig
import kotlinx.coroutines.flow.Flow

interface ProgramRepository {
    fun observePrograms(): Flow<List<Program>>
    fun observeProgram(id: Long): Flow<Program?>
    fun observeRoutine(id: Long): Flow<Routine?>
    suspend fun getActiveProgram(): Program?

    /** Cria o programa a partir de um modelo e devolve o ID. O primeiro programa criado já nasce ativo. */
    suspend fun createFromTemplate(template: ProgramTemplate, name: String): Long
    suspend fun renameProgram(id: Long, name: String)
    suspend fun activate(id: Long)
    suspend fun deleteProgram(id: Long)

    suspend fun addRoutine(programId: Long, name: String): Long
    suspend fun renameRoutine(id: Long, name: String)
    suspend fun deleteRoutine(id: Long)

    suspend fun addExercise(routineId: Long, exercise: Exercise)
    suspend fun updateConfig(routineExerciseId: Long, config: RoutineExerciseConfig)
    suspend fun removeExercise(routineExerciseId: Long)
    suspend fun reorderExercises(routineId: Long, orderedRoutineExerciseIds: List<Long>)

    /** Avança a fila rotativa do programa (chamado só ao finalizar uma sessão de programa). */
    suspend fun advanceQueue(programId: Long)
}
