package dev.mkao.weaver.data.di

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.chuckerteam.chucker.api.RetentionManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dev.mkao.weaver.data.BuildConfig
import dev.mkao.weaver.data.network.GdeltApi
import dev.mkao.weaver.data.network.GnewsApiKeyInterceptor
import dev.mkao.weaver.data.network.NewsApi
import dev.mkao.weaver.data.network.RemoteConfigApiKeyProvider
import dev.mkao.weaver.data.network.YouTubeRssApi
import java.io.File
import java.util.concurrent.TimeUnit
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

private const val CACHE_SIZE_BYTES = 5L * 1024 * 1024
private const val CONNECT_TIMEOUT_SECONDS = 30L
private const val READ_TIMEOUT_SECONDS = 30L
private const val CHUCKER_MAX_CONTENT_LENGTH = 250_000L

val networkModule = module {
    single { RemoteConfigApiKeyProvider() }

    single {
        val context: Context = get()
        OkHttpClient.Builder()
            .cache(Cache(File(context.cacheDir, "http_cache"), CACHE_SIZE_BYTES))
            .addInterceptor(
                ChuckerInterceptor.Builder(context)
                    .collector(
                        ChuckerCollector(
                            context = context,
                            showNotification = true,
                            retentionPeriod = RetentionManager.Period.ONE_HOUR,
                        ),
                    )
                    .maxContentLength(CHUCKER_MAX_CONTENT_LENGTH)
                    .alwaysReadResponseBody(true)
                    .createShortcut(true)
                    .build(),
            )
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .addInterceptor(GnewsApiKeyInterceptor(get()))
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    single {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(NewsApi.BASE_URL)
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
    }

    single<NewsApi> { get<Retrofit>().create(NewsApi::class.java) }

    single<GdeltApi> {
        Retrofit.Builder()
            .baseUrl(GdeltApi.BASE_URL)
            .client(get())
            .addConverterFactory(MoshiConverterFactory.create(get()))
            .build()
            .create(GdeltApi::class.java)
    }

    single<YouTubeRssApi> {
        Retrofit.Builder()
            .baseUrl(YouTubeRssApi.BASE_URL)
            .client(get())
            .build()
            .create(YouTubeRssApi::class.java)
    }
}
