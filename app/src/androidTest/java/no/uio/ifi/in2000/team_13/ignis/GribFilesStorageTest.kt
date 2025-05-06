package no.uio.ifi.in2000.team_13.ignis

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.plus
import no.uio.ifi.in2000.team_13.ignis.service.GribFilesStorage
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream

class GribFilesStorageTest {
    private lateinit var context: Context
    private lateinit var gribFilesStorage: GribFilesStorage
    private val createdFiles = mutableListOf<File>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        gribFilesStorage = GribFilesStorage(context)
    }

    @After
    fun tearDown() {
        // Clean up any files created during tests
        createdFiles.forEach { if (it.exists()) it.delete() }
        createdFiles.clear()
    }

    @Test
    fun testMakeTempFile_createsFileWithCorrectContent() {
        val content = "test grib data".toByteArray()
        val inputStream: InputStream = ByteArrayInputStream(content)
        val updated = Clock.System.now()
        val time = updated.plus(1000, DateTimeUnit.Companion.MILLISECOND)

        val file = gribFilesStorage.makeTempFile(inputStream, updated, time)
        createdFiles.add(file)

        Assert.assertTrue(file.exists())
        Assert.assertTrue(file.name.endsWith(".grib2"))
        Assert.assertTrue(file.readBytes().contentEquals(content))
        Assert.assertTrue(file.absolutePath.startsWith(context.cacheDir.absolutePath))
    }

    @Test
    fun testMakeTempFile_uniqueNamesForDifferentTimestamps() {
        val content = "abc".toByteArray()
        val updated1 = Instant.Companion.fromEpochMilliseconds(1000)
        val updated2 = Instant.Companion.fromEpochMilliseconds(2000)
        val time1 = Instant.Companion.fromEpochMilliseconds(3000)
        val time2 = Instant.Companion.fromEpochMilliseconds(4000)

        val file1 = gribFilesStorage.makeTempFile(ByteArrayInputStream(content), updated1, time1)
        val file2 = gribFilesStorage.makeTempFile(ByteArrayInputStream(content), updated2, time2)
        createdFiles.add(file1)
        createdFiles.add(file2)

        Assert.assertNotEquals(file1.absolutePath, file2.absolutePath)
        Assert.assertTrue(file1.exists())
        Assert.assertTrue(file2.exists())
    }

    @Test
    fun testDeleteTempFile_deletesExistingFile() {
        val content = "delete me".toByteArray()
        val file = gribFilesStorage.makeTempFile(
            ByteArrayInputStream(content),
            Clock.System.now(),
            Clock.System.now()
        )
        Assert.assertTrue(file.exists())
        gribFilesStorage.deleteTempFile(file.absolutePath)
        Assert.assertFalse(file.exists())
    }

    @Test
    fun testDeleteTempFile_noExceptionIfFileDoesNotExist() {
        val fakePath = File(context.cacheDir, "nonexistent_file.grib2").absolutePath
        // Should not throw
        gribFilesStorage.deleteTempFile(fakePath)
    }

    @Test
    fun testMakeTempFile_throwsExceptionOnInvalidInput() {
        val brokenInput = object : InputStream() {
            override fun read(): Int = throw RuntimeException("Broken stream")
        }
        val updated = Clock.System.now()
        val time = updated

        try {
            gribFilesStorage.makeTempFile(brokenInput, updated, time)
            Assert.fail("Exception expected")
        } catch (e: Exception) {
            Assert.assertTrue(e.message?.contains("Broken stream") == true)
        }
    }

    @Test
    fun testMakeTempFile_fileIsInCacheDir() {
        val content = "cache dir test".toByteArray()
        val file = gribFilesStorage.makeTempFile(
            ByteArrayInputStream(content),
            Clock.System.now(),
            Clock.System.now()
        )
        createdFiles.add(file)
        Assert.assertTrue(file.parentFile?.absolutePath == context.cacheDir.absolutePath)
    }

    @Test
    fun testMakeTempFile_multipleFilesAreCreated() {
        val files = (1..5).map {
            val file = gribFilesStorage.makeTempFile(
                ByteArrayInputStream("file$it".toByteArray()),
                Instant.Companion.fromEpochMilliseconds(1000L * it),
                Instant.Companion.fromEpochMilliseconds(2000L * it)
            )
            createdFiles.add(file)
            file
        }
        files.forEach { Assert.assertTrue(it.exists()) }
        Assert.assertEquals(5, files.distinctBy { it.absolutePath }.size)
    }
}