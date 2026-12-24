package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ContentFixtureReaderTest {
    @Test fun figureBlocksBecomeExplicitOmissionsInsteadOfInvisibleUnknownHtml() {
        val json = """{"topics":[{"native_id":"figure-test","blocks":[{
            "id":"figure-1","type":"figure","order":1,"source_path":"1.1",
            "source_ref":"#figure-test 1.1","source_html_id":null,
            "raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "tag":"svg","text":"","omitted_reason":"visual_asset_requires_native_asset_pipeline:svg"
        }]}]}"""
        val block = ContentFixtureReader.readTopics(json).getValue("figure-test").blocks.single()
        assertTrue(block is OmittedBlock)
        assertTrue((block as OmittedBlock).reason.contains("native_asset_pipeline"))
    }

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

    @Test fun parsesBothSupportedTableCellMetadataShapes() {
        val json = """{"topics":[{"native_id":"table-test","blocks":[{"type":"table","rows":[[
            {"kind":"header","text":"Legacy header","colspan":2,"rowspan":3},
            {"header":true,"text":"Appendix header","column_span":4,"row_span":5}
        ]]}]}]}"""
        val table = ContentFixtureReader.readTopics(json).getValue("table-test").blocks.single() as TableBlock
        assertTrue(table.rows[0][0].header)
        assertEquals(2, table.rows[0][0].columnSpan)
        assertEquals(3, table.rows[0][0].rowSpan)
        assertTrue(table.rows[0][1].header)
        assertEquals(4, table.rows[0][1].columnSpan)
        assertEquals(5, table.rows[0][1].rowSpan)
    }

    @Test fun preservesInlineCodeFromRealRouterLessonInReadingOrder() {
        val rich = flatten(topics.getValue("t382").blocks).filterIsInstance<RichTextBlock>()
        assertTrue("The source contains inline code spans", rich.isNotEmpty())
        val code = rich.flatMap { it.segments }.filter { it.isCode }.map { it.text }
        assertTrue(code.any { it.contains("0.0.0.0/0") })
        assertTrue(code.any { it.contains("0.0.0.0/0") })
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

    @Test fun parsesRealPracticeBankAnswersWithoutLosingTypesOrSourceRefs() {
        val practices = ContentFixtureReader.readPractices(fixture)
        assertEquals(13, practices.size)
        assertEquals(9, practices.values.count { it.type == PracticeType.SINGLE })
        assertEquals(1, practices.values.count { it.type == PracticeType.MULTI })
        assertEquals(2, practices.values.count { it.type == PracticeType.NUMERIC })
        assertEquals(1, practices.values.count { it.type == PracticeType.SPOT })

        val single = practices.getValue("practice:p31-19")
        assertEquals("#t16", single.topicId?.let { "#$it" })
        assertEquals(PracticeAnswer.Single(0), single.answer)
        assertEquals(4, single.options.size)
        assertEquals("practice-bank:1/items/p31-19", single.source.sourceRef)

        val multi = practices.getValue("practice:p40-627")
        assertEquals(PracticeAnswer.Multiple(listOf(0, 1, 2)), multi.answer)
        assertEquals(5, multi.options.size)

        val numeric = practices.getValue("practice:p34-634")
        assertEquals(PracticeAnswer.Numeric(6.0, 0.1, "درصد"), numeric.answer)
        assertEquals("t19", numeric.topicId)

        val spot = practices.getValue("practice:p331-702")
        assertEquals(PracticeAnswer.Spot("D"), spot.answer)
        assertEquals("", spot.uninterpretedSourceFields["ga"])
    }

    @Test fun parsesOrderPracticeAnswerFromMinimalSourceShapedRecord() {
        val json = """{"practices":[{
            "native_id":"practice:order-test",
            "source_ref":"practice-bank:1/items/order-test",
            "source_practice_id":"order-test",
            "source_topic_learning_number":12,
            "source_topic_html_id":"t12",
            "bank_number":1,
            "level":2,
            "type":"order",
            "title":"synthetic parser fixture",
            "prompt":"synthetic prompt",
            "options":["A","B","C"],
            "answer":[2,0,1],
            "explanation":"",
            "common_error":"",
            "safety_note":""
        }]}"""
        val practice = ContentFixtureReader.readPractices(json).getValue("practice:order-test")
        assertEquals(PracticeType.ORDER, practice.type)
        assertEquals(PracticeAnswer.Ordered(listOf(2, 0, 1)), practice.answer)
        assertEquals("t12", practice.topicId)
    }

    @Test fun readsPackagedAppendixBWithAllSourceTablesAndPortRows() {
        val file = File("src/main/assets/appendix-b-native.json.gz")
        assertTrue("Compressed Appendix B asset must exist", file.isFile)
        val json = java.util.zip.GZIPInputStream(file.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val appendix = ContentFixtureReader.readAppendix(json)
        assertNotNull(appendix)
        assertEquals("apB", appendix!!.sourceHtmlId)
        assertEquals(33, appendix.ports.size)
        assertEquals(5, appendix.portCategories.size)
        assertEquals(3, flatten(appendix.blocks).filterIsInstance<TableBlock>().size)
        assertEquals("#t352", appendix.references.first { it.kind == "internal" }.href)
        assertEquals("https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml",
            appendix.references.first { it.kind == "external" }.href)
    }

    @Test fun readsStandaloneAppendixObjectWithoutRequiringFullBundle() {
        val json = """{
            "native_id":"appendix:apB",
            "source_html_id":"apB",
            "source_ref":"#apB",
            "title":"جدول پورت‌ها",
            "display_label":"پیوست B",
            "display_order":2,
            "blocks":[],
            "ports":[{"port":"443","service":"HTTPS","desc":"Encrypted web","cat":"web","proto":"TCP","risk":"Expose only when required"}],
            "references":[{"kind":"external","href":"https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml","label":"IANA"}],
            "port_categories":{"web":"وب"}
        }"""
        val appendix = ContentFixtureReader.readAppendix(json)
        assertNotNull(appendix)
        assertEquals("apB", appendix!!.sourceHtmlId)
        assertEquals(1, appendix.ports.size)
        assertEquals("443", appendix.ports.single().port)
        assertEquals("وب", appendix.portCategories["web"])
        assertEquals("https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml", appendix.references.single().href)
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
        val labelled = chapter3.flatMap { id -> flatten(topics.getValue(id).blocks) }
            .filterIsInstance<CalloutBlock>().filter { it.label != null }
        assertTrue(labelled.isNotEmpty())
        labelled.forEach { callout ->
            assertTrue(
                "label wrapper still present in ${callout.source.sourceRef}",
                callout.children.none { child ->
                    child.source.safeRawHtml?.let { raw ->
                        raw.trimStart().startsWith("<span") && raw.contains("class=\"lbl\"")
                    } == true
                },
            )
        }
    }

    @Test fun sourcePdfEditorialLabelsAreNotRenderedAsLessonText() {
        val sourceBlocks = chapter3.flatMap { id -> flatten(topics.getValue(id).blocks) }
            .filterIsInstance<ParagraphBlock>()
            .filter { it.source.safeRawHtml?.contains("class=\"pdf\"") == true }

        assertEquals(10, sourceBlocks.size)
        sourceBlocks.forEach { block ->
            assertFalse(block.text.contains("متن کامل PDF"))
            assertFalse(block.text.contains("بخش اول"))
        }
        // The raw source and its hash remain available for traceability.
        assertTrue(sourceBlocks.all { it.source.safeRawHtml?.contains("class=\"pdf\"") == true })
    }
    @Test fun omitsVisualCaptionsInsideMotionBlocks() {
        val blocks = topics.getValue("t14").blocks
        val motionIndex = blocks.indexOfFirst { it is OmittedBlock }
        assertTrue("t14 must still omit the animation", motionIndex >= 0)
        assertTrue("no visual caption should remain after motion", blocks.drop(motionIndex + 1).none { it.source.sourceRef.startsWith(blocks[motionIndex].source.sourceRef + ".") })
    }

    @Test fun keepsSourceReferencesOnCalloutsAndNestedBlocks() {
        val callouts = flatten(topics.getValue("t382").blocks).filterIsInstance<CalloutBlock>()
        assertTrue(callouts.isNotEmpty())
        assertTrue(callouts.all { it.source.sourceRef.startsWith("#t382") })
        assertTrue(callouts.any { it.style == CalloutStyle.TRAP })
    }

    @Test fun parsesPracticeReferenceBlocksWithoutDroppingNativeId() {
        val json = """{"chapter_groups":[{"native_id":"group:nav-01","title":"فصل ۱","display_order":1,"kind":"chapter","topic_ids":["t1"]}],"topics":[{"native_id":"t1","source_html_id":"t1","title":"درس","blocks":[{"id":"practice-ref-1","type":"practice_ref","order":1,"source_path":"generated.practice_ref.1","source_ref":"practice-bank:1/items/p1","raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","native_ref_id":"practice:p1"}]}]}"""
        val topic = ContentFixtureReader.readTopics(json).getValue("t1")
        val block = topic.blocks.single()
        assertTrue(block is PracticeBlock)
        assertEquals("practice:p1", (block as PracticeBlock).practiceId)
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

    @Test fun topicBlockIdsAreUniqueForStableLazyListKeys() {
        topics.values.forEach { topic ->
            val ids = flatten(topic.blocks).map { it.id }
            assertEquals("${topic.id} contains duplicate block ids", ids.size, ids.toSet().size)
            assertTrue("${topic.id} contains a blank block id", ids.all { it.isNotBlank() })
        }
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

    @Test fun chapter3KeepsTablesQuizzesAndLabsWithoutVisualMedia() {
        val all = chapter3.flatMap { flatten(topics.getValue(it).blocks) }
        assertEquals(2, all.count { it is TableBlock })
        assertFalse(all.any { it::class.simpleName == "DiagramBlock" })
        assertEquals(6, all.count { it is OmittedBlock })      // only the 6 motion animations
        assertFalse(all.any { it::class.simpleName == "ImagePlaceholderBlock" })
        assertEquals(16, all.count { it is QuizBlock })
        assertEquals(3, all.count { it is LabBlock })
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


    @Test fun parsesAppendixChecklistItemsWithStableIdsAndUncheckedInitialState() {
        val json = """{"appendices":[{"native_id":"appendix:apC","source_html_id":"apC","source_ref":"#apC","title":"فرم‌ها","blocks":[
            {"id":"check-1","type":"checklist","order":1,"source_path":"1.1","source_ref":"#apC","source_html_id":"apC","raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","text":"بررسی ایمنی","checked":false},
            {"id":"check-2","type":"checklist","order":2,"source_path":"1.2","source_ref":"#apC","source_html_id":"apC","raw_sha256":"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb","text":"کنترل ابزار"}
        ]}]}"""
        val appendix = ContentFixtureReader.readAppendices(json).getValue("appendix:apC")
        val items = appendix.blocks.filterIsInstance<ChecklistBlock>()
        assertEquals(listOf("check-1", "check-2"), items.map { it.id })
        assertEquals(listOf("بررسی ایمنی", "کنترل ابزار"), items.map { it.text })
        assertTrue(items.none { it.initiallyChecked })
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

    @Test fun loadsPackagedAppendixCAssetAndMatchesAuditedSourceCounts() {
        val appendix = PackagedAppendixLoader.load("appendix-c-native") { name ->
            File("src/main/assets/$name").inputStream()
        }
        assertNotNull("Packaged Appendix C asset must load", appendix)
        val loaded = appendix!!
        assertEquals("appendix:apC", loaded.id)
        assertEquals("apC", loaded.sourceHtmlId)
        val all = flatten(loaded.blocks)
        val cards = all.filterIsInstance<ContainerBlock>().filter { it.kind == "form-card" }
        val checklists = all.filterIsInstance<ChecklistBlock>()
        val tables = all.filterIsInstance<TableBlock>()
        assertEquals(21, cards.size)
        assertEquals(70, checklists.size)
        assertEquals(18, tables.size)
        assertTrue("Source checkboxes are initially unchecked", checklists.none { it.initiallyChecked })
        assertTrue("Every card has a stable id", cards.all { it.id.isNotBlank() })
        assertTrue("Every table has rows", tables.all { it.rows.isNotEmpty() })
    }

    @Test fun parsesStructuredTableCellsAndFormCardContainers() {
        val json = """{
            "native_id":"appendix:apC",
            "source_html_id":"apC",
            "source_ref":"#apC",
            "title":"Appendix C",
            "display_label":"پیوست ج",
            "display_order":3,
            "source_content_html_sha256":"f75276c810da4b6a9275303bf4b97590268ebc5f2887faef0cb01b398c52adac",
            "blocks":[{
                "id":"card-1","type":"container","kind":"form-card","order":1,
                "source_path":"1","source_ref":"#apC::card[1]","raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "children":[
                    {"id":"check-1","type":"checklist","order":1,"source_path":"1.1","source_ref":"#apC::card[1]/check[1]","text":"بازبینی کابل","checked":false},
                    {"id":"table-1","type":"table","order":2,"source_path":"1.2","source_ref":"#apC::card[1]/table[1]","rows":[
                        [{"text":"عنوان","header":true,"column_span":1,"row_span":1},{"text":"مقدار","header":true,"column_span":1,"row_span":1}],
                        [{"text":"IP","header":true,"column_span":1,"row_span":1},{"text":"192.0.2.10","header":false,"column_span":1,"row_span":1}]
                    ]}
                ]
            }]
        }"""
        val appendix = ContentFixtureReader.readAppendix(json)
        assertNotNull(appendix)
        val card = appendix!!.blocks.single() as ContainerBlock
        assertEquals("form-card", card.kind)
        val children = card.children
        assertFalse((children[0] as ChecklistBlock).initiallyChecked)
        val table = children[1] as TableBlock
        assertEquals(2, table.rows.size)
        assertTrue(table.rows[0].all { it.header })
        assertTrue(table.rows[1][0].header)
        assertFalse(table.rows[1][1].header)
        assertEquals("192.0.2.10", table.rows[1][1].text)
    }


    @Test fun parsesPracticeReferencesAndKeepsFigureOmissionTrace() {
        val json = """{"topics":[{"native_id":"t2","source_html_id":"t2","blocks":[
            {"id":"practice-ref-1","type":"practice_ref","order":1,"source_path":"1",
             "source_ref":"#t2::practice[1]","native_ref_id":"practice:sample"},
            {"id":"figure-1","type":"figure","order":2,"source_path":"2",
             "source_ref":"#t2::figure[1]","omitted_reason":"visual_asset_requires_native_asset_pipeline:svg",
             "raw_sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"}
        ]}]}"""
        val blocks = ContentFixtureReader.readTopics(json).getValue("t2").blocks

        val practice = blocks[0] as PracticeBlock
        assertEquals("practice:sample", practice.practiceId)
        assertEquals("#t2::practice[1]", practice.source.sourceRef)

        val figure = blocks[1] as OmittedBlock
        assertEquals("visual_asset_requires_native_asset_pipeline:svg", figure.reason)
        assertEquals("#t2::figure[1]", figure.source.sourceRef)
    }


}
