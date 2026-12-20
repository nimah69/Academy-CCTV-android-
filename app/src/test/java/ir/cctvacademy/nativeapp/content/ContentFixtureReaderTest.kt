package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ContentFixtureReaderTest {
    private val fixture by lazy { File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8) }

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

    @Test fun parsesAppendicesAndTheirNestedContentFromSourceShapedFixture() {
        val json = """{"appendices":[{
            "native_id":"appendix:apA",
            "source_html_id":"apA",
            "source_ref":"#apA",
            "title":"Appendix A",
            "display_label":"پیوست A",
            "display_order":4,
            "blocks":[{
                "id":"block:apA:1",
                "type":"paragraph",
                "order":1,
                "source_path":"1",
                "source_ref":"#apA.1",
                "source_html_id":"apA",
                "raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "text":"Appendix body"
            }]
        }]}"""
        val appendix = ContentFixtureReader.readAppendices(json).getValue("appendix:apA")
        assertEquals("apA", appendix.sourceHtmlId)
        assertEquals("#apA", appendix.source.sourceRef)
        assertEquals("پیوست A", appendix.displayLabel)
        assertEquals(4, appendix.displayOrder)
        assertEquals("Appendix body", (appendix.blocks.single() as ParagraphBlock).text)
        assertEquals("#apA.1", appendix.blocks.single().source.sourceRef)
    }

    @Test fun parsesCaseScenariosAndKeepsAppendixLinkAndSourceIdentity() {
        val json = """{"scenarios":[{
            "html_id":"case-17",
            "appendix_html_id":"apE",
            "title":"Case scenario",
            "full_text":"Observed event and required response.",
            "content_html":"<p>Observed event and required response.</p>"
        }]}"""
        val scenario = ContentFixtureReader.readScenarios(json).getValue("case-17")
        assertEquals("case-17", scenario.id)
        assertEquals("apE", scenario.appendixId)
        assertEquals("#case-17", scenario.source.sourceRef)
        assertEquals("Case scenario", scenario.title)
        assertEquals("Observed event and required response.", (scenario.blocks.single() as ParagraphBlock).text)
        assertEquals("1", scenario.blocks.single().sourcePath)
    }

    @Test fun parsesInternalReferencesIncludingUnresolvedTargets() {
        val json = """{"internal_references":[
            {
                "source_section_id":"t14",
                "href":"#t19",
                "target_id":"t19",
                "label":"Related lesson",
                "target_exists":true
            },
            {
                "source_section_id":null,
                "href":"#missing-target",
                "target_id":"missing-target",
                "label":"Unresolved source link",
                "target_exists":false
            }
        ]}"""
        val references = ContentFixtureReader.readInternalReferences(json)
        assertEquals(2, references.size)
        assertEquals("#t19", references[0].sourceRef)
        assertEquals("t14", references[0].sourceSectionId)
        assertEquals("t19", references[0].targetId)
        assertTrue(references[0].targetExists)
        assertNull(references[1].sourceSectionId)
        assertEquals("missing-target", references[1].targetId)
        assertFalse(references[1].targetExists)
        assertTrue(references.all { it.id.isNotBlank() })
    }

    @Test fun chapterGroupsKeepStableIdsSeparateFromTitles() {
        val groups = ContentFixtureReader.readChapterGroups(fixture)
        assertEquals(listOf("group:nav-01", "group:nav-03", "group:nav-09"), groups.map { it.id })
        assertTrue(groups[1].title.startsWith("فصل ۳ — مدل OSI"))
        assertEquals(listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33"), groups[1].topicIds)

        val topics = ContentFixtureReader.readTopics(fixture)
        assertEquals("group:nav-01", topics.getValue("t1").chapterGroupId)
        assertEquals("group:nav-03", topics.getValue("t16").chapterGroupId)
        assertEquals("group:nav-09", topics.getValue("t109").chapterGroupId)
    }

    private val chapter3 = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")

    @Test fun parsesTypedAppendixPortRegistryAndExactSourceReferences() {
        val json = """{"appendices":[{
            "native_id":"appendix:apB","source_html_id":"apB","source_ref":"#apB",
            "title":"جدول پورت‌ها","display_label":"پیوست ب","display_order":2,
            "blocks":[],"ports":[
                {"port":"22","service":"SSH","desc":"مدیریت امن از راه دور","cat":"remote","proto":"TCP","risk":"متوسط"},
                {"port":"554","service":"RTSP","desc":"استریم ویدئو","cat":"stream","proto":"TCP/UDP","risk":"متغیر"}
            ],
            "references":[
                {"kind":"internal","href":"#t352","target_id":"t352","label":"موضوع ۳۵۶","target_exists":true},
                {"kind":"external","href":"https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml","label":"IANA"}
            ],
            "port_categories":{"remote":"دسترسی از راه دور","stream":"استریم"}
        }]}"""
        val appendix = ContentFixtureReader.readAppendices(json).getValue("appendix:apB")
        assertEquals(2, appendix.ports.size)
        assertEquals("SSH", appendix.ports.first().service)
        assertEquals("remote", appendix.ports.first().category)
        assertEquals("TCP/UDP", appendix.ports.last().protocol)
        assertEquals("#t352", appendix.references.first().href)
        assertEquals("t352", appendix.references.first().targetId)
        assertTrue(appendix.references.first().targetExists)
        assertEquals("https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml",
            appendix.references.last().href)
    }

    @Test fun filtersPortRowsByCombinedCategoryAndSearchAndReturnsNoMatches() {
        val ports = listOf(
            AcademyPort("22","SSH","مدیریت امن از راه دور","remote","TCP","متوسط"),
            AcademyPort("554","RTSP","استریم ویدئو","stream","TCP/UDP","متغیر"),
            AcademyPort("443","HTTPS","وب امن","web","TCP","متوسط"),
        )
        assertEquals(listOf("SSH"), filterAcademyPorts(ports, "مدیریت", "remote").map { it.service })
        assertEquals(listOf("RTSP"), filterAcademyPorts(ports, "554", null).map { it.service })
        assertTrue(filterAcademyPorts(ports, "ناموجود", null).isEmpty())
        assertTrue(filterAcademyPorts(ports, "https", "remote").isEmpty())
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

    @Test fun appendixBCarriesTheCompleteSourcePortRegistryAndAllThreeTables() {
        val bundle = ContentFixtureReader.readBundle(fixture)
        val apB = bundle.appendices.single { it.sourceHtmlId == "apB" }
        assertEquals(33, apB.ports.size)
        assertTrue(apB.ports.all { it.port.isNotBlank() && it.service.isNotBlank() && it.category in apB.portCategories })
        assertEquals(setOf("web", "remote", "stream", "infra", "vendor"), apB.portCategories.keys)
        assertEquals(3, flatten(apB.blocks).count { it is TableBlock })
        assertTrue(apB.references.any { it.kind == "internal" && it.targetExists })
        assertTrue(apB.references.any { it.kind == "external" })
    }

    @Test fun practiceBankRecordsKeepSourceIdentityTypeAndUninterpretedFields() {
        val practices = ContentFixtureReader.readPractices(fixture)
        assertEquals(16, practices.size)
        assertEquals(practices.map { it.item.id }.distinct().size, practices.size)
        val spot = practices.single { it.item.id == "p331-702" }
        assertEquals("D", spot.item.spotAnswer)
        assertEquals(listOf("A", "B", "C", "D"), spot.spotZones.map { it.key })
        assertTrue(spot.item.spotSvg!!.startsWith("<svg"))
        assertEquals("", spot.uninterpretedSourceFields["ga"])
        val numeric = practices.single { it.item.id == "p34-634" }
        assertEquals(6.0, numeric.item.numericAnswer!!, 0.0)
        assertEquals(0.1, numeric.item.tolerance, 0.0)
        assertEquals("t19", numeric.sourceTopicHtmlId)
        val multi = practices.single { it.item.id == "p40-627" }
        assertEquals(listOf(0, 1, 2), multi.item.answerIndices)
    }

    @Test fun parsesOrderPracticeAnswerFromMinimalSourceShapedRecord() {
        val json = """{"practices":[{
            "native_id":"practice:order-test","source_ref":"practice-bank:1/items/order-test",
            "source_practice_id":"order-test","source_topic_learning_number":12,"source_topic_html_id":"t12",
            "bank_number":1,"level":2,"type":"order","title":"synthetic parser fixture","prompt":"synthetic prompt",
            "options":["A","B","C"],"answer":[2,0,1],"explanation":"","common_error":"","safety_note":""
        }]}"""
        val practice = ContentFixtureReader.readPractices(json).single()
        assertEquals("order", practice.item.type)
        assertEquals(listOf(2, 0, 1), practice.item.answerIndices)
        assertEquals("t12", practice.sourceTopicHtmlId)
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
