package ir.cctvacademy.nativeapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.isEnabled
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import ir.cctvacademy.nativeapp.data.AcademyDatabase
import ir.cctvacademy.nativeapp.data.AcademyRepository
import ir.cctvacademy.nativeapp.data.PracticeProgress
import ir.cctvacademy.nativeapp.data.QuizProgress
import ir.cctvacademy.nativeapp.data.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PrototypeAcceptanceTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    // Content and progress load on background dispatchers, which Compose's idle
    // synchronization does not track, so wait for the UI that depends on them.
    // Include the current user-visible stage in failures to make CI timeouts actionable.
    private fun awaitStage(stage: String, condition: () -> Boolean) {
        try {
            compose.waitUntil(LOAD_TIMEOUT_MS, condition)
        } catch (failure: Exception) {
            throw AssertionError("Acceptance test timed out during [$stage] after ${LOAD_TIMEOUT_MS}ms", failure)
        }
    }

    private fun waitUntilExists(stage: String, matcher: SemanticsMatcher) {
        awaitStage(stage) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    // Lazy list items are not composed until scrolled to, so retry the scroll itself.
    private fun waitAndScrollTo(listTag: String, text: String) {
        awaitStage("scroll $listTag to text [$text]") {
            runCatching { compose.onNodeWithTag(listTag).performScrollToNode(hasText(text)) }.isSuccess
        }
    }

    @Test
    fun opensHomeChapterRealLessonAndQuiz() {
        compose.onNodeWithText("آکادمی CCTV").assertIsDisplayed()
        compose.onNodeWithTag("academy-root-rtl").assertIsDisplayed()
        waitAndScrollTo("home-list", "فصل ۹ — انواع دوربین و PTZ")
        compose.onNodeWithText("فصل ۹ — انواع دوربین و PTZ").performClick()
        waitUntilExists("chapter loaded: real lesson title", hasText("انواع بدنه: Dome، Bullet، Turret، Box"))
        compose.onAllNodesWithText("انواع بدنه: Dome، Bullet، Turret، Box").assertCountEquals(1)
        compose.onNodeWithText("انواع بدنه: Dome، Bullet، Turret، Box").assertIsDisplayed().performClick()
        // LazyColumn composes only visible blocks; explicitly bring the source quiz into view.
        compose.onNodeWithTag("topic-content-list").performScrollToNode(
            hasAnyDescendant(
                hasText("برای دیوار یا محوطهٔ بیرونی با نیاز به IR قوی و جهت دید مشخص", substring = true)
            )
        )
        // The first option of this topic's quiz ("Bullet") is the correct one.
        waitUntilExists("quiz options loaded: radio button", SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).onFirst()
            .performScrollTo().performClick()
        // The submit button stays disabled until saved quiz results are read from Room.
        waitUntilExists("quiz submit enabled after saved results load", hasText("ثبت پاسخ") and isEnabled())
        compose.onNodeWithText("ثبت پاسخ").performScrollTo().performClick()
        waitUntilExists("quiz feedback displayed after submit", hasText("✓ درست"))
        compose.onNodeWithText("✓ درست").performScrollTo().assertIsDisplayed()
    }

    // Lazy lists dispose off-screen items; lab input must still be there after scrolling back.
    @Test
    fun keepsLabSelectionAfterScrollingAwayAndBack() {
        waitAndScrollTo("home-list", "فصل ۹ — انواع دوربین و PTZ")
        compose.onNodeWithText("فصل ۹ — انواع دوربین و PTZ").performClick()
        waitUntilExists("chapter loaded", hasText("انواع بدنه: Dome، Bullet، Turret، Box"))
        compose.onNodeWithText("انواع بدنه: Dome، Bullet، Turret، Box").performClick()
        val labField = hasText("ورودی داخل ساختمان")
        waitUntilExists("topic content shown", hasTestTag("topic-content-list"))
        val list = compose.onNodeWithTag("topic-content-list")
        list.performScrollToNode(hasAnyDescendant(labField))
        compose.onAllNodes(hasText("—") and hasClickAction()).onFirst().performScrollTo().performClick()
        compose.onNode(hasText("Dome") and hasClickAction()).performClick()
        compose.onNode(hasText("Dome") and hasClickAction()).assertExists()

        list.performScrollToIndex(0)
        compose.onAllNodes(labField).assertCountEquals(0)

        list.performScrollToNode(hasAnyDescendant(labField))
        compose.onNode(hasText("Dome") and hasClickAction()).assertExists()
    }

    @Test
    fun movesToNextAndPreviousLessonFromTheEndOfALesson() {
        val title = "انواع بدنه: Dome، Bullet، Turret، Box"
        waitAndScrollTo("home-list", "فصل ۹ — انواع دوربین و PTZ")
        compose.onNodeWithText("فصل ۹ — انواع دوربین و PTZ").performClick()
        waitUntilExists("chapter loaded", hasText(title))
        compose.onNodeWithText(title).performClick()

        awaitStage("scroll to lesson navigation") {
            runCatching { compose.onNodeWithTag("topic-content-list").performScrollToNode(hasTestTag("lesson-nav")) }.isSuccess
        }
        compose.onNodeWithTag("lesson-previous").performScrollTo().performClick()
        // The lesson before chapter 9 is the last migrated lesson of chapter 8 (t99).
        waitUntilExists("previous lesson opened", hasText("چرا چهره فرد نزدیک دوربین در شب سفید می‌شود؟"))

        awaitStage("scroll to navigation of previous lesson") {
            runCatching { compose.onNodeWithTag("topic-content-list").performScrollToNode(hasTestTag("lesson-nav")) }.isSuccess
        }
        compose.onNodeWithTag("lesson-next").performScrollTo().performClick()
        waitUntilExists("returned to the first lesson", hasText(title))
    }

    @Test
    fun displaysImportedPracticeSamples() {
        compose.onNodeWithText("تمرین").performClick()
        waitUntilExists("practice content loaded", hasText("تمرین بارگذاری‌شده از محتوای ممیزی‌شده", substring = true))
        listOf(
            "محاسبهٔ میزبان‌های Subnet · numeric",
            "شناخت اجزای کواکسیال · spot",
            "Access یا Trunk · single",
            "پورت‌های بسته‌ماندنی · multi"
        ).forEach { label ->
            compose.onNodeWithTag("practice-list").performScrollToNode(hasText(label))
            compose.onNodeWithText(label).assertIsDisplayed()
        }
        compose.onNodeWithTag("practice-list").performScrollToNode(hasText("تمرین بارگذاری‌شده از محتوای ممیزی‌شده", substring = true))
        compose.onNodeWithText("تمرین بارگذاری‌شده از محتوای ممیزی‌شده", substring = true).assertIsDisplayed()
    }

    @Test
    fun subnetPingMacAndChecklistWorkOnDevice() {
        compose.onNodeWithTag("nav-labs").performClick()
        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("محاسبه"))
        compose.onNodeWithText("محاسبه").performClick()
        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("Network: 192.168.10.64", substring = true))
        compose.onNodeWithText("Network: 192.168.10.64", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("شبیه‌سازی Ping"))
        compose.onNodeWithText("شبیه‌سازی Ping").performClick()
        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("✓ Reply from 192.168.1.50", substring = true))
        compose.onNodeWithText("✓ Reply from 192.168.1.50", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("ارسال فریم"))
        compose.onNodeWithText("ارسال فریم").performClick()
        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("Flooding", substring = true))
        compose.onNodeWithText("Flooding", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("labs-list").performScrollToNode(hasText("1. نام کاربری و رمز عبور"))
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)).onFirst().performClick()
        // The checklist is one tall LazyColumn item; scroll the descendant itself, not just its parent item.
        compose.onNodeWithText("1 از 17 بررسی شده").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun themeTogglePersistsAndAppHasNoInternetPermission() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            context.packageManager.checkPermission(Manifest.permission.INTERNET, context.packageName)
        )
        runBlocking { SettingsRepository(context).setDarkMode(false) }
        compose.onNodeWithContentDescription("تغییر پوسته").performClick()
        compose.waitUntil(5_000) { runBlocking { SettingsRepository(context).darkMode.first() } }
        assertTrue(runBlocking { SettingsRepository(context).darkMode.first() })
        compose.onNodeWithContentDescription("تغییر پوسته").performClick()
        compose.waitUntil(5_000) { !runBlocking { SettingsRepository(context).darkMode.first() } }
        assertFalse(runBlocking { SettingsRepository(context).darkMode.first() })
    }

    @Test
    fun roomProgressSurvivesDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "prototype-acceptance-test.db"
        context.deleteDatabase(name)
        val firstDb = Room.databaseBuilder(context, AcademyDatabase::class.java, name).build()
        val firstRepo = AcademyRepository(firstDb.academyDao())
        firstRepo.markVisited("t109")
        firstRepo.recordQuiz("t109", true)
        firstRepo.markPracticeAnswered("p3-1", true)
        firstRepo.markPracticeAnswered("p5-2", false)
        firstDb.close()

        val secondDb = Room.databaseBuilder(context, AcademyDatabase::class.java, name).build()
        val secondRepo = AcademyRepository(secondDb.academyDao())
        assertEquals(1, secondRepo.visitedCount())
        assertEquals(QuizProgress("t109", 1, 1), secondRepo.quizProgress("t109"))
        assertEquals(PracticeProgress("p3-1", true, true), secondDb.academyDao().practice("p3-1"))
        assertEquals(PracticeProgress("p5-2", true, false), secondDb.academyDao().practice("p5-2"))
        secondDb.close()
        context.deleteDatabase(name)
        Unit // JUnit 4 test methods must return void.
    }

    @Test
    fun smallPhoneLayoutAndPersianHomeAreVisible() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val widthDp = context.resources.displayMetrics.widthPixels / context.resources.displayMetrics.density
        assertTrue("Expected a compact phone viewport, got $widthDp dp", widthDp <= 430f)
        compose.onNodeWithText("آکادمی CCTV").assertIsDisplayed()
        compose.onNodeWithTag("home-list").performScrollToNode(hasText("فصل‌ها · 27 فصل"))
        compose.onNodeWithText("فصل‌ها · 27 فصل").assertIsDisplayed()
    }

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L
    }
}
