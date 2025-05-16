package no.uio.ifi.in2000.team_13.ignis.data.datasource

import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.BrowserUserAgent
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.UserAgentConfig
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.LoggingConfig
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

/**
 * Dagger Hilt module for providing a configured Ktor [io.ktor.client.HttpClient] instance.
 * Sets up content negotiation, logging, caching, and user agent for network requests.
 */
@Module
@InstallIn(SingletonComponent::class)
object KtorClient {

    /**
     * Provides a singleton instance of [io.ktor.client.HttpClient] configured with JSON serialization,
     * logging, HTTP caching, and a custom user agent.
     *
     * @return The configured [io.ktor.client.HttpClient] instance.
     */
    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = HttpClient(OkHttp) {
        HttpClientConfig.install(ContentNegotiation) {
            json(Json {
                isLenient = true
                prettyPrint = true
                ignoreUnknownKeys = true
            })
        }
        HttpClientConfig.install(Logging) {
            LoggingConfig.logger = object : Logger {
                override fun log(message: String) {
                    Log.v("KtorLogger", message)
                }
            }
            LoggingConfig.level = LogLevel.ALL
        }
        HttpClientConfig.install(HttpCache.Companion)
        HttpClientConfig.install(UserAgent) {
            UserAgentConfig.agent = "IN2000 Team 13 - chrisihe@ifi.uio.no"
        }
        BrowserUserAgent()
        expectSuccess = true
    }
}