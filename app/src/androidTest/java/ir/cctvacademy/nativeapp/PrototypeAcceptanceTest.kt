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
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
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
    private fun awaitStage(stage: String, timeoutMillis: Long = LOAD_TIMEOUT_MS, condition: () -> Boolean) {
        try {
            compose.waitUntil(timeoutMillis, condition)
        } catch (failure: Exception) {
            throw AssertionError("Acceptance test timed out during [$stage] after ${LOAD_TIMEOUT_MS}ms", failure)
        }
    }

    private fun waitUntilExists(
        stage: String,
        matcher: SemanticsMatcher,
        timeoutMillis: Long = LOAD_TIMEOUT_MS,
    ) {
        awaitStage(stage, timeoutMillis) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    // Lazy list items are not composed until scrolled to, so retry the scroll itself.
    private fun waitAndScrollTo(listTag: String, text: String) {
        awaitStage("scroll $listTag to text [$text]") {
            runCatching { compose.onNodeWithTag(listTag).performScrollToNode(hasText(text)) }.isSuccess
        }
    }

    private fun openChapterNine() {
        compose.onNodeWithTag("nav-topics").performClick()
        waitAndScrollTo("topics-list", "فصل ۹ — انواع دوربین و PTZ")
        compose.onNodeWithText("فصل ۹ — انواع دوربین و PTZ").performClick()
    }

    @Test
    fun quickSearchChipAndShortcutOpenTheirScreens() {
        compose.onNodeWithTag("chip-Ping").performClick()
        waitUntilExists("search opened with the chip query", hasSetTextAction() and hasText("Ping"))
        // The first search builds a normalized index from all compiled lesson packs.
        // On a cold emulator this CPU-heavy work can exceed the generic 10-second UI wait.
        waitUntilExists("search results shown", hasTestTag("search-result"), timeoutMillis = 30_000)

        compose.onNodeWithTag("nav-home").performClick()
        waitUntilExists("home shown again", hasTestTag("home-list"))
        compose.onNodeWithTag("home-list").performScrollToNode(hasTestTag("shortcut-ports"))
        compose.onNodeWithTag("shortcut-ports").performClick()
        waitUntilExists("ports appendix opened", hasTestTag("lesson-nav"))
    }

    @Test
    fun bookmarkedLessonIsListedFromTheMenu() {
        val title = "انواع بدنه: Dome، Bullet، Turret، Box"
        openChapterNine()
        waitUntilExists("chapter loaded", hasText(title))
        compose.onNodeWithText(title).performClick()
        waitUntilExists("bookmark key shown", hasContentDescription("نشان‌گذاری") or hasContentDescription("حذف نشان"))
        // A bookmark saved by an earlier run stays; only add it when missing.
        if (compose.onAllNodes(hasContentDescription("نشان‌گذاری")).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithContentDescription("نشان‌گذاری").performClick()
        }
        waitUntilExists("bookmark saved", hasContentDescription("حذف نشان"))
        compose.onNodeWithTag("nav-menu").performClick()
        compose.onNodeWithText("نشان‌ها").performClick()
        waitUntilExists("bookmark listed", hasText(title))
    }

    @Test
    fun lessonShowsKeyNoteAndQuickIndexJumpsToTheQuiz() {
        openChapterNine()
        val title = "انواع بدنه: Dome، Bullet، Turret، Box"
        waitUntilExists("chapter loaded", hasText(title))
        compose.onNodeWithText(title).performClick()
        waitUntilExists("lesson list", hasTestTag("topic-content-list"))
        compose.onNodeWithTag("topic-content-list").performScrollToIndex(0)
        waitUntilExists("key note shown", hasTestTag("lesson-key-note"))
        compose.onNodeWithTag("lesson-sections").performScrollToNode(hasText("آزمون"))
        compose.onNode(hasText("آزمون") and hasAnyAncestor(hasTestTag("lesson-sections"))).performClick()
        waitUntilExists("quiz reached", SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
    }

    @Test
    fun examShowsItsResultOnlyAfterFinishing() {
        compose.onNodeWithTag("nav-quiz").performClick()
        waitUntilExists("quiz setup shown", hasTestTag("quiz-start") and isEnabled())
        compose.onNodeWithText("امتحانی").performClick()
        compose.onNodeWithTag("quiz-list").performScrollToNode(hasTestTag("quiz-start"))
        compose.onNodeWithTag("quiz-start").performClick()
        waitUntilExists("first question", hasText("سؤال 1 از 10"))
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).onFirst()
            .performScrollTo().performClick()
        compose.onAllNodes(hasTestTag("quiz-score")).assertCountEquals(0)
        compose.onNodeWithTag("quiz-list").performScrollToNode(hasTestTag("quiz-finish"))
        compose.onNodeWithTag("quiz-finish").performClick()
        compose.onNodeWithText("تمام شود").performClick()
        waitUntilExists("score shown", hasTestTag("quiz-score"))
    }

    @Test
    fun practiceQuizGradesEachAnswer() {
        compose.onNodeWithTag("nav-quiz").performClick()
        waitUntilExists("quiz setup shown", hasTestTag("quiz-start") and isEnabled())
        compose.onNodeWithTag("quiz-list").performScrollToNode(hasTestTag("quiz-start"))
        compose.onNodeWithTag("quiz-start").performClick()
        waitUntilExists("first question", hasText("سؤال 1 از 10"))
        compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).onFirst()
            .performScrollTo().performClick()
        compose.onNodeWithTag("quiz-list").performScrollToNode(hasTestTag("quiz-next"))
        compose.onNodeWithText("ثبت پاسخ").performClick()
        compose.onNodeWithTag("quiz-list").performScrollToNode(hasText("بعدی"))
        compose.onNodeWithText("بعدی").assertIsDisplayed()
    }

    @Test
    fun opensHomeChapterRealLessonAndQuiz() {
        compose.onNodeWithText("آکادمی CCTV").assertIsDisplayed()
        compose.onNodeWithTag("academy-root-rtl").assertIsDisplayed()
        openChapterNine()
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
        openChapterNine()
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
        // Disposal of the off-screen item can lag behind the scroll on a slow emulator.
        compose.waitUntil(timeoutMillis = 10_000) { compose.onAllNodes(labField).fetchSemanticsNodes().isEmpty() }

        list.performScrollToNode(hasAnyDescendant(labField))
        compose.onNode(hasText("Dome") and hasClickAction()).assertExists()
    }

    @Test
    fun movesToNextAndPreviousLessonWithThePinnedKeys() {
        val title = "انواع بدنه: Dome، Bullet، Turret، Box"
        openChapterNine()
        waitUntilExists("chapter loaded", hasText(title))
        compose.onNodeWithText(title).performClick()

        // The keys are pinned below the lesson, so they are reachable without scrolling.
        waitUntilExists("lesson navigation shown", hasTestTag("lesson-nav"))
        compose.onNodeWithTag("lesson-previous").assertIsDisplayed().performClick()
        // The lesson before chapter 9 is the last migrated lesson of chapter 8 (t99).
        waitUntilExists("previous lesson opened", hasText("چرا چهره فرد نزدیک دوربین در شب سفید می‌شود؟"))

        compose.onNodeWithTag("lesson-next").assertIsDisplayed().performClick()
        waitUntilExists("returned to the first lesson", hasText(title))
    }

    @Test
    fun displaysImportedPracticeSamples() {
        compose.onNodeWithTag("nav-menu").performClick()
        compose.onNodeWithTag("menu-practice").performClick()
        waitUntilExists("practice content loaded", hasText("پاسخ‌داده‌شده:", substring = true))
        listOf(
            "محاسبهٔ میزبان‌های Subnet · عددی",
            "Access یا Trunk · تک‌گزینه‌ای",
            "پورت‌های بسته‌ماندنی · چندگزینه‌ای"
        ).forEach { label ->
            // PracticeCard appends the practice type to the title, so match the source title as a substring.
            compose.onNodeWithTag("practice-list").performScrollToNode(hasText(label, substring = true))
            compose.onNodeWithText(label, substring = true).assertIsDisplayed()
        }
        compose.onNodeWithTag("practice-list").performScrollToNode(hasText("پاسخ‌داده‌شده:", substring = true))
        compose.onNodeWithText("پاسخ‌داده‌شده:", substring = true).assertIsDisplayed()
    }

    @Test
    fun subnetPingMacAndChecklistWorkOnDevice() {
        compose.onNodeWithTag("nav-menu").performClick()
        compose.onNodeWithTag("menu-labs").performClick()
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
    fun themeTogglePersistsAndInternetIsGrantedForPictureUpload() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(
            PackageManager.PERMISSION_GRANTED,
            context.packageManager.checkPermission(Manifest.permission.INTERNET, context.packageName)
        )
        runBlocking { SettingsRepository(context).setDarkMode(false) }
        // Click only once the screen shows the stored value.
        waitUntilExists("light theme applied", hasTestTag("theme-light"))
        compose.onNodeWithContentDescription("تغییر پوسته").performClick()
        compose.waitUntil(5_000) { runBlocking { SettingsRepository(context).darkMode.first() } }
        assertTrue(runBlocking { SettingsRepository(context).darkMode.first() })
        waitUntilExists("dark theme applied", hasTestTag("theme-dark"))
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
        compose.onNodeWithTag("home-search").assertIsDisplayed()
        compose.onNodeWithTag("nav-topics").performClick()
        waitUntilExists("topics shown", hasText("فصل‌ها · 28 فصل"))
        compose.onNodeWithText("فصل‌ها · 28 فصل").assertIsDisplayed()
    }

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L
    }
}
