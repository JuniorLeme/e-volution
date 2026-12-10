package br.com.juniorleme.evolutionx

import android.app.Application
import br.com.juniorleme.evolutionx.data.catalog.CatalogSeeder
import br.com.juniorleme.evolutionx.domain.repository.SessionRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class EvolutionApplication : Application() {

    @Inject lateinit var catalogSeeder: CatalogSeeder
    @Inject lateinit var sessions: SessionRepository

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            catalogSeeder.seed()
            sessions.closeStale(System.currentTimeMillis())
        }
    }
}
