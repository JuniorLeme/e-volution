package br.com.juniorleme.evolutionx.domain.history

import br.com.juniorleme.evolutionx.domain.model.SessionStatus
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** Linha do histórico: sessão encerrada (completa, parcial ou incompleta). */
data class SessionListItem(
    val id: Long,
    val name: String,
    val isFree: Boolean,
    val programName: String?,
    val startedAt: Long,
    val finishedAt: Long?,
    val status: SessionStatus,
    val workSets: Int,
) {
    val durationMillis: Long get() = ((finishedAt ?: startedAt) - startedAt).coerceAtLeast(0)
}

data class MonthGroup(val month: YearMonth, val sessions: List<SessionListItem>)

object HistoryGrouping {
    /** Agrupa por mês (do mais recente ao mais antigo), com as sessões mais novas primeiro. */
    fun groupByMonth(items: List<SessionListItem>, zone: ZoneId): List<MonthGroup> =
        items.sortedByDescending { it.startedAt }
            .groupBy { YearMonth.from(Instant.ofEpochMilli(it.startedAt).atZone(zone)) }
            .map { (month, list) -> MonthGroup(month, list) }
            .sortedByDescending { it.month }
}
