package dev.mkao.weaver.common.di

import com.google.firebase.analytics.FirebaseAnalytics
import dev.mkao.weaver.domain.analytics.AnalyticsHelper
import dev.mkao.weaver.domain.analytics.CrashlyticsHelper
import dev.mkao.weaver.util.analytics.AppCrashlyticsHelper
import dev.mkao.weaver.util.analytics.FirebaseAnalyticsHelper
import org.koin.dsl.module

val analyticsModule = module {
    single { FirebaseAnalytics.getInstance(get()) }
    single<AnalyticsHelper> { FirebaseAnalyticsHelper(get()) }
    single<CrashlyticsHelper> { AppCrashlyticsHelper() }
}
