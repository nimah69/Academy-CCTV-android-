package ir.cctvacademy.nativeapp

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import ir.cctvacademy.nativeapp.content.LabCategory
import ir.cctvacademy.nativeapp.content.LocalPracticeNavigator
import ir.cctvacademy.nativeapp.content.NativeContentBlock
import ir.cctvacademy.nativeapp.content.NativeContentRepository
import ir.cctvacademy.nativeapp.content.PracticeBlock
import ir.cctvacademy.nativeapp.content.SourceTrace
import ir.cctvacademy.nativeapp.data.AcademyDatabase
import ir.cctvacademy.nativeapp.data.AcademyRepository
import ir.cctvacademy.nativeapp.data.PracticeProgress
import ir.cctvacademy.nativeapp.ui.GeneratedLabBlock
import ir.cctvacademy.nativeapp.ui.NativeHtmlLabBlock
import ir.cctvacademy.nativeapp.ui.NativeWorkshopRenderer
import ir.cctvacademy.nativeapp.ui.PracticeScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class PracticeAndLabFlowTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun lessonPracticeReferenceOpensExactPracticeAndPersistsAnswer() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, AcademyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = AcademyRepository(database.academyDao())

        compose.setContent {
            MaterialTheme {
                PracticeReferenceNavigationHarness(repository)
            }
        }

        // The source fixture currently has no PracticeBlock instance, so this test
        // supplies a test-only reference while exercising the production renderer,
        // route argument, practice screen, answer evaluator, and Room repository.
        compose.onNodeWithText("رفتن به تمرین").performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag("practice-list").fetchSemanticsNodes().isNotEmpty()
        }
        // The list exists before the asynchronous content bundle is loaded.
        compose.waitUntil(20_000) {
            compose.onAllNodesWithTag("practice-card-practice:p7-3").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("practice-list").performScrollToNode(hasTestTag("practice-card-practice:p7-3"))
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag("practice-card-practice:p7-3")
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("تمرین مرتبط با درس").assertIsDisplayed()
        compose.onNodeWithTag("practice-card-practice:p7-3").assertIsDisplayed()

        compose.onNode(hasSetTextAction()).performTextInput("30")
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("بررسی پاسخ") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("بررسی پاسخ").performClick()
        compose.onNodeWithText("✓ پاسخ درست").assertIsDisplayed()

        compose.waitUntil(10_000) {
            runBlocking { repository.practiceProgress("practice:p7-3") != null }
        }
        assertEquals(
            PracticeProgress("practice:p7-3", answered = true, correct = true),
            runBlocking { repository.practiceProgress("practice:p7-3") }
        )
        database.close()
    }

    @Test
    fun auditedHtmlGeneratedAndWorkshopLabRenderersWork() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundle = runBlocking { NativeContentRepository.load(context) }
        assertNotNull("Audited content bundle must load", bundle)
        val labs = requireNotNull(bundle).labs
        val htmlLab = labs.single { it.source.sourceRef == "#t14 .lab[1]" }
        val generatedLab = labs.single { it.source.sourceRef == "#t16 .lab[1]" }
        val workshopLab = labs.first { it.category == LabCategory.WORKSHOP }

        compose.setContent {
            MaterialTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    NativeHtmlLabBlock(htmlLab)
                    GeneratedLabBlock(generatedLab)
                    NativeWorkshopRenderer(workshopLab)
                }
            }
        }

        // HTML-controls lab: execute the source-derived Ping interaction.
        compose.onNodeWithText("شبیه‌سازی Ping").performClick()
        compose.onNodeWithText("✓ Reply from 192.168.1.50", substring = true).performScrollTo().assertIsDisplayed()

        // JavaScript-generated lab: reveal the answer from an OSI concept card.
        compose.onNodeWithText("کابل و کانکتور").performScrollTo().performClick()
        compose.onNodeWithText("لایه ۱ — Physical", substring = true).performScrollTo().assertIsDisplayed()

        // Workshop is intentionally instructional rather than interactive.
        compose.onNodeWithContentDescription(workshopLab.source.sourceRef).performScrollTo().assertIsDisplayed()
    }
}

@Composable
private fun PracticeReferenceNavigationHarness(repository: AcademyRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "lesson") {
        composable("lesson") {
            val block = remember {
                PracticeBlock(
                    id = "test-practice-reference",
                    order = 1,
                    sourcePath = "test",
                    source = SourceTrace("#test-practice-reference"),
                    practiceId = "p7-3"
                )
            }
            CompositionLocalProvider(
                LocalPracticeNavigator provides { practiceId ->
                    navController.navigate("practice/${Uri.encode(practiceId)}")
                }
            ) {
                NativeContentBlock(block)
            }
        }
        composable(
            "practice/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            PracticeScreen(repository, it.arguments?.getString("id"))
        }
    }
}
