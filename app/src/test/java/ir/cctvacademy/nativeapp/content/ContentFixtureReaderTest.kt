package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ContentFixtureReaderTest {
    private val topics by lazy {
        val fixture = File("src/main/assets/content-samples-v1.json")
        assertTrue("Audited sample fixture must exist", fixture.isFile)
        ContentFixtureReader.readTopics(fixture.readText(Charsets.UTF_8))
    }

    @Test fun loadsRealSourceTopicsAndKeepsHtmlIdentityAndOrder() {
        listOf("t1", "t14", "t109", "t382").forEach { id ->
            val topic = topics[id]
            assertNotNull("Missing real source topic $id", topic)
            assertEquals(id, topic!!.sourceHtmlId)
            assertTrue(topic.source.sourceRef.isNotBlank())
            assertEquals(topic.blocks.map { it.order }.sorted(), topic.blocks.map { it.order })
        }
        assertEquals(1, topics.getValue("t1").learningNumber)
        assertEquals(17, topics.getValue("t14").learningNumber)
        assertEquals(124, topics.getValue("t109").learningNumber)
        assertEquals(10, topics.getValue("t382").learningNumber)
    }

    @Test fun rendersActualNestedTableStructureFromT109() {
        val table = topics.getValue("t109").blocks
            .flatMap { (it as? CalloutBlock)?.children.orEmpty() }
            .filterIsInstance<TableBlock>()
            .firstOrNull()
            ?: findNestedTable(topics.getValue("t109").blocks)
        assertNotNull(table)
        assertEquals("بدنه", table!!.rows.first().first().text)
        assertTrue(table.rows.first().first().header)
        assertEquals("Dome", table.rows[1][0].text)
        assertEquals("Bullet", table.rows[2][0].text)
        assertEquals(5, table.rows.size)
    }

    @Test fun preservesInlineCodeFromRealRouterLessonInReadingOrder() {
        val rich = flatten(topics.getValue("t382").blocks).filterIsInstance<RichTextBlock>()
        assertTrue("The source contains inline code spans", rich.isNotEmpty())
        val code = rich.flatMap { it.segments }.filter { it.isCode }.map { it.text }
        assertTrue(code.any { it.contains("0.0.0.0/0") })
        assertTrue(code.any { it.contains("0.0.0.0/0") })
    }

    @Test fun loadsActualStaticSvgAndDoesNotTreatMotionAsStatic() {
        val diagrams = flatten(topics.getValue("t1").blocks).filterIsInstance<DiagramBlock>()
        assertTrue("t1 has an audited static SVG diagram", diagrams.isNotEmpty())
        assertFalse(diagrams.first().animated)
        assertTrue(diagrams.first().svgMarkup.startsWith("<svg"))
        assertTrue(flatten(topics.getValue("t109").blocks).filterIsInstance<OmittedBlock>().isNotEmpty())
    }

    @Test fun parsesRealQuizQuestionsAndCorrectIndexes() {
        val fixture = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val quizzes = ContentFixtureReader.readQuizzes(fixture)
        assertEquals(7, quizzes.size)
        val router = quizzes.getValue("quiz:1f51f3638b7ae504")
        assertEquals("t1", router.topicId)
        assertEquals(listOf(1), router.correctOptionIndexes)
        assertEquals(4, router.options.size)
        assertTrue(router.explanation.isNotBlank())
    }

    @Test fun parsesRealWorkshopAsOrderedStepsAndAcceptanceCriteria() {
        val fixture = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val lab = ContentFixtureReader.readLabs(fixture).getValue("#t34 .lab[1]")
        assertEquals(LabCategory.WORKSHOP, lab.category)
        val workshop = WorkshopContentParser.parse(lab)
        assertTrue(workshop.title.contains("Packet Loss"))
        assertEquals(4, workshop.steps.size)
        assertTrue(workshop.steps.first().contains("ping -n 300 IP"))
        assertTrue(workshop.steps.first().contains("ping -c 300 IP"))
        assertTrue(workshop.acceptanceCriteria.single().contains("دو شاهد"))
    }

    @Test fun extractsRealHtmlControlAndScriptDependenciesWithoutExecutingThem() {
        val fixture = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val labs = ContentFixtureReader.readLabs(fixture)
        val ping = labs.getValue("#t14 .lab[1]")
        assertEquals(LabCategory.HTML_CONTROLS, ping.category)
        assertEquals(3, ping.controls.size)
        val generated = labs.getValue("#t15 .lab[1]")
        assertEquals(LabCategory.JAVASCRIPT_GENERATED, generated.category)
        assertEquals(listOf("ping-list", "ping-res"), generated.dynamicMountIds)
        assertEquals(323239, generated.scriptRefs.single().sourceBytes)
    }

    @Test fun calloutLabelIsNotRepeatedAsFirstChild() {
        val labelled = listOf("t1", "t382").flatMap { id -> flatten(topics.getValue(id).blocks) }
            .filterIsInstance<CalloutBlock>().filter { it.label != null }
        assertTrue(labelled.isNotEmpty())
        labelled.forEach { callout ->
            assertTrue(
                "label child still present in ${callout.source.sourceRef}",
                callout.children.none { it is TextFragmentBlock && it.source.sourceRef.endsWith(".1]") && it.source.safeRawHtml?.contains("class=\"lbl\"") == true },
            )
        }
    }
    @Test fun keepsSourceReferencesOnCalloutsAndNestedBlocks() {
        val callouts = flatten(topics.getValue("t382").blocks).filterIsInstance<CalloutBlock>()
        assertTrue(callouts.isNotEmpty())
        assertTrue(callouts.all { it.source.sourceRef.startsWith("#t382") })
        assertTrue(callouts.any { it.style == CalloutStyle.TRAP })
    }

    private fun findNestedTable(blocks: List<ContentBlock>): TableBlock? =
        blocks.firstNotNullOfOrNull { block ->
            when (block) {
                is TableBlock -> block
                is CalloutBlock -> findNestedTable(block.children)
                is ContainerBlock -> findNestedTable(block.children)
                else -> null
            }
        }

    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> =
        blocks.flatMap { block ->
            listOf(block) + when (block) {
                is CalloutBlock -> flatten(block.children)
                is ContainerBlock -> flatten(block.children)
                else -> emptyList()
            }
        }
}
