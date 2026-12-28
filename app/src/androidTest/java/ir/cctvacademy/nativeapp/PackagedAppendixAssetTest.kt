package ir.cctvacademy.nativeapp

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import ir.cctvacademy.nativeapp.content.NativeAppendixRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.Rule
import org.junit.rules.Timeout

/** Runs against the installed APK: appendices are compiled in and their source data is not shipped. */
class PackagedAppendixAssetTest {
    @get:Rule
    val testTimeout: Timeout = Timeout.seconds(120)

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun allNineAppendicesAreCompiledIn() {
        listOf("apA", "apB", "apC", "apD", "apF", "apG", "apI").forEach { id ->
            assertNotNull("Missing compiled appendix $id", NativeAppendixRegistry.appendix(id))
        }
        assertEquals(141, NativeAppendixRegistry.appendixE.challenges.size)
        assertEquals(408, NativeAppendixRegistry.interviewQuestions.size)
    }

    @Test
    fun contentSourceFilesAreNotPackaged() {
        val shipped = context.assets.list("").orEmpty().filter {
            it.startsWith("appendix") || it.startsWith("chapter") || it.startsWith("content-samples")
        }
        assertEquals(emptyList<String>(), shipped)
    }
}
