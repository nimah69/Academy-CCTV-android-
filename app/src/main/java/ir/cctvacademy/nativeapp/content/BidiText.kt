package ir.cctvacademy.nativeapp.content

/**
 * Display-time bidirectional text helper for Persian (RTL) content that embeds Latin technical strings.
 *
 * Source text is never modified or stored: only the string handed to a Text composable is wrapped.
 * Each maximal Latin run (words, commands, IP/MAC/URL/CIDR, "RTSP 554") is placed in a Unicode LRI..PDI
 * isolate, so it keeps its internal left-to-right order and the Persian punctuation between two Latin items
 * ("Dome، Bullet، Turret") resolves with the RTL paragraph instead of merging the whole list into one LTR run.
 * Digits are not converted; Persian and Latin digits stay exactly as in the source.
 */
object BidiText {
    const val LRI = '\u2066'
    const val PDI = '\u2069'
    private val directionalControls = setOf('\u2066', '\u2067', '\u2068', '\u2069', '\u202A', '\u202B', '\u202C', '\u202D', '\u202E')

    // A technical token: starts with a Latin letter/digit (optionally after - or --), then URL/IP/path characters.
    private val tokenPattern = Regex("""(?<![A-Za-z0-9])-{0,2}[A-Za-z0-9][A-Za-z0-9_@#%&+=~*'/\\.:?-]*""")
    private val trailingPunctuation = setOf('.', ':', '?', '\'', '-', '*')

    fun containsRtl(text: String): Boolean = text.any {
        val d = Character.getDirectionality(it)
        d == Character.DIRECTIONALITY_RIGHT_TO_LEFT || d == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
    }

    /** Text for a Text composable. Pure Latin strings and strings that already carry directional controls are unchanged. */
    fun display(text: String): String = isolateLatinRuns(text, forceRtlParagraph = false)

    fun wrap(text: String): String = if (text.isEmpty()) text else "$LRI$text$PDI"

    fun isolateLatinRuns(text: String, forceRtlParagraph: Boolean): String {
        if (text.isEmpty() || text.any { it in directionalControls }) return text
        if (!forceRtlParagraph && !containsRtl(text)) return text
        data class Item(val start: Int, val end: Int, val hasLetter: Boolean)
        val items = tokenPattern.findAll(text).mapNotNull { m ->
            var end = m.range.last + 1
            while (end > m.range.first + 1 && text[end - 1] in trailingPunctuation) end--
            val hasLetter = (m.range.first until end).any { text[it] in 'A'..'Z' || text[it] in 'a'..'z' }
            if (end <= m.range.first) null else Item(m.range.first, end, hasLetter)
        }.toList()
        if (items.none { it.hasLetter }) return text
        // Join neighbouring tokens separated by exactly one space when at least one of them contains a letter.
        val runs = mutableListOf<Item>()
        items.forEach { item ->
            val last = runs.lastOrNull()
            if (last != null && item.start == last.end + 1 && text[last.end] == ' ' && (last.hasLetter || item.hasLetter)) {
                runs[runs.lastIndex] = Item(last.start, item.end, last.hasLetter || item.hasLetter)
            } else runs += item
        }
        val sb = StringBuilder(text.length + runs.size * 2)
        var cursor = 0
        runs.filter { it.hasLetter }.forEach { run ->
            sb.append(text, cursor, run.start).append(LRI).append(text, run.start, run.end).append(PDI)
            cursor = run.end
        }
        sb.append(text, cursor, text.length)
        return sb.toString()
    }

    /**
     * Isolation for one paragraph made of styled segments (plain text, inline code, links). Adjacent plain
     * segments are merged first so a Latin run is never cut at an artificial fragment boundary.
     */
    fun isolateSegments(segments: List<RichTextSegment>): List<RichTextSegment> {
        if (!containsRtl(segments.joinToString("") { it.text })) return segments
        val merged = mutableListOf<RichTextSegment>()
        segments.forEach { s ->
            val last = merged.lastOrNull()
            if (last != null && !s.isCode && s.linkHref == null && !last.isCode && last.linkHref == null) {
                merged[merged.lastIndex] = last.copy(text = last.text + s.text)
            } else merged += s
        }
        return merged.map { s ->
            when {
                s.isCode -> s.copy(text = wrap(s.text))
                s.linkHref != null -> if (containsRtl(s.text)) s else s.copy(text = wrap(s.text))
                else -> s.copy(text = isolateLatinRuns(s.text, forceRtlParagraph = true))
            }
        }
    }
}
