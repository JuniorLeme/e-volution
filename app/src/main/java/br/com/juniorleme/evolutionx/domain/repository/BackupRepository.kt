package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.backup.BackupInspection

interface BackupRepository {
    /** Todos os dados do app em JSON versionado. */
    suspend fun exportJson(): String

    /** Valida o conteúdo sem tocar nos dados atuais. */
    fun inspect(json: String): BackupInspection

    /** Substitui tudo de forma atômica; se algo falhar, os dados atuais permanecem. Sem mesclagem. */
    suspend fun replaceAll(json: String)
}
