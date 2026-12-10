package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.history.SessionListItem
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.LoggedSet
import br.com.juniorleme.evolutionx.domain.model.Routine
import br.com.juniorleme.evolutionx.domain.model.Session
import br.com.juniorleme.evolutionx.domain.model.SessionSummary
import br.com.juniorleme.evolutionx.domain.model.SetType
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    /** Sessão em andamento, se houver (no máximo uma). */
    fun observeInProgress(): Flow<Session?>

    /** Inicia uma sessão a partir da rotina; se já houver uma em andamento, devolve a existente. */
    suspend fun startFromRoutine(routine: Routine): Long
    suspend fun startFree(): Long
    suspend fun getSession(id: Long): Session?
    suspend fun addExercise(sessionId: Long, exercise: Exercise): Long

    /** Últimas séries registradas do exercício, na sessão concluída mais recente (exceto [excludeSessionId]). */
    suspend fun lastPerformance(exerciseId: String, excludeSessionId: Long): List<LoggedSet>

    /** Grava a série no banco. Só retorna depois do sucesso da gravação. */
    suspend fun saveSet(sessionExerciseId: Long, exerciseId: String, setNumber: Int, type: SetType, weightKg: Double?, reps: Int): Long
    suspend fun updateSet(setId: Long, weightKg: Double?, reps: Int)

    /** Edição retroativa no histórico: carga, repetições e tipo da série. */
    suspend fun editSet(setId: Long, weightKg: Double?, reps: Int, type: SetType)

    /** Sessões encerradas, da mais recente para a mais antiga. */
    fun observeHistory(): Flow<List<SessionListItem>>
    fun observeSession(id: Long): Flow<Session?>

    /** Exclui a sessão e todas as suas séries. */
    suspend fun deleteSession(sessionId: Long)
    suspend fun deleteSet(setId: Long)

    /** Finaliza a sessão. Avança a fila só se for sessão de programa (treino livre nunca avança). */
    suspend fun finish(sessionId: Long): SessionSummary
    /** Descarta a sessão (sem séries de trabalho) sem avançar a fila. */
    suspend fun discard(sessionId: Long)

    /** Fecha sessões abertas há mais de 6 h: incompletas se tiverem séries, descartadas se vazias. */
    suspend fun closeStale(now: Long)

    suspend fun getSummary(sessionId: Long): SessionSummary?
}
