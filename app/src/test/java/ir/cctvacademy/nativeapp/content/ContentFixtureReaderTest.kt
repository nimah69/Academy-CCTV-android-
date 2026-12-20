package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ContentFixtureReaderTest {
    private val fixture by lazy {
        val file = File("src/main/assets/content-samples-v1.json")
        assertTrue("Audited sample fixture must exist", file.isFile)
        file.readText(Charsets.UTF_8)
    }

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
            // Sibling order follows the full source node path (11 < 11.3 < 13): a caption preserved from
            // inside an omitted motion block keeps its real nested path.
            val keys = topic.blocks.map { b -> b.sourcePath.split(".").map { it.toInt() } }
            val sortedKeys = keys.sortedWith { a, b ->
                a.zip(b).firstOrNull { (x, y) -> x != y }?.let { (x, y) -> x.compareTo(y) } ?: a.size.compareTo(b.size)
            }
            assertEquals(sortedKeys, keys)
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
        // 7 quizzes of the four audited sample topics + 16 of chapter 3 (t16-t24, t33).
        assertEquals(7, quizzes.values.count { it.topicId in setOf("t1", "t14", "t109", "t382") })
        assertEquals(16, quizzes.values.count { it.topicId in chapter3 })
        assertEquals(23, quizzes.size)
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
    @Test fun preservesEducationalCaptionFromInsideOmittedMotion() {
        val blocks = topics.getValue("t14").blocks
        val motionIndex = blocks.indexOfFirst { it is OmittedBlock }
        assertTrue("t14 must still omit the animation", motionIndex >= 0)
        val caption = blocks[motionIndex + 1]
        assertEquals("#t14::node[11.3]", caption.source.sourceRef)
        // data-class toString carries paragraph text or rich-text segment text.
        val text = caption.toString()
        assertTrue("caption text must be kept", text.contains("سلامت سرویس"))
        // Animation title is presentation only and must not leak back as content.
        assertFalse(flatten(blocks).any { it !is OmittedBlock && it.source.sourceRef.endsWith("node[11.1]") })
    }

    @Test fun keepsSourceReferencesOnCalloutsAndNestedBlocks() {
        val callouts = flatten(topics.getValue("t382").blocks).filterIsInstance<CalloutBlock>()
        assertTrue(callouts.isNotEmpty())
        assertTrue(callouts.all { it.source.sourceRef.startsWith("#t382") })
        assertTrue(callouts.any { it.style == CalloutStyle.TRAP })
    }

    @Test fun chapterGroupsKeepStableIdsSeparateFromTitles() {
        val groups = ContentFixtureReader.readChapterGroups(fixture)
        assertEquals(listOf("group:nav-01", "group:nav-03", "group:nav-09"), groups.map { it.id })
        assertEquals("فصل ۳ — مدل OSI و پروتکل‌های لایه‌ها", groups[1].title)
        assertEquals(listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33"), groups[1].topicIds)

        val topics = ContentFixtureReader.readTopics(fixture)
        assertEquals("group:nav-01", topics.getValue("t1").chapterGroupId)
        assertEquals("group:nav-03", topics.getValue("t16").chapterGroupId)
        assertEquals("group:nav-09", topics.getValue("t109").chapterGroupId)
    }

    private val chapter3 = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")

    @Test fun chapter3IsMigratedCompletelyInSourceOrder() {
        assertEquals(chapter3, topics.keys.filter { it in chapter3 })
        assertEquals((31..40).toList(), chapter3.map { topics.getValue(it).learningNumber })
        chapter3.forEach { id ->
            val t = topics.getValue(id)
            assertEquals(id, t.sourceHtmlId)
            assertTrue("$id has blocks", t.blocks.isNotEmpty())
            assertEquals("#$id", t.source.sourceRef)
            val paths = flatten(t.blocks).map { it.sourcePath }
            assertEquals("$id duplicate source paths", paths.size, paths.toSet().size)
            assertTrue(flatten(t.blocks).all { it.source.sourceRef.startsWith("#$id") })
        }
    }

    @Test fun chapter3KeepsEveryTableDiagramQuizAndLabOfTheSource() {
        val all = chapter3.flatMap { flatten(topics.getValue(it).blocks) }
        assertEquals(2, all.count { it is TableBlock })
        assertEquals(3, all.count { it is DiagramBlock })      // t18, t20, t22 static SVG
        assertEquals(6, all.count { it is OmittedBlock })      // only the 6 motion animations
        assertEquals(1, all.count { it is ImagePlaceholderBlock }) // t17 external photo -> offline placeholder
        assertEquals(16, all.count { it is QuizBlock })
        assertEquals(3, all.count { it is LabBlock })
        assertTrue(all.filterIsInstance<DiagramBlock>().none { it.animated })
        // every quiz/lab reference resolves to a real fixture record
        val quizzes = ContentFixtureReader.readQuizzes(File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8))
        val labs = ContentFixtureReader.readLabs(File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8))
        assertTrue(all.filterIsInstance<QuizBlock>().all { quizzes.values.any { q -> q.id == it.quizId } })
        assertTrue(all.filterIsInstance<LabBlock>().all { labs.values.any { l -> l.id == it.labId } })
        assertEquals(setOf("#t16 .lab[1]", "#t23 .lab[1]", "#t33 .lab[1]"),
            all.filterIsInstance<LabBlock>().mapNotNull { b -> labs.values.firstOrNull { it.id == b.labId }?.source?.sourceRef }.toSet())
    }

    @Test fun navigationSeedMatchesFixtureForChapter3() {
        val seed = ir.cctvacademy.nativeapp.data.SeedData.topics.filter { it.chapter == 3 }.associateBy { it.id }
        assertEquals(chapter3.toSet(), seed.keys)
        chapter3.forEach { id ->
            assertEquals(topics.getValue(id).title, seed.getValue(id).title)
            assertEquals(topics.getValue(id).learningNumber, seed.getValue(id).learningNumber)
        }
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
