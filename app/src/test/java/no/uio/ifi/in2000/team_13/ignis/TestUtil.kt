package no.uio.ifi.in2000.team_13.ignis

import org.mockito.Mockito

object TestUtil {
    inline fun <reified T> mock(): T = Mockito.mock(T::class.java)
}

