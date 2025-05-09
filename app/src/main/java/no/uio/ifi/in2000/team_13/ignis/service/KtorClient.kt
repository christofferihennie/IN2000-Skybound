package no.uio.ifi.in2000.team_13.ignis.service

import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.BrowserUserAgent
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

/**
 * Dagger Hilt module for providing a configured Ktor [HttpClient] instance.
 * Sets up content negotiation, logging, caching, and user agent for network requests.
 */
@Module
@InstallIn(SingletonComponent::class)
object KtorClient {

    /**
     * Provides a singleton instance of [HttpClient] configured with JSON serialization,
     * logging, HTTP caching, and a custom user agent.
     *
     * @return The configured [HttpClient] instance.
     */
    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    isLenient = true
                    prettyPrint = true
                    ignoreUnknownKeys = true
                })
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.v("KtorLogger", message)
                    }
                }
                level = LogLevel.ALL
            }
            install(HttpCache)
            install(UserAgent) {
                agent = "IN2000 Team 13 - chrisihe@ifi.uio.no"
            }
            BrowserUserAgent()
            expectSuccess = true
        }
    }
}
