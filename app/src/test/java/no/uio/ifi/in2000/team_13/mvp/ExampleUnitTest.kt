package no.uio.ifi.in2000.team_13.mvp

import android.util.Log
import com.ph.grib2tools.grib2file.GribSection1
import com.ph.grib2tools.grib2file.RandomAccessGribFile
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun gribfileReader() {
        val filePath: String =
            "/Users/christofferhennie/Library/CloudStorage/OneDrive-UniversitetetiOslo/prosa/V25/IN2000/mvp/gribData_1742302639460.grb2"
        val inputStream: InputStream = Files.newInputStream(Paths.get(filePath))
        val gribFile: RandomAccessGribFile = RandomAccessGribFile("testdata", filePath)
        gribFile.importFromStream(inputStream, 0)

        val section1: GribSection1 = gribFile.section1
        Log.d("ParseGribData", "Section 1: ${section1.year}")

        assertEquals(1, 1)
    }
}