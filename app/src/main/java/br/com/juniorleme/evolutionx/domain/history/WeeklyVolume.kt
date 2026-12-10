package br.com.juniorleme.evolutionx.domain.history

import br.com.juniorleme.evolutionx.domain.progress.WorkSetPoint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class VolumeGrouping { MUSCLE, FAMILY }

data class VolumeRow(
    /** Nome do grupo muscular (enum) ou da família, conforme o agrupamento. */
    val key: String,
    val workSets: Int,
    /** Tonelagem (carga × reps) só de exercícios com carga; null se nenhum compatível. */
    val tonnageKg: Double?,
)

object WeeklyVolume {
    /** Séries de trabalho da semana que começa em [weekStart] (segunda). Aquecimento nunca chega aqui. */
    fun compute(
        points: List<WorkSetPoint>,
        weekStart: LocalDate,
        grouping: VolumeGrouping,
        zone: ZoneId,
    ): List<VolumeRow> {
        val weekEnd = weekStart.plusDays(7)
        return points
            .filter {
                val d = Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate()
                !d.isBefore(weekStart) && d.isBefore(weekEnd)
            }
            .groupBy { if (grouping == VolumeGrouping.MUSCLE) it.muscle else it.family }
            .filterKeys { it.isNotBlank() }
            .map { (key, sets) ->
                val loaded = sets.filter { !it.repsOnly && (it.weightKg ?: 0.0) > 0.0 }
                VolumeRow(
                    key = key,
                    workSets = sets.size,
                    tonnageKg = if (loaded.isEmpty()) null else loaded.sumOf { it.weightKg!! * it.reps },
                )
            }
            .sortedWith(compareByDescending<VolumeRow> { it.workSets }.thenBy { it.key })
    }

    fun hasData(points: List<WorkSetPoint>): Boolean = points.isNotEmpty()
}
