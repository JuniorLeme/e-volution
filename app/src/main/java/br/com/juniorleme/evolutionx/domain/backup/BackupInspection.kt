package br.com.juniorleme.evolutionx.domain.backup

/** Resumo mostrado antes de substituir os dados. */
data class BackupSummary(
    val schemaVersion: Int,
    val exportedAt: Long,
    val programs: Int,
    val sessions: Int,
    val sets: Int,
    val goals: Int,
)

enum class InvalidReason { NOT_JSON, MISSING_VERSION, WRONG_APP, BAD_STRUCTURE, BROKEN_REFERENCES }

/** Resultado da validação prévia: nada é gravado nesta etapa. */
sealed interface BackupInspection {
    data class Valid(val summary: BackupSummary) : BackupInspection
    data class Invalid(val reason: InvalidReason) : BackupInspection

    /** Arquivo criado por uma versão mais nova do app. */
    data class FutureVersion(val version: Int, val supported: Int) : BackupInspection
}
