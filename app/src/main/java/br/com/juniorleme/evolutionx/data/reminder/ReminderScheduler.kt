package br.com.juniorleme.evolutionx.data.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Agenda e cancela lembretes periódicos com WorkManager. Sem rede, sem conta: tudo local. */
@Singleton
class ReminderScheduler @Inject constructor(@ApplicationContext private val context: Context) {

    /** Lembrete semanal de peso, no dia da semana escolhido (ISO: 1 = segunda), às 8h. */
    fun scheduleWeeklyWeight(enabled: Boolean, dayOfWeek: Int) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WEIGHT_WORK)
            return
        }
        val delay = delayUntil(LocalDateTime.now(), DayOfWeek.of(dayOfWeek.coerceIn(1, 7)), LocalTime.of(8, 0))
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_KIND to ReminderWorker.KIND_WEIGHT))
            .build()
        wm.enqueueUniquePeriodicWork(WEIGHT_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    /** Lembrete mensal de exportação: todo dia 1, às 10h (repetição a cada 30 dias a partir da primeira). */
    fun scheduleMonthlyExport(enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(EXPORT_WORK)
            return
        }
        val delay = delayUntilNextMonthDay(LocalDateTime.now(), 1, LocalTime.of(10, 0))
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(30, TimeUnit.DAYS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_KIND to ReminderWorker.KIND_EXPORT))
            .build()
        wm.enqueueUniquePeriodicWork(EXPORT_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    companion object {
        const val WEIGHT_WORK = "weight_reminder"
        const val EXPORT_WORK = "export_reminder"

        /** Tempo até a próxima ocorrência do dia do mês (1 a 28) e hora; se já passou neste mês, vai para o seguinte. */
        fun delayUntilNextMonthDay(now: LocalDateTime, dayOfMonth: Int, time: LocalTime): Duration {
            val day = dayOfMonth.coerceIn(1, 28)
            var target = now.withDayOfMonth(day).with(time)
            if (!target.isAfter(now)) target = target.plusMonths(1)
            return Duration.between(now, target)
        }


        /** Tempo até a próxima ocorrência do dia/hora; se já passou hoje, vai para a semana seguinte. */
        fun delayUntil(now: LocalDateTime, day: DayOfWeek, time: LocalTime): Duration {
            var target = now.with(java.time.temporal.TemporalAdjusters.nextOrSame(day)).with(time)
            if (!target.isAfter(now)) target = target.plusWeeks(1)
            return Duration.between(now, target)
        }
    }
}
