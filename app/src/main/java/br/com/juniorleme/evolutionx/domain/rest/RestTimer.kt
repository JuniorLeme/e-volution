package br.com.juniorleme.evolutionx.domain.rest

import kotlinx.coroutines.flow.StateFlow

/** Cronômetro de descanso baseado em horário de término (sobrevive a bloqueio de tela). */
data class RestTimer(val endAtMillis: Long, val totalMillis: Long) {

    fun remainingMillis(now: Long): Long = (endAtMillis - now).coerceAtLeast(0)

    fun isFinished(now: Long): Boolean = remainingMillis(now) == 0L

    /** Ajusta o descanso em [deltaSeconds] (pode ser negativo). Nunca fica abaixo de zero. */
    fun adjust(deltaSeconds: Int, now: Long): RestTimer {
        val delta = deltaSeconds * 1_000L
        return RestTimer(
            endAtMillis = (endAtMillis + delta).coerceAtLeast(now),
            totalMillis = (totalMillis + delta).coerceAtLeast(0),
        )
    }

    companion object {
        const val ADJUST_STEP_SECONDS = 15

        /** Inicia (ou reinicia) o descanso com o tempo padrão. */
        fun start(now: Long, seconds: Int): RestTimer =
            RestTimer(endAtMillis = now + seconds * 1_000L, totalMillis = seconds * 1_000L)
    }
}

data class RestState(val timer: RestTimer, val nextLabel: String?)

interface RestTimerController {
    val state: StateFlow<RestState?>

    /** Inicia o descanso; chamado de novo a cada nova série de trabalho (reinicia). */
    fun start(seconds: Int, nextLabel: String?)
    fun adjust(deltaSeconds: Int)
    fun skip()

    /** Chamado pelo serviço quando o tempo acaba. */
    fun finish()
}
