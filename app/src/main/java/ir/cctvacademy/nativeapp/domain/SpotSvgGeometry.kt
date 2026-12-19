package ir.cctvacademy.nativeapp.domain

import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import java.io.ByteArrayInputStream

data class SpotSvgViewBox(val minX: Float, val minY: Float, val width: Float, val height: Float)
data class SpotSvgBounds(val x: Float, val y: Float, val width: Float, val height: Float)
data class SpotSvgZone(val key: String, val bounds: SpotSvgBounds)
data class SpotSvgGeometry(val viewBox: SpotSvgViewBox, val zones: List<SpotSvgZone>)

/**
 * Reads only explicit SVG hit rectangles nested inside groups carrying data-k.
 * Unsupported or malformed hotspot geometry is rejected; no coordinate guessing is used.
 */
fun parseSpotSvgGeometry(svg: String): SpotSvgGeometry? {
    return runCatching {
    val factory = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = false
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        setFeature("http://xml.org/sax/features/external-general-entities", false)
        setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        isXIncludeAware = false
        isExpandEntityReferences = false
    }
    val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(svg.toByteArray(Charsets.UTF_8)))
    val root = document.documentElement ?: return null
    val rawViewBox = root.getAttribute("viewBox").ifBlank { root.getAttribute("viewbox") }
    val values = rawViewBox.trim().split(Regex("[,\\s]+")).mapNotNull { it.toFloatOrNull() }
    if (values.size != 4 || values[2] <= 0f || values[3] <= 0f) return null
    val zones = mutableListOf<SpotSvgZone>()
    val groups = root.getElementsByTagName("g")
    for (i in 0 until groups.length) {
        val group = groups.item(i) as? Element ?: continue
        val key = group.getAttribute("data-k").trim()
        if (key.isEmpty()) continue
        val rectangles = group.getElementsByTagName("rect")
        var hit: SpotSvgBounds? = null
        for (j in 0 until rectangles.length) {
            val rect = rectangles.item(j) as? Element ?: continue
            if (rect.getAttribute("class").split(Regex("\\s+")).none { it == "hit" }) continue
            val x = rect.getAttribute("x").toFloatOrNull() ?: 0f
            val y = rect.getAttribute("y").toFloatOrNull() ?: 0f
            val width = rect.getAttribute("width").toFloatOrNull() ?: return null
            val height = rect.getAttribute("height").toFloatOrNull() ?: return null
            if (width <= 0f || height <= 0f) return null
            hit = SpotSvgBounds(x, y, width, height)
            break
        }
        if (hit != null) zones += SpotSvgZone(key, hit)
    }
    if (zones.isEmpty() || zones.map { it.key }.distinct().size != zones.size) return null
    SpotSvgGeometry(SpotSvgViewBox(values[0], values[1], values[2], values[3]), zones)
    }.getOrNull()
}

/** Maps a pointer from a centered, aspect-preserving SVG viewport to its declared hotspot. */
fun hitTestSpotSvg(
    geometry: SpotSvgGeometry,
    pointerX: Float,
    pointerY: Float,
    canvasWidth: Float,
    canvasHeight: Float,
): String? {
    if (canvasWidth <= 0f || canvasHeight <= 0f) return null
    val box = geometry.viewBox
    val scale = minOf(canvasWidth / box.width, canvasHeight / box.height)
    val offsetX = (canvasWidth - box.width * scale) / 2f
    val offsetY = (canvasHeight - box.height * scale) / 2f
    val svgX = (pointerX - offsetX) / scale + box.minX
    val svgY = (pointerY - offsetY) / scale + box.minY
    return geometry.zones.asReversed().firstOrNull { zone ->
        val r = zone.bounds
        svgX >= r.x && svgX <= r.x + r.width && svgY >= r.y && svgY <= r.y + r.height
    }?.key
}
