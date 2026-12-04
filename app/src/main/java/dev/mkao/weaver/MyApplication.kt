package dev.mkao.weaver

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.color.DynamicColors
import dev.mkao.weaver.common.di.analyticsModule
import dev.mkao.weaver.data.di.databaseModule
import dev.mkao.weaver.data.di.networkModule
import dev.mkao.weaver.data.di.preferencesModule
import dev.mkao.weaver.data.di.repositoryModule
import dev.mkao.weaver.data.network.RemoteConfigApiKeyProvider
import dev.mkao.weaver.di.appModule
import dev.mkao.weaver.localization.WeaverLocalization
import dev.mkao.weaver.util.NotificationHelper
import dev.mkao.weaver.work.RefreshNewsWorker
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.TimeUnit

class MyApplication : Application(), Configuration.Provider {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        startKoin {
            if (BuildConfig.DEBUG) {
                androidLogger(Level.ERROR)
            }
            androidContext(this@MyApplication)
            workManagerFactory()
            modules(
                analyticsModule,
                databaseModule,
                networkModule,
                preferencesModule,
                repositoryModule,
                appModule,
            )
        }

        DynamicColors.applyToActivitiesIfAvailable(this)
        WeaverLocalization.initialize(this)
        NotificationHelper.createNotificationChannel(this)
        enqueuePeriodicNewsRefresh()
        applicationScope.launch { get<RemoteConfigApiKeyProvider>().refresh() }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(get<KoinWorkerFactory>())
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) Log.DEBUG else Log.INFO)
            .build()

    private fun enqueuePeriodicNewsRefresh() {
        val refreshRequest = PeriodicWorkRequestBuilder<RefreshNewsWorker>(
            REFRESH_INTERVAL_HOURS,
            TimeUnit.HOURS,
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            RefreshNewsWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            refreshRequest,
        )
        Timber.tag(TAG).d("Enqueued ${RefreshNewsWorker.WORK_NAME}")
    }

    companion object {
        private const val TAG = "MyApplication"
        private const val REFRESH_INTERVAL_HOURS = 6L
    }
}
