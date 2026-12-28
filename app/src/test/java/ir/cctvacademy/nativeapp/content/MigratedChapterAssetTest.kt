package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lesson order and record counts of the Kotlin packs, which own the content. */
class MigratedChapterAssetTest {
    private fun assertChapter(number: Int, topicIds: String, quizzes: Int, practices: Int, labs: Int) {
        val bundle = NativeContentRegistry.chapterBundle(number)
        val expected = topicIds.split(" ")
        assertEquals(expected, bundle.chapterGroups.single().topicIds)
        assertEquals(expected.size, bundle.topics.size)
        assertEquals(quizzes, bundle.quizzes.size)
        assertEquals(practices, bundle.practices.size)
        assertEquals(labs, bundle.labs.size)
    }

    @Test fun chapterSevenKeepsSourceOrderAndCounts() =
        assertChapter(7, "t66 t67 t68 t69 t70 t77 t78 t71 t72 t73 t74 t75 t76", quizzes = 15, practices = 12, labs = 2)

    @Test fun chapterEightKeepsSourceOrderAndCounts() = assertChapter(
        8,
        "t79 t80 t85 t81 t82 t83 t84 t108 t100 t103 t101 t102 t105 t104 t86 t87 t88 t89 t90 t106 t107 " +
            "t91 t92 t93 t94 t95 t96 t97 t98 t99",
        quizzes = 40, practices = 25, labs = 2,
    )

    @Test fun chapterNineKeepsSourceOrderAndCounts() =
        assertChapter(9, "t109 t110 t111 t112 t113 t114", quizzes = 7, practices = 4, labs = 2)
    @Test fun chapter10KeepsSourceOrderAndCounts() =
        assertChapter(10, "t126 t127 t128 t129 t130 t131 t132 t133 t134 t135 t136", quizzes = 15, practices = 15, labs = 2)

    @Test fun chapter11KeepsSourceOrderAndCounts() =
        assertChapter(11, "t144 t145 t146 t147 t148 t149 t150 t151 t152 t153 t154 t155 t156 t305 t310 t311 t312 t313 t380", quizzes = 26, practices = 25, labs = 1)

    @Test fun chapter12KeepsSourceOrderAndCounts() =
        assertChapter(12, "t157 t158 t159 t160 t161 t162 t163 t164 t165 t166 t167 t193 t194 t168 t169 t170 t171 t172 t173 t174 t175 t176 t177 t178 t280 t281 t282 t283 t284 t285", quizzes = 31, practices = 36, labs = 3)

    @Test fun chapter13KeepsSourceOrderAndCounts() =
        assertChapter(13, "t179 t180 t181 t182 t183 t184 t185 t186 t187 t188 t189 t190 t191 t192", quizzes = 15, practices = 13, labs = 1)
    @Test fun chapter14KeepsSourceOrderAndCounts() =
        assertChapter(14, "t115 t116 t117 t118 t119 t120 t121 t122 t123 t124 t125", quizzes = 12, practices = 8, labs = 1)
    @Test fun chapter23KeepsSourceOrderAndCounts() =
        assertChapter(23, "t302 t303 t315", quizzes = 4, practices = 3, labs = 1)
    @Test fun chapter24KeepsSourceOrderAndCounts() =
        assertChapter(24, "t346 t347 t348 t349 t350 t351 t352 t353 t354 t355 t356 t357 t358 t359 t360 t361 t362 t363", quizzes = 37, practices = 13, labs = 0)
    @Test fun chapter25KeepsSourceOrderAndCounts() =
        assertChapter(25, "t372 t373 t374 t375", quizzes = 8, practices = 0, labs = 0)
    @Test fun chapter26KeepsSourceOrderAndCounts() =
        assertChapter(26, "t376 t377 t378 t379", quizzes = 8, practices = 0, labs = 0)
    @Test fun chapter27KeepsSourceOrderAndCounts() =
        assertChapter(27, "t364 t365 t366 t367 t368 t369 t370 t371", quizzes = 0, practices = 0, labs = 0)

    @Test fun chapter1KeepsSourceOrderAndCounts() =
        assertChapter(1, "t1 t2 t3 t10 t5 t6 t7 t381 t8 t382 t9 t11 t12 t137 t138 t13 t14 t15 t4", quizzes = 30, practices = 14, labs = 7)

    @Test fun chapter2KeepsSourceOrderAndCounts() =
        assertChapter(2, "t55 t56 t57 t58 t59 t60 t61 t62 t63 t64 t65", quizzes = 12, practices = 12, labs = 2)

    @Test fun chapter3KeepsSourceOrderAndCounts() =
        assertChapter(3, "t16 t17 t18 t19 t20 t21 t22 t23 t24 t33", quizzes = 16, practices = 11, labs = 3)

    @Test fun chapter15KeepsSourceOrderAndCounts() =
        assertChapter(15, "t195 t196 t197 t198 t199 t200 t201 t202 t203 t204 t205 t206 t207 t208 t209 t210 t211 t212 t213 t214 t215 t216 t217 t218 t219", quizzes = 25, practices = 12, labs = 1)

    @Test fun chapter16KeepsSourceOrderAndCounts() =
        assertChapter(16, "t220 t221 t222 t223 t224 t225 t293 t226 t227 t228 t229 t230 t231 t232 t233 t234 t235 t236 t237 t238 t239", quizzes = 21, practices = 6, labs = 3)

    @Test fun chapter17KeepsSourceOrderAndCounts() =
        assertChapter(17, "t240 t241 t242 t243 t244 t245 t246 t247 t248 t249 t250 t251 t252 t253 t254 t255 t256 t257 t258 t259 t260 t261 t262 t263 t264", quizzes = 25, practices = 5, labs = 2)

    @Test fun chapter18KeepsSourceOrderAndCounts() =
        assertChapter(18, "t267 t268 t269 t271 t272 t274 t270 t273 t275 t265 t266 t276 t277 t278 t279", quizzes = 15, practices = 19, labs = 2)

    @Test fun chapter19KeepsSourceOrderAndCounts() =
        assertChapter(19, "t291 t292 t294", quizzes = 5, practices = 4, labs = 2)

    @Test fun chapter20KeepsSourceOrderAndCounts() =
        assertChapter(20, "t295 t296 t297 t298 t299 t300 t301 t304 t306 t307 t308 t309 t314 t316", quizzes = 19, practices = 49, labs = 2)

    @Test fun chapter21KeepsSourceOrderAndCounts() =
        assertChapter(21, "t317 t318 t319 t320 t321 t322 t323 t324", quizzes = 16, practices = 26, labs = 2)

    @Test fun chapter22KeepsSourceOrderAndCounts() =
        assertChapter(22, "t325 t326 t327 t328 t329 t330 t331 t332 t333 t334 t335 t336 t337 t338 t339 t340 t341 t342 t343 t344 t345", quizzes = 24, practices = 66, labs = 0)

    /** Chapter 27 owns no practice records: its 400 exercises point at the banks of earlier lessons. */
    @Test fun chapter27ReferencesResolveToAllPractices() {
        val refs = NativeContentRegistry.chapterBundle(27).topics.flatMap { it.blocks }.filterIsInstance<PracticeBlock>()
        val all = NativeContentRegistry.load()!!.practices
        val resolved = refs.map { requireNotNull(resolvePracticeReference(it.practiceId, all)) { it.practiceId }.id }
        assertEquals(400, refs.size)
        assertEquals(400, resolved.toSet().size)
    }
}
