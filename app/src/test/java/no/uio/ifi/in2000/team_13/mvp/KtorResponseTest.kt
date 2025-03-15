package no.uio.ifi.in2000.team_13.mvp

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team_13.mvp.data.groundForecast.NowForecastDataSource
import org.junit.Test
import org.junit.Assert.*

class KtorResponseTest {

    @Test
    fun `Ktor nowcast datasource`() = runBlocking {
        val mockClient = HttpClient(CIO)

        val nowForecastDataSource = NowForecastDataSource(mockClient)

        assertEquals(200, nowForecastDataSource.fetchNowForecast(0f, 0f))
    }
}