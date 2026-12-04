package dev.mkao.weaver.data.network

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dev.mkao.weaver.data.BuildConfig
import kotlinx.coroutines.tasks.await
import timber.log.Timber

/**
 * Provides the GNews API key at runtime via Firebase Remote Config so the key is
 * not baked into the APK. The local.properties/env value remains as the in-code
 * default until a value is published in the Firebase console.
 */
class RemoteConfigApiKeyProvider {

    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    init {
        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds =
                    if (BuildConfig.DEBUG) DEBUG_FETCH_INTERVAL_SECONDS else FETCH_INTERVAL_SECONDS
            },
        )
        remoteConfig.setDefaultsAsync(mapOf(KEY_GNEWS_API_KEY to BuildConfig.GNEWS_API_KEY))
    }

    fun gnewsApiKey(): String =
        remoteConfig.getString(KEY_GNEWS_API_KEY).ifBlank { BuildConfig.GNEWS_API_KEY }

    suspend fun refresh() {
        try {
            val activated = remoteConfig.fetchAndActivate().await()
            Timber.tag(TAG).d("Remote Config fetchAndActivate completed (activated=$activated)")
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Remote Config fetch failed; using cached/default values")
        }
    }

    companion object {
        const val KEY_GNEWS_API_KEY = "KEY_GNEWS_API_KEY"
        private const val TAG = "RemoteConfigApiKey"
        private const val DEBUG_FETCH_INTERVAL_SECONDS = 0L
        private const val FETCH_INTERVAL_SECONDS = 3600L
    }
}
