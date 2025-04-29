package no.uio.ifi.in2000.team_13.ignis

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team_13.ignis.data.datasource.groundForecast.NowForecastDataSource
import org.junit.Assert.assertEquals
import org.junit.Test

class KtorResponseTest {

    @Test
    fun `Ktor nowcast datasource`() = runBlocking {
        val mockClient = HttpClient(CIO)

        val nowForecastDataSource = NowForecastDataSource(mockClient)

        assertEquals(200, nowForecastDataSource.fetchNowForecast(0.0, 0.0))
    }
}