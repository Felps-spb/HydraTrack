package com.hydratrack

import android.app.Application
import com.hydratrack.database.AppDatabase
import com.hydratrack.network.ApiClient
import com.hydratrack.notifications.ReminderScheduler
import com.hydratrack.notifications.SyncWorker
import com.hydratrack.repository.AuthRepository
import com.hydratrack.repository.GroupRepository
import com.hydratrack.repository.UserRepository
import com.hydratrack.repository.WaterRepository
import com.hydratrack.utils.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HydraTrackApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            if (container.tokenManager.remindersEnabledFlow.first()) {
                ReminderScheduler.schedule(this@HydraTrackApp)
            }
            if (container.waterRepository.pendingCount() > 0) {
                SyncWorker.enqueue(this@HydraTrackApp)
            }
        }
    }
}

class AppContainer(app: Application) {
    val tokenManager = TokenManager(app)
    private val database = AppDatabase.getInstance(app)
    private val api = ApiClient.create(tokenManager)

    val authRepository = AuthRepository(api, tokenManager, database)
    val userRepository = UserRepository(api, database)
    val waterRepository = WaterRepository(api, database)
    val groupRepository = GroupRepository(api)
}
