package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ucar.nc2.Dimension
import ucar.nc2.dataset.CoordinateAxis1D
import ucar.nc2.dt.GridCoordSystem
import ucar.nc2.dt.grid.GeoGrid
import ucar.unidata.geoloc.LatLonPoint
import kotlin.math.abs
import ucar.ma2.Array as UcarArray

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class ReadIsobaricGribDataTesting {

    private lateinit var readIsobaricGribData: ReadIsobaricGribData
    private lateinit var mockGrid: GeoGrid
    private lateinit var mockCoordSys: GridCoordSystem
    private lateinit var mockXAxis: CoordinateAxis1D
    private lateinit var mockYAxis: CoordinateAxis1D
    private lateinit var mockZDim: Dimension
    private lateinit var mockDataArray: UcarArray

    @Before
    fun init() {
        readIsobaricGribData = ReadIsobaricGribData()
        // Setup common mocks needed for getValueAtLocation
        mockGrid = mock()
        mockCoordSys = mock()
        mockXAxis = mock()
        mockYAxis = mock()
        mockZDim = mock()
        mockDataArray = mock()

        // Basic stubbing for coordinate system and axes
        whenever(mockGrid.coordinateSystem).thenReturn(mockCoordSys)
        whenever(mockCoordSys.xHorizAxis).thenReturn(mockXAxis)
        whenever(mockCoordSys.yHorizAxis).thenReturn(mockYAxis)
        // Assume grid has a vertical dimension by default in setup
        whenever(mockGrid.zDimension).thenReturn(mockZDim)
        whenever(mockZDim.length).thenReturn(5) // Example: 5 vertical levels
    }

    @Test
    fun `test estimate height at sea level`() {
        val pressureLevel = 1013.25 // hPa
        val temperature = 288.15 // K (15°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 0m, actual: $estimatedHeight",
            estimatedHeight == 0.0
        )
    }

    @Test
    fun `test estimate height to 2000 meter`() {
        val pressureLevel = 795.0 // hPa
        val temperature = 275.0 // K
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 2000m, actual: $estimatedHeight ",
            abs(estimatedHeight - 2000) < 100
        )
    }

    @Test
    fun `test estimated height to 5000 meter`() {
        val pressureLevel = 540.0 // hPa
        val temperature = 255.0 // K (-50°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 5000m, actual: $estimatedHeight ",
            abs(estimatedHeight - 5000) < 500
        )
    }

    @Test
    fun `test estimated height to 10 000 meter`() {
        val pressureLevel = 265.0 // hPa
        val temperature = 223.15 // K (10°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be between 10k and 8k meters, actual: $estimatedHeight ",
            (10_000 > estimatedHeight) && (estimatedHeight > 8000)
        )
    }

    @Test
    fun `getValueAtLocation returns correct value when point is found`() {
        // Arrange
        val lat = 60.0
        val lon = 10.0
        val levelIndex = 2
        val expectedValue = 273.15 // Example temperature in Kelvin
        val point = LatLonPoint.create(lat, lon)
        val foundIndices = intArrayOf(10, 5) // Example valid indices

        // Stubbing specific to this test
        whenever(mockCoordSys.findXYindexFromLatLon(lat, lon, null)).thenReturn(foundIndices)
        whenever(
            mockGrid.readDataSlice(
                0,
                levelIndex,
                foundIndices[1],
                foundIndices[0]
            )
        ).thenReturn(mockDataArray)
        whenever(mockDataArray.getDouble(0)).thenReturn(expectedValue)

        // Act
        val actualValue = readIsobaricGribData.getValueAtLocation(mockGrid, point, levelIndex)

        // Assert
        if (actualValue != null) {
            assertEquals(expectedValue, actualValue, 0.001)
        } // Use delta for double comparison

        verify(mockCoordSys).findXYindexFromLatLon(lat, lon, null)
        verify(mockGrid).readDataSlice(0, levelIndex, foundIndices[1], foundIndices[0])
    }

    @Test
    fun `getValueAtLocation returns fallback value when point is not found`() {
        // Arrange
        val lat = 99.0 // Invalid latitude likely outside grid bounds
        val lon = 190.0 // Invalid longitude likely outside grid bounds
        val levelIndex = 1
        val point = LatLonPoint.create(lat, lon)
        val notFoundIndices = intArrayOf(-1, -1) // Indices indicating point not found
        val expectedFallbackValue = 250.0 // Value at the center point

        // Stubbing specific to this test
        whenever(mockCoordSys.findXYindexFromLatLon(any(), any(), anyOrNull())).thenReturn(
            notFoundIndices
        )
        // Stubbing the fallback mechanism (using center point)
        whenever(mockXAxis.size).thenReturn(100.0.toLong()) // Example grid size
        whenever(mockYAxis.size).thenReturn(50.0.toLong())  // Example grid size
        val fallbackXIndex = 50 // (100 / 2)
        val fallbackYIndex = 25 // (50 / 2)
        whenever(mockGrid.readDataSlice(0, levelIndex, fallbackYIndex, fallbackXIndex)).thenReturn(
            mockDataArray
        )
        whenever(mockDataArray.getDouble(0)).thenReturn(expectedFallbackValue) // Value for the fallback point

        // Act
        val actualValue = readIsobaricGribData.getValueAtLocation(mockGrid, point, levelIndex)

        // Assert
        // This test verifies the current fallback behavior to the center point.
        if (actualValue != null) {
            assertEquals(expectedFallbackValue, actualValue, 0.001)
        }
        verify(mockCoordSys, times(2)).findXYindexFromLatLon(
            any(),
            any(),
            anyOrNull()
        ) // Original and normalized lon attempt
        verify(mockGrid).readDataSlice(0, levelIndex, fallbackYIndex, fallbackXIndex)
    }

    @Test
    fun `getValueAtLocation returns null when grid read fails`() {
        // Arrange
        val lat = 60.0
        val lon = 10.0
        val levelIndex = 2
        val point = LatLonPoint.create(lat, lon)
        val foundIndices = intArrayOf(10, 5)

        // Stubbing specific to this test
        whenever(mockCoordSys.findXYindexFromLatLon(lat, lon, null)).thenReturn(foundIndices)
        whenever(mockGrid.readDataSlice(anyInt(), anyInt(), anyInt(), anyInt())).thenThrow(
            RuntimeException("Simulated read error")
        )
        whenever(mockGrid.name).thenReturn("TestGrid") // For logging

        // Act
        val actualValue = readIsobaricGribData.getValueAtLocation(mockGrid, point, levelIndex)

        // Assert
        assertEquals(null, actualValue)
        verify(mockGrid).readDataSlice(0, levelIndex, foundIndices[1], foundIndices[0])
    }
}
