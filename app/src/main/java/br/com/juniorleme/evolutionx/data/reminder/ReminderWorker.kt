package br.com.juniorleme.evolutionx.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.com.juniorleme.evolutionx.MainActivity
import br.com.juniorleme.evolutionx.R

/** Mostra um lembrete simples. Se a permissão de notificações não foi dada, não faz nada. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val kind = inputData.getString(KEY_KIND) ?: return Result.success()
        val (titleRes, textRes, id) = when (kind) {
            KIND_WEIGHT -> Triple(R.string.reminder_weight_title, R.string.reminder_weight_text, 7101)
            KIND_EXPORT -> Triple(R.string.reminder_export_title, R.string.reminder_export_text, 7102)
            else -> return Result.success()
        }
        val ctx = applicationContext
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }
        val manager = ctx.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, ctx.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val open = PendingIntent.getActivity(
            ctx, id,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(MainActivity.EXTRA_OPEN_EXPORT, kind == KIND_EXPORT),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_rest)
            .setContentTitle(ctx.getString(titleRes))
            .setContentText(ctx.getString(textRes))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        @Suppress("MissingPermission")
        NotificationManagerCompat.from(ctx).notify(id, notification)
        return Result.success()
    }

    companion object {
        const val KEY_KIND = "kind"
        const val KIND_WEIGHT = "weight"
        const val KIND_EXPORT = "export"
        const val CHANNEL = "reminders"
    }
}
