package ir.cctvacademy.nativeapp

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import ir.cctvacademy.nativeapp.content.AppendixEReader
import ir.cctvacademy.nativeapp.content.PackagedAppendixLoader
import ir.cctvacademy.nativeapp.content.PackagedInterviewQuestions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.Rule
import org.junit.rules.Timeout

/**
 * Exercises the packaged APK assets through Android AssetManager, rather than
 * reading the source files from the JVM test working directory.
 */
class PackagedAppendixAssetTest {
    @get:Rule
    val testTimeout: Timeout = Timeout.seconds(120)

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun allNineAppendixAssetsOpenFromThePackagedApk() {
        val standardAppendices = listOf(
            "appendix-a-native",
            "appendix-b-native",
            "appendix-c-native",
            "appendix-d-native",
            "appendix-f-native",
            "appendix-g-native",
            "appendix-i-native",
        )

        standardAppendices.forEach { baseName ->
            val appendix = PackagedAppendixLoader.load(baseName) { assetName ->
                context.assets.open(assetName)
            }
            assertNotNull("Could not open packaged asset $baseName", appendix)
        }

        val appendixE = PackagedAppendixLoader.loadFirstValid(
            "appendix-e-native",
            context.assets::open,
            AppendixEReader::read,
        )
        assertNotNull("Could not open packaged Appendix E", appendixE)
        assertEquals(141, appendixE!!.challenges.size)

        val appendixH = PackagedInterviewQuestions.load(context.assets::open)
        assertNotNull("Could not open packaged Appendix H", appendixH)
        assertEquals(408, appendixH!!.size)
    }
}
