package dev.mkao.weaver.util.analytics

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.mkao.weaver.domain.analytics.CrashlyticsHelper

/**
 * Firebase-backed [CrashlyticsHelper]. Uses the [FirebaseCrashlytics]
 * singleton initialized by the google-services plugin.
 */
class AppCrashlyticsHelper : CrashlyticsHelper {

    override fun log(message: String) {
        FirebaseCrashlytics.getInstance().log(message)
    }

    override fun recordException(e: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }
}
