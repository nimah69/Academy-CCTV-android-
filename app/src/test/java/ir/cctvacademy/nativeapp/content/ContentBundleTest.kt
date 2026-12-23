package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ir.cctvacademy.nativeapp.domain.toPracticeItem
import ir.cctvacademy.nativeapp.domain.validatePractice

class ContentBundleTest {
    @Test
    fun loadsAllFixtureSectionsFromOneBundleWithoutInventingMissingSections() {
        val json = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val bundle = ContentFixtureReader.readBundle(json)

        assertEquals(1, bundle.schemaVersion)
        assertEquals(
            "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            bundle.sourceHtmlSha256,
        )
        assertEquals(3, bundle.chapterGroups.size)
        assertEquals(14, bundle.topics.size)
        assertEquals(23, bundle.quizzes.size)
        assertEquals(13, bundle.practices.size)
        assertEquals(8, bundle.labs.size)

        // The current audited sample intentionally contains no appendix/scenario/reference records.
        assertTrue(bundle.appendices.isEmpty())
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }

    @Test
    fun mergesFirstChapterLessonWithoutLosingItsQuizReferencesOrSourceOrder() {
        val baseJson = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val lessonJson = File("src/main/assets/chapter1-t2-native.json").readText(Charsets.UTF_8)
        val base = ContentFixtureReader.readBundle(baseJson)
        val lesson = ContentFixtureReader.readBundle(lessonJson)
        val merged = ContentFixtureReader.mergeBundles(base, lesson)

        val topic = merged.topics.single { it.id == "t2" }
        assertEquals("LAN و WAN", topic.title)
        assertEquals(2, merged.quizzes.count { it.topicId == "t2" })
        assertEquals(10, topic.blocks.size)
        assertEquals(2, topic.blocks.filterIsInstance<QuizBlock>().size)
        assertEquals(1, topic.blocks.filterIsInstance<OmittedBlock>().size)
        val omittedFigure = topic.blocks.filterIsInstance<OmittedBlock>().single()
        assertEquals("#t2 5", omittedFigure.source.sourceRef)
        assertEquals("visual_asset_requires_native_asset_pipeline:figure", omittedFigure.reason)

        val quizzesById = merged.quizzes.associateBy { it.id }
        topic.blocks.filterIsInstance<QuizBlock>().forEach { ref ->
            assertTrue("Unresolved quiz reference: ${ref.quizId}", quizzesById.containsKey(ref.quizId))
        }

        val chapterOne = merged.chapterGroups.single { it.id == "group:nav-01" }
        assertTrue(chapterOne.topicIds.containsAll(listOf("t1", "t2", "t14", "t382")))
        assertTrue(chapterOne.topicIds.indexOf("t1") < chapterOne.topicIds.indexOf("t2"))
        assertTrue(chapterOne.topicIds.indexOf("t2") < chapterOne.topicIds.indexOf("t382"))
    }

    @Test
    fun bundlePreservesCrossReferencesAndStableIds() {
        val json = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val bundle = ContentFixtureReader.readBundle(json)
        val topicsById = bundle.topics.associateBy { it.id }
        val quizzesById = bundle.quizzes.associateBy { it.id }
        val labsBySourceRef = bundle.labs.associateBy { it.source.sourceRef }

        assertTrue(topicsById.keys.containsAll(listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")))
        assertTrue(bundle.practices.all { it.id.isNotBlank() && it.source.sourceRef.isNotBlank() })
        assertTrue(bundle.quizzes.all { it.id.isNotBlank() && it.topicId.isNotBlank() })
        assertTrue(bundle.labs.all { it.id.isNotBlank() && it.source.sourceRef.isNotBlank() })

        val chapterThreeBlocks = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")
            .flatMap { topicsById.getValue(it).blocks }
        val quizRefs = chapterThreeBlocks.filterIsInstance<QuizBlock>()
        val labRefs = chapterThreeBlocks.filterIsInstance<LabBlock>()
        assertEquals(16, quizRefs.size)
        assertEquals(3, labRefs.size)
        assertTrue(quizRefs.all { quizzesById.containsKey(it.quizId) })
        assertFalse(labRefs.any { ref -> labsBySourceRef.values.none { it.id == ref.labId } })
        assertTrue(labRefs.all { it.source.sourceRef in labsBySourceRef })
        assertEquals(
            setOf(LabCategory.HTML_CONTROLS, LabCategory.JAVASCRIPT_GENERATED, LabCategory.WORKSHOP),
            bundle.labs.map { it.category }.toSet(),
        )
    }
    @Test
    fun auditedPracticesAdaptToNativeCardsAndPreserveSourceAnswerTypes() {
        val json = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val practices = ContentFixtureReader.readBundle(json).practices
        val cards = practices.map { it.toPracticeItem() }

        assertEquals(practices.size, cards.size)
        assertEquals(practices.map { it.id }, cards.map { it.id })
        // The audited fixture contains four real source types; it has no ORDER record.
        assertEquals(setOf("single", "multi", "numeric", "spot"), cards.map { it.type }.toSet())

        practices.zip(cards).forEach { (source, card) ->
            assertEquals(source.title, card.title)
            assertEquals(source.prompt, card.question)
            assertEquals(source.options, card.options)
            val accepted = when (val answer = source.answer) {
                is PracticeAnswer.Single -> validatePractice(card, selected = setOf(answer.optionIndex))
                is PracticeAnswer.Multiple -> validatePractice(card, selected = answer.optionIndexes.toSet())
                is PracticeAnswer.Numeric -> validatePractice(card, numericInput = answer.value.toString())
                is PracticeAnswer.Ordered -> validatePractice(card, order = answer.optionIndexes)
                is PracticeAnswer.Spot -> validatePractice(card, spot = answer.zoneKey)
            }
            assertTrue("Native answer mapping failed for ${source.id}", accepted)
        }
    }

    @Test
    fun resolvesPracticeReferencesByNativeIdSourceIdAndSourceRef() {
        val json = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val practices = ContentFixtureReader.readBundle(json).practices
        val expected = practices.first()

        assertEquals(expected, resolvePracticeReference(expected.id, practices))
        assertEquals(expected, resolvePracticeReference(expected.sourcePracticeId, practices))
        assertEquals(expected, resolvePracticeReference(expected.source.sourceRef, practices))
        assertEquals(null, resolvePracticeReference("missing-practice-reference", practices))
    }

    @Test
    fun orderedPracticeAdapterIsCoveredWithoutInventingAnAuditedSourceRecord() {
        val source = AcademyPractice(
            id = "test-order",
            source = SourceTrace(sourceRef = "#test-order"),
            sourcePracticeId = "test-order",
            sourceTopicLearningNumber = 1,
            topicId = null,
            bankNumber = 1,
            level = 1,
            type = PracticeType.ORDER,
            title = "ترتیب آزمایشی",
            prompt = "موارد را مرتب کن",
            options = listOf("اول", "دوم"),
            answer = PracticeAnswer.Ordered(listOf(1, 0)),
            explanation = "",
            commonError = "",
            safetyNote = null,
        )

        val card = source.toPracticeItem()
        assertEquals("order", card.type)
        assertEquals(listOf(1, 0), card.answerIndices)
        assertTrue(validatePractice(card, order = listOf(1, 0)))
    }

}
