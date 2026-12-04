package dev.mkao.weaver.data.network

import dev.mkao.weaver.data.network.NewsApi.Companion.GNEWS_HOST
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Appends the `apikey` query parameter to requests targeting the GNews API.
 * The key is resolved at request time from [RemoteConfigApiKeyProvider].
 */
class GnewsApiKeyInterceptor(
    private val apiKeyProvider: RemoteConfigApiKeyProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != GNEWS_HOST) {
            return chain.proceed(request)
        }
        val url = request.url.newBuilder()
            .addQueryParameter(QUERY_API_KEY, apiKeyProvider.gnewsApiKey())
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }

    private companion object {
        const val QUERY_API_KEY = "apikey"
    }
}
