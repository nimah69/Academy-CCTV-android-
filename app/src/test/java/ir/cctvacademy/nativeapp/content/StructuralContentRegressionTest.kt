package ir.cctvacademy.nativeapp.content

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class StructuralContentRegressionTest {
    private fun block(type: String, id: String) = JSONObject().put("type", type).put("id", id)
    private fun read(vararg blocks: JSONObject): List<ContentBlock> {
        val topic = JSONObject().put("native_id", "test").put("blocks", JSONArray(blocks.toList()))
        val root = JSONObject().put("topics", JSONArray().put(topic))
        return ContentFixtureReader.readTopics(root.toString()).getValue("test").blocks
    }
    @Test fun listKeepsItemsAndOrder() {
        val expected = listOf("دارایی: طرح آدرس‌دهی", "تهدید و عامل: جعل آدرس IP", "مدارک و شواهد: جدول IPAM")
        val result = read(block("list", "list").put("ordered", true).put("items", JSONArray(expected))).single() as ListBlock
        assertEquals(expected, result.items)
        assertTrue(result.ordered)
    }
    @Test fun labelIsNotRepeatedButBodyIsPreserved() {
        val label = "نکته"
        val child = block("text_fragment", "label").put("text", label).put("classes", JSONArray().put("lbl"))
        val body = block("paragraph", "body").put("text", "متن آموزشی")
        val parent = block("callout", "parent").put("label", label).put("text", "$label متن آموزشی")
            .put("children", JSONArray().put(child).put(body))
        val result = read(parent).single() as CalloutBlock
        assertEquals(label, result.label)
        assertEquals(listOf("body"), result.children.map { it.id })
        assertEquals("متن آموزشی", (result.children.single() as ParagraphBlock).text)
    }
    @Test fun unrelatedLabelIsNotRemoved() {
        val child = block("text_fragment", "other").put("text", "عنوان دیگر").put("classes", JSONArray().put("lbl"))
        val parent = block("callout", "parent").put("label", "نکته").put("children", JSONArray().put(child))
        assertEquals(listOf("other"), (read(parent).single() as CalloutBlock).children.map { it.id })
    }
}
