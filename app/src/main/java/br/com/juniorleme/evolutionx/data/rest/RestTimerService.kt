package br.com.juniorleme.evolutionx.data.rest

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import br.com.juniorleme.evolutionx.MainActivity
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.repository.SettingsRepository
import br.com.juniorleme.evolutionx.domain.rest.RestState
import br.com.juniorleme.evolutionx.domain.rest.RestTimerController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Serviço em primeiro plano do descanso: mantém a contagem com a tela bloqueada e, no fim,
 * dispara uma notificação de alta prioridade (o Galaxy Fit3 espelha essa notificação no pulso).
 */
@AndroidEntryPoint
class RestTimerService : Service() {

    @Inject lateinit var controller: RestTimerController
    @Inject lateinit var settings: SettingsRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createRunningChannel()
        val initial = controller.state.value
        startForegroundCompat(runningNotification(initial))
        job?.cancel()
        job = scope.launch {
            controller.state.collectLatest { state ->
                if (state == null) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return@collectLatest
                }
                notificationManager().notify(RUNNING_ID, runningNotification(state))
                delay(state.timer.remainingMillis(System.currentTimeMillis()))
                // Só chega aqui se o estado não mudou durante a espera: o descanso acabou.
                notifyFinished()
                controller.finish()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(RUNNING_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(RUNNING_ID, notification)
        }
    }

    private fun contentIntent(): PendingIntent = PendingIntent.getActivity(
        this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun runningNotification(state: RestState?): Notification {
        val builder = NotificationCompat.Builder(this, RUNNING_CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_rest)
            .setContentTitle(getString(R.string.rest_notification_running))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(contentIntent())
        if (state != null) {
            builder.setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setWhen(state.timer.endAtMillis)
            state.nextLabel?.let { builder.setContentText(getString(R.string.rest_notification_next, it)) }
        }
        return builder.build()
    }

    private suspend fun notifyFinished() {
        val sound = settings.restSoundEnabled.first()
        val vibration = settings.restVibrationEnabled.first()
        val channelId = "rest_done_${if (sound) "s" else "q"}${if (vibration) "v" else "q"}"
        createDoneChannel(channelId, sound, vibration)
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_stat_rest)
            .setContentTitle(getString(R.string.rest_notification_done_title))
            .setContentText(getString(R.string.rest_notification_done_text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setTimeoutAfter(DONE_TIMEOUT_MS)
            .setContentIntent(contentIntent())
            .build()
        notificationManager().notify(DONE_ID, notification)
    }

    private fun createRunningChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(
            RUNNING_CHANNEL, getString(R.string.rest_channel_running), NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        notificationManager().createNotificationChannel(channel)
    }

    private fun createDoneChannel(id: String, sound: Boolean, vibration: Boolean) {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(
            id, getString(R.string.rest_channel_done), NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            enableVibration(vibration)
            if (vibration) vibrationPattern = longArrayOf(0, 300, 150, 300)
            if (sound) {
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build(),
                )
            } else {
                setSound(null, null)
            }
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        notificationManager().createNotificationChannel(channel)
    }

    private fun notificationManager() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private companion object {
        const val RUNNING_CHANNEL = "rest_running"
        const val RUNNING_ID = 1001
        const val DONE_ID = 1002
        const val DONE_TIMEOUT_MS = 60_000L
    }
}
