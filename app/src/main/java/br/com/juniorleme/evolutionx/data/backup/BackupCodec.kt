package br.com.juniorleme.evolutionx.data.backup

import br.com.juniorleme.evolutionx.data.local.BlockSnapshotEntity
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotExerciseEntity
import br.com.juniorleme.evolutionx.data.local.BodyWeightEntity
import br.com.juniorleme.evolutionx.data.local.ExerciseEntity
import br.com.juniorleme.evolutionx.data.local.GoalEntity
import br.com.juniorleme.evolutionx.data.local.ProgramEntity
import br.com.juniorleme.evolutionx.data.local.RoutineEntity
import br.com.juniorleme.evolutionx.data.local.RoutineExerciseEntity
import br.com.juniorleme.evolutionx.data.local.SessionEntity
import br.com.juniorleme.evolutionx.data.local.SessionExerciseEntity
import br.com.juniorleme.evolutionx.data.local.SetEntity
import br.com.juniorleme.evolutionx.domain.backup.BackupInspection
import br.com.juniorleme.evolutionx.domain.backup.BackupSummary
import br.com.juniorleme.evolutionx.domain.backup.InvalidReason
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Conteúdo completo do backup. Preferências do app (tema, descanso) ficam de fora de propósito. */
@Serializable
data class BackupDocument(
    val app: String = BackupCodec.APP_ID,
    val schemaVersion: Int = BackupCodec.SCHEMA_VERSION,
    val exportedAt: Long,
    val exercises: List<ExerciseEntity> = emptyList(),
    val programs: List<ProgramEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineExercises: List<RoutineExerciseEntity> = emptyList(),
    val sessions: List<SessionEntity> = emptyList(),
    val sessionExercises: List<SessionExerciseEntity> = emptyList(),
    val sets: List<SetEntity> = emptyList(),
    val blockSnapshots: List<BlockSnapshotEntity> = emptyList(),
    val blockSnapshotExercises: List<BlockSnapshotExerciseEntity> = emptyList(),
    val bodyWeights: List<BodyWeightEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
)

/** Serialização, validação prévia e leitura do arquivo de backup. Não conhece o banco. */
object BackupCodec {
    const val APP_ID = "e-volution"
    const val SCHEMA_VERSION = 1

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(doc: BackupDocument): String = json.encodeToString(BackupDocument.serializer(), doc)

    /** Valida versão, estrutura e referências; só devolve o documento se tudo estiver coerente. */
    fun parse(text: String): Pair<BackupInspection, BackupDocument?> {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull()
        val obj: JsonObject = (root as? JsonObject) ?: return BackupInspection.Invalid(InvalidReason.NOT_JSON) to null
        val version = runCatching { obj["schemaVersion"]?.jsonPrimitive?.int }.getOrNull()
            ?: return BackupInspection.Invalid(InvalidReason.MISSING_VERSION) to null
        val app = runCatching { obj["app"]?.jsonPrimitive?.content }.getOrNull()
        if (app != APP_ID) return BackupInspection.Invalid(InvalidReason.WRONG_APP) to null
        if (version > SCHEMA_VERSION) return BackupInspection.FutureVersion(version, SCHEMA_VERSION) to null
        if (version < 1) return BackupInspection.Invalid(InvalidReason.MISSING_VERSION) to null
        val doc = runCatching { json.decodeFromJsonElement(BackupDocument.serializer(), obj) }.getOrNull()
            ?: return BackupInspection.Invalid(InvalidReason.BAD_STRUCTURE) to null
        if (!referencesOk(doc)) return BackupInspection.Invalid(InvalidReason.BROKEN_REFERENCES) to null
        val summary = BackupSummary(doc.schemaVersion, doc.exportedAt, doc.programs.size, doc.sessions.size, doc.sets.size, doc.goals.size)
        return BackupInspection.Valid(summary) to doc
    }

    /** Toda linha filha aponta para um pai que existe e não há IDs repetidos; assim a gravação respeita as chaves estrangeiras. */
    internal fun referencesOk(d: BackupDocument): Boolean {
        fun <T> unique(list: List<T>, key: (T) -> Any) = list.map(key).toSet().size == list.size
        if (!unique(d.exercises) { it.id } || !unique(d.programs) { it.id } || !unique(d.routines) { it.id } ||
            !unique(d.routineExercises) { it.id } || !unique(d.sessions) { it.id } || !unique(d.sessionExercises) { it.id } ||
            !unique(d.sets) { it.id } || !unique(d.blockSnapshots) { it.id } || !unique(d.blockSnapshotExercises) { it.id } ||
            !unique(d.bodyWeights) { it.id } || !unique(d.goals) { it.id }
        ) return false
        val programIds = d.programs.map { it.id }.toSet()
        val routineIds = d.routines.map { it.id }.toSet()
        val sessionIds = d.sessions.map { it.id }.toSet()
        val sessionExerciseIds = d.sessionExercises.map { it.id }.toSet()
        val snapshotIds = d.blockSnapshots.map { it.id }.toSet()
        return d.routines.all { it.programId in programIds } &&
            d.routineExercises.all { it.routineId in routineIds } &&
            d.sessionExercises.all { it.sessionId in sessionIds } &&
            d.sets.all { it.sessionExerciseId in sessionExerciseIds && it.sessionId in sessionIds } &&
            d.blockSnapshotExercises.all { it.snapshotId in snapshotIds }
    }
}
