package br.com.juniorleme.evolutionx.data.repository

import androidx.room.withTransaction
import br.com.juniorleme.evolutionx.data.backup.BackupCodec
import br.com.juniorleme.evolutionx.data.backup.BackupDocument
import br.com.juniorleme.evolutionx.data.local.BackupDao
import br.com.juniorleme.evolutionx.data.local.EvolutionDatabase
import br.com.juniorleme.evolutionx.domain.backup.BackupInspection
import br.com.juniorleme.evolutionx.domain.repository.BackupRepository
import javax.inject.Inject

class RoomBackupRepository @Inject constructor(
    private val db: EvolutionDatabase,
    private val dao: BackupDao,
) : BackupRepository {

    override suspend fun exportJson(): String = db.withTransaction {
        BackupCodec.encode(
            BackupDocument(
                exportedAt = System.currentTimeMillis(),
                exercises = dao.exercises(), programs = dao.programs(), routines = dao.routines(),
                routineExercises = dao.routineExercises(), sessions = dao.sessions(), sessionExercises = dao.sessionExercises(),
                sets = dao.sets(), blockSnapshots = dao.blockSnapshots(), blockSnapshotExercises = dao.blockSnapshotExercises(),
                bodyWeights = dao.bodyWeights(), goals = dao.goals(),
            ),
        )
    }

    override fun inspect(json: String): BackupInspection = BackupCodec.parse(json).first

    override suspend fun replaceAll(json: String) {
        val doc = BackupCodec.parse(json).second ?: throw IllegalArgumentException("Backup inválido")
        // Uma única transação: qualquer falha desfaz tudo e os dados atuais continuam como estavam.
        db.withTransaction {
            dao.clearSets(); dao.clearSessionExercises(); dao.clearSessions()
            dao.clearBlockSnapshotExercises(); dao.clearBlockSnapshots()
            dao.clearRoutineExercises(); dao.clearRoutines(); dao.clearPrograms()
            dao.clearGoals(); dao.clearBodyWeights(); dao.clearExercises()
            dao.insertExercises(doc.exercises); dao.insertPrograms(doc.programs); dao.insertRoutines(doc.routines)
            dao.insertRoutineExercises(doc.routineExercises); dao.insertSessions(doc.sessions)
            dao.insertSessionExercises(doc.sessionExercises); dao.insertSets(doc.sets)
            dao.insertBlockSnapshots(doc.blockSnapshots); dao.insertBlockSnapshotExercises(doc.blockSnapshotExercises)
            dao.insertBodyWeights(doc.bodyWeights); dao.insertGoals(doc.goals)
        }
    }
}
