package br.com.juniorleme.evolutionx.data.rest

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import br.com.juniorleme.evolutionx.domain.rest.RestState
import br.com.juniorleme.evolutionx.domain.rest.RestTimer
import br.com.juniorleme.evolutionx.domain.rest.RestTimerController
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class ServiceRestTimerController @Inject constructor(
    @ApplicationContext private val context: Context,
) : RestTimerController {

    private val _state = MutableStateFlow<RestState?>(null)
    override val state: StateFlow<RestState?> = _state.asStateFlow()

    override fun start(seconds: Int, nextLabel: String?) {
        _state.value = RestState(RestTimer.start(System.currentTimeMillis(), seconds), nextLabel)
        runCatching {
            ContextCompat.startForegroundService(context, Intent(context, RestTimerService::class.java))
        }
    }

    override fun adjust(deltaSeconds: Int) {
        _state.update { s -> s?.copy(timer = s.timer.adjust(deltaSeconds, System.currentTimeMillis())) }
    }

    override fun skip() {
        _state.value = null
    }

    override fun finish() {
        _state.value = null
    }
}
