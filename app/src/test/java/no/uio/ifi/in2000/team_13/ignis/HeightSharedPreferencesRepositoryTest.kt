package no.uio.ifi.in2000.team_13.ignis

import android.content.Context
import android.content.SharedPreferences
import no.uio.ifi.in2000.team_13.ignis.data.repository.heightSharedPreference.HeightSharedPreferenceRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.anyInt
import org.mockito.Mockito.anyString
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class HeightSharedPreferencesRepositoryTest {

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    private lateinit var repository: HeightSharedPreferenceRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(mockContext.getSharedPreferences("height", Context.MODE_PRIVATE)).thenReturn(
            mockSharedPreferences
        )
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)
    }

    @Test
    fun `saveHeight stores the correct value`() {
        repository = HeightSharedPreferenceRepository(mockContext)
        val height = 172
        repository.saveHeight(height)
        verify(mockContext).getSharedPreferences("height", Context.MODE_PRIVATE)
        verify(mockSharedPreferences).edit()
        verify(mockEditor).putInt("height", height)
        verify(mockEditor).apply()
    }

    @Test
    fun `getHeight retrieves the stored value`() {
        repository = HeightSharedPreferenceRepository(mockContext)
        `when`(mockSharedPreferences.getInt("height", 0)).thenReturn(185)
        val result = repository.getHeight()
        assertEquals(185, result)
        verify(mockContext).getSharedPreferences("height", Context.MODE_PRIVATE)
        verify(mockSharedPreferences).getInt("height", 0)
    }

    @Test
    fun `getHeight returns default when not set`() {
        repository = HeightSharedPreferenceRepository(mockContext)
        `when`(mockSharedPreferences.getInt("height", 0)).thenReturn(0)
        val result = repository.getHeight()
        assertEquals(0, result)
        verify(mockContext).getSharedPreferences("height", Context.MODE_PRIVATE)
        verify(mockSharedPreferences).getInt("height", 0)
    }
}
