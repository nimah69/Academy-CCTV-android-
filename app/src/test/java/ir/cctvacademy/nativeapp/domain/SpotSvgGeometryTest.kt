package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class SpotSvgGeometryTest {
    private val source = """<svg aria-label="مقطع کابل کواکسیال با چهار بخش A تا D" role="img" viewBox="0 0 326 150" xmlns="http://www.w3.org/2000/svg"><g aria-label="بخش A" class="pq-hot" data-k="A" role="button" tabindex="0"><rect fill="#374151" height="80" rx="6" width="96" x="14" y="30"></rect><rect class="hit" height="84" rx="7" width="100" x="12" y="28"></rect></g><g aria-label="بخش B" class="pq-hot" data-k="B" role="button" tabindex="0"><rect fill="#cbd5e1" height="56" width="70" x="110" y="42"></rect><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="50" y2="50"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="60" y2="60"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="70" y2="70"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="80" y2="80"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="90" y2="90"></line><rect class="hit" height="60" width="74" x="108" y="40"></rect></g><g aria-label="بخش C" class="pq-hot" data-k="C" role="button" tabindex="0"><rect fill="#f8fafc" height="36" stroke="#94a3b8" width="70" x="180" y="52"></rect><rect class="hit" height="40" width="74" x="178" y="50"></rect></g><g aria-label="بخش D" class="pq-hot" data-k="D" role="button" tabindex="0"><rect fill="#b45309" height="12" rx="3" width="62" x="250" y="64"></rect><rect class="hit" height="24" width="66" x="248" y="58"></rect></g><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="62" y="138">A</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="145" y="138">B</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="215" y="138">C</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="281" y="138">D</text></svg>"""

    @Test fun parsesSourceHotspotRectsAndViewBox() {
        val geometry = parseSpotSvgGeometry(source)!!
        assertEquals(326f, geometry.viewBox.width)
        assertEquals(150f, geometry.viewBox.height)
        assertEquals(listOf("A", "B", "C", "D"), geometry.zones.map { it.key })
        assertEquals(248f, geometry.zones.last().bounds.x)
        assertEquals(66f, geometry.zones.last().bounds.width)
    }

    @Test fun mapsTapsUsingActualSvgGeometryNotEqualWidthSegments() {
        val geometry = parseSpotSvgGeometry(source)!!
        assertEquals("A", hitTestSpotSvg(geometry, 62f, 70f, 326f, 150f))
        assertEquals("B", hitTestSpotSvg(geometry, 145f, 70f, 326f, 150f))
        assertEquals("C", hitTestSpotSvg(geometry, 215f, 70f, 326f, 150f))
        assertEquals("D", hitTestSpotSvg(geometry, 281f, 70f, 326f, 150f))
        // SVG paint order makes the later D hotspot win in its 4px overlap with C.
        assertEquals("D", hitTestSpotSvg(geometry, 250f, 70f, 326f, 150f))
        assertNull(hitTestSpotSvg(geometry, 320f, 70f, 326f, 150f))
    }

    @Test fun preservesAspectRatioAndLetterboxOffsets() {
        val geometry = parseSpotSvgGeometry(source)!!
        // 326x300 canvas: SVG is vertically centered with a 75px top offset.
        assertEquals("D", hitTestSpotSvg(geometry, 281f, 145f, 326f, 300f))
        assertNull(hitTestSpotSvg(geometry, 281f, 40f, 326f, 300f))
    }

    @Test fun rejectsMissingOrMalformedHitGeometry() {
        assertNull(parseSpotSvgGeometry("<svg viewBox='0 0 100 100'><g data-k='A'><circle class='hit' r='10'/></g></svg>"))
        assertNull(parseSpotSvgGeometry("<svg viewBox='0 0 0 100'></svg>"))
    }
}
