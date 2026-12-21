package ir.cctvacademy.nativeapp.content

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.security.MessageDigest
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Appendix A (glossary). Expected numbers were computed independently by evaluating the source
 * `GLOSSARY` array and filter logic of the audited index.html (SHA-256 bf923c89...).
 */
class AppendixGlossaryTest {
    private val assetFile = File("src/main/assets/appendix-a-native.json.gz")

    private val assetJson by lazy {
        assertTrue("Compressed Appendix A asset must exist", assetFile.isFile)
        GZIPInputStream(assetFile.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private val appendix by lazy {
        val value = ContentFixtureReader.readAppendix(assetJson)
        assertNotNull("Appendix A asset must parse", value)
        value!!
    }

    // ---- data fidelity -------------------------------------------------------------------------

    @Test fun readsAppendixAIdentityAndAllSourceGlossaryTerms() {
        assertEquals("appendix:apA", appendix.id)
        assertEquals("apA", appendix.sourceHtmlId)
        assertEquals("#apA", appendix.source.sourceRef)
        assertEquals("پیوست الف", appendix.displayLabel)
        assertEquals("واژه‌نامه جامع اصطلاحات CCTV و شبکه", appendix.title)
        assertEquals(1, appendix.displayOrder)
        assertEquals(221, appendix.glossary.size)
    }

    @Test fun categoryCountsAndLabelsMatchSourceFilterButtons() {
        assertEquals(
            listOf("network", "camera", "security", "storage", "power", "physical").sorted(),
            appendix.glossaryCategories.keys.sorted(),
        )
        assertEquals("شبکه", appendix.glossaryCategories["network"])
        assertEquals("دوربین", appendix.glossaryCategories["camera"])
        assertEquals("امنیت", appendix.glossaryCategories["security"])
        assertEquals("ذخیره‌سازی", appendix.glossaryCategories["storage"])
        assertEquals("برق", appendix.glossaryCategories["power"])
        assertEquals("فیزیکی", appendix.glossaryCategories["physical"])
        val counts = appendix.glossary.groupingBy { it.category }.eachCount()
        assertEquals(
            mapOf("network" to 64, "camera" to 67, "security" to 32, "storage" to 19, "power" to 14, "physical" to 25),
            counts,
        )
    }

    @Test fun firstAndLastTermsAreUnchangedAndInSourceOrder() {
        val first = appendix.glossary.first()
        assertEquals("IP Address", first.en)
        assertEquals("آدرس IP", first.fa)
        assertEquals("آدرس منطقی یک رابط شبکه برای ارتباط در لایه IP؛ می‌تواند دستی یا خودکار تخصیص یابد و تغییر کند.", first.definition)
        assertEquals("network", first.category)
        val last = appendix.glossary.last()
        assertEquals("Acceptance Test", last.en)
        assertEquals("آزمون پذیرش", last.fa)
        assertEquals("مجموعه آزمایش‌هایی با معیار و مدرک که ثابت می‌کند سامانه پیش از تحویل کار می‌کند؛ مورد آزمون‌نشده قبول حساب نمی‌شود.", last.definition)
        assertEquals("network", last.category)
    }

    @Test fun everyTermHasAllFieldsAndNoDuplicateEnglishName() {
        appendix.glossary.forEach {
            assertTrue("en: $it", it.en.isNotBlank())
            assertTrue("fa: ${it.en}", it.fa.isNotBlank())
            assertTrue("def: ${it.en}", it.definition.isNotBlank())
            assertTrue("cat: ${it.en}", it.category in appendix.glossaryCategories)
        }
        assertEquals(appendix.glossary.size, appendix.glossary.map { it.en }.toSet().size)
    }

    @Test fun glossaryDigestMatchesDigestComputedFromSourceHtml() {
        // Digest of the source GLOSSARY array (en, fa, def, cat per row), computed from index.html.
        val sourceDigest = "8e1af5ab5a58f791d8d51809b87fd8a086a1afdc4dfb0d901f1b6172d18d36ae"
        assertEquals(sourceDigest, canonicalDigest(appendix.glossary))
        assertEquals(sourceDigest, appendix.glossarySha256)
    }

    @Test fun staticSourceBlocksAreKeptAndInteractiveScaffoldingIsNotExported() {
        assertEquals(4, appendix.blocks.size)
        assertEquals(3, appendix.glossaryInsertIndex)
        val texts = flatten(appendix.blocks).map { it.textOrEmpty() }
        assertTrue(texts.any { it == "پیوست الف" })
        assertTrue(texts.any { it == "واژه‌نامه جامع اصطلاحات CCTV و شبکه" })
        assertTrue(texts.any { it.startsWith("چطور استفاده کن:") })
        assertTrue(texts.any { it.contains("eSIM/eUICC") && it.contains("Relay:") })
        assertFalse(assetJson.contains("gl-list"))
        assertFalse(assetJson.contains("<script", ignoreCase = true))
        assertFalse(assetJson.contains("<input", ignoreCase = true))
    }

    // ---- search and filter (same semantics as the source renderGlossary) ------------------------

    @Test fun allCategoryWithEmptyQueryReturnsEveryTermInSourceOrder() {
        val all = filterAcademyGlossary(appendix.glossary, "", null)
        assertEquals(appendix.glossary, all)
        assertEquals(221, filterAcademyGlossary(appendix.glossary, "   ", null).size)
    }

    @Test fun categoryFilterReturnsExactSourceCounts() {
        val expected = mapOf("network" to 64, "camera" to 67, "security" to 32, "storage" to 19, "power" to 14, "physical" to 25)
        expected.forEach { (cat, n) -> assertEquals(cat, n, filterAcademyGlossary(appendix.glossary, "", cat).size) }
    }

    @Test fun queryIsTrimmedCaseInsensitiveAndSearchesEnglishPersianAndDefinition() {
        assertEquals(listOf("DHCP"), filterAcademyGlossary(appendix.glossary, "  DHCP  ", null).map { it.en })
        assertEquals(listOf("DHCP"), filterAcademyGlossary(appendix.glossary, "dhcp", null).map { it.en })
        assertEquals(listOf("Gateway"), filterAcademyGlossary(appendix.glossary, "دروازه", null).map { it.en })
        assertEquals(18, filterAcademyGlossary(appendix.glossary, "ip", null).size)
        assertEquals(4, filterAcademyGlossary(appendix.glossary, "آدرس", null).size)
    }

    @Test fun queryAndCategoryAreCombined() {
        assertEquals(5, filterAcademyGlossary(appendix.glossary, "ip", "camera").size)
        assertEquals(listOf("IPS"), filterAcademyGlossary(appendix.glossary, "ip", "security").map { it.en })
        assertEquals(listOf("PoE Injector", "PoE Extender"), filterAcademyGlossary(appendix.glossary, "poe", "power").map { it.en })
    }

    @Test fun noMatchGivesEmptyListForEmptyStateMessage() {
        assertTrue(filterAcademyGlossary(appendix.glossary, "zzzzqqq", null).isEmpty())
        assertTrue(filterAcademyGlossary(appendix.glossary, "nvr", "network").isEmpty())
    }

    @Test fun filteredResultsKeepRelativeSourceOrder() {
        val filtered = filterAcademyGlossary(appendix.glossary, "ip", null)
        val positions = filtered.map { appendix.glossary.indexOf(it) }
        assertEquals(positions.sorted(), positions)
    }

    // ---- packaged asset loading ------------------------------------------------------------------

    private val tinyAppendixJson = """{"native_id":"appendix:apA","source_html_id":"apA","source_ref":"#apA",
        "display_label":"پیوست الف","title":"T","display_order":1,"blocks":[],
        "glossary_categories":{"network":"شبکه"},"glossary_insert_index":0,
        "glossary":[{"en":"IP","fa":"آی‌پی","def":"d","cat":"network"}]}"""

    private fun gz(text: String): ByteArray = ByteArrayOutputStream().also { out ->
        GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }.toByteArray()

    @Test fun loaderReadsDecompressedAssetUnderPlainJsonName() {
        val result = PackagedAppendixLoader.load("appendix-a-native") { name ->
            if (name == "appendix-a-native.json") ByteArrayInputStream(tinyAppendixJson.toByteArray(Charsets.UTF_8))
            else throw FileNotFoundException(name)
        }
        assertEquals(1, result!!.glossary.size)
    }

    @Test fun loaderFallsBackToGzipNamedAsset() {
        val result = PackagedAppendixLoader.load("appendix-a-native") { name ->
            if (name == "appendix-a-native.json.gz") ByteArrayInputStream(gz(tinyAppendixJson)) else throw FileNotFoundException(name)
        }
        assertEquals("IP", result!!.glossary.single().en)
    }

    @Test fun loaderGunzipsCompressedBytesEvenUnderPlainName() {
        val result = PackagedAppendixLoader.load("appendix-a-native") { name ->
            if (name == "appendix-a-native.json") ByteArrayInputStream(gz(tinyAppendixJson)) else throw FileNotFoundException(name)
        }
        assertEquals("apA", result!!.sourceHtmlId)
    }

    @Test fun loaderReturnsNullWhenAssetMissingOrCorrupt() {
        assertNull(PackagedAppendixLoader.load("x") { throw FileNotFoundException(it) })
        assertNull(PackagedAppendixLoader.load("x") { ByteArrayInputStream("not json".toByteArray()) })
    }

    @Test fun loaderReadsTheRealPackagedAssetBytesInEitherForm() {
        val compressed = assetFile.readBytes()
        val plain = assetJson.toByteArray(Charsets.UTF_8)
        val fromGz = PackagedAppendixLoader.load("appendix-a-native") { name ->
            if (name.endsWith(".gz")) ByteArrayInputStream(compressed) else throw FileNotFoundException(name)
        }
        val fromPlain = PackagedAppendixLoader.load("appendix-a-native") { name ->
            if (!name.endsWith(".gz")) ByteArrayInputStream(plain) else throw FileNotFoundException(name)
        }
        assertEquals(221, fromGz!!.glossary.size)
        assertEquals(fromGz.glossary, fromPlain!!.glossary)
    }

    @Test fun appendixBAssetStillLoadsThroughTheSharedLoader() {
        val file = File("src/main/assets/appendix-b-native.json.gz")
        val result = PackagedAppendixLoader.load("appendix-b-native") { name ->
            if (name.endsWith(".gz")) file.inputStream() else throw FileNotFoundException(name)
        }
        assertEquals("apB", result!!.sourceHtmlId)
        assertEquals(33, result.ports.size)
        assertTrue(result.glossary.isEmpty())
    }

    // ---- helpers --------------------------------------------------------------------------------

    private fun canonicalDigest(terms: List<AcademyGlossaryTerm>): String {
        val text = terms.joinToString("") { "${it.en}\u001f${it.fa}\u001f${it.definition}\u001f${it.category}\n" }
        return MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    private fun ContentBlock.textOrEmpty(): String = when (this) {
        is ParagraphBlock -> text
        is HeadingBlock -> text
        is CalloutBlock -> text
        is SourceMetadataBlock -> text
        else -> ""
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
