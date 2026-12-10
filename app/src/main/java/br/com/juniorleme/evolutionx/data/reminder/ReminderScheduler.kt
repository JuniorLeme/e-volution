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

    companion object {
        const val WEIGHT_WORK = "weight_reminder"

        /** Tempo até a próxima ocorrência do dia/hora; se já passou hoje, vai para a semana seguinte. */
        fun delayUntil(now: LocalDateTime, day: DayOfWeek, time: LocalTime): Duration {
            var target = now.with(java.time.temporal.TemporalAdjusters.nextOrSame(day)).with(time)
            if (!target.isAfter(now)) target = target.plusWeeks(1)
            return Duration.between(now, target)
        }
    }
}
