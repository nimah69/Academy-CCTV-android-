package ir.cctvacademy.nativeapp.content

/**
 * Builds a static, self-contained RTL HTML page for printing ONE source form card (`ContainerBlock(kind = "form-card")`).
 *
 * The source page prints only the selected card when its "چاپ" button is pressed, and prints checkboxes in their
 * current state. This builder mirrors that: [checked] maps ChecklistBlock ids to their current state.
 * The page contains no scripts, no external resources and no images; it is only used as input for the system print
 * service, so the app itself remains fully native.
 */
object FormCardPrintHtml {
    /** Title used for the print job: the card's own text or its first heading/paragraph. */
    fun title(card: ContainerBlock): String {
        if (card.text.isNotBlank()) return card.text.trim()
        val first = card.children.firstOrNull { it is HeadingBlock || it is ParagraphBlock }
        return when (first) {
            is HeadingBlock -> first.text.trim()
            is ParagraphBlock -> first.text.trim()
            else -> "فرم"
        }.ifBlank { "فرم" }
    }

    fun build(card: ContainerBlock, checked: Map<String, Boolean> = emptyMap()): String {
        val body = StringBuilder()
        val children = card.children.filterNot { it is OmittedBlock }
        var titleFromChildren = false
        if (card.text.isNotBlank()) {
            body.append("<h1>").append(esc(card.text.trim())).append("</h1>\n")
        } else {
            titleFromChildren = children.firstOrNull() is HeadingBlock || children.firstOrNull() is ParagraphBlock
        }
        renderBlocks(children, checked, body, titleFromChildren)
        return buildString {
            append("<!DOCTYPE html>\n<html lang=\"fa\" dir=\"rtl\"><head><meta charset=\"utf-8\">")
            append("<title>").append(esc(title(card))).append("</title><style>").append(STYLE).append("</style></head><body>\n")
            append(body)
            append("</body></html>")
        }
    }

    private fun renderBlocks(blocks: List<ContentBlock>, checked: Map<String, Boolean>, out: StringBuilder, firstIsTitle: Boolean) {
        var index = 0
        var titlePending = firstIsTitle
        while (index < blocks.size) {
            val block = blocks[index]
            if (isInline(block)) {
                val run = mutableListOf<ContentBlock>()
                while (index < blocks.size && isInline(blocks[index])) run.add(blocks[index++])
                val html = run.joinToString("") { inlineHtml(it) }
                if (html.isNotBlank()) out.append("<p>").append(html).append("</p>\n")
                titlePending = false
                continue
            }
            when (block) {
                is HeadingBlock -> {
                    if (block.role != "topic_title") {
                        if (titlePending) out.append("<h1>") else out.append("<h").append(block.level.coerceIn(2, 4)).append(">")
                        out.append(esc(block.text))
                        if (titlePending) out.append("</h1>\n") else out.append("</h").append(block.level.coerceIn(2, 4)).append(">\n")
                    }
                }
                is ParagraphBlock -> {
                    if (titlePending) out.append("<h1>").append(esc(block.text)).append("</h1>\n")
                    else out.append("<p>").append(esc(block.text)).append("</p>\n")
                }
                is ChecklistBlock -> {
                    val on = checked[block.id] ?: block.initiallyChecked
                    out.append("<div class=\"chk\"><span class=\"box").append(if (on) " on" else "").append("\"></span><span>")
                        .append(esc(block.text)).append("</span></div>\n")
                }
                is TableBlock -> appendTable(block, out)
                is ListBlock -> {
                    val tag = if (block.ordered) "ol" else "ul"
                    out.append('<').append(tag).append('>')
                    block.items.forEach { out.append("<li>").append(esc(it)).append("</li>") }
                    out.append("</").append(tag).append(">\n")
                }
                is CalloutBlock -> {
                    out.append("<div class=\"callout\">")
                    block.label?.takeIf { it.isNotBlank() }?.let { out.append("<strong>").append(esc(it)).append("</strong> ") }
                    if (block.children.isEmpty()) out.append(esc(block.text))
                    else renderBlocks(block.children.filterNot { it is OmittedBlock }, checked, out, false)
                    out.append("</div>\n")
                }
                is ContainerBlock -> {
                    out.append("<div>")
                    if (block.text.isNotBlank()) out.append("<strong>").append(esc(block.text)).append("</strong>")
                    renderBlocks(block.children.filterNot { it is OmittedBlock }, checked, out, false)
                    out.append("</div>\n")
                }
                is CodeBlock -> out.append("<pre dir=\"ltr\">").append(esc(block.code)).append("</pre>\n")
                is InlineCodeBlock -> out.append("<pre dir=\"ltr\">").append(esc(block.code)).append("</pre>\n")
                is FormulaBlock -> out.append("<pre dir=\"ltr\">").append(esc(block.expression)).append("</pre>\n")
                is SourceMetadataBlock -> if (block.text.isNotBlank()) out.append("<p class=\"meta\">").append(esc(block.text)).append("</p>\n")
                is UnknownHtmlBlock -> if (block.text.isNotBlank()) out.append("<p>").append(esc(block.text)).append("</p>\n")
                // Interactive study blocks never appear inside printable forms; they are not printed.
                is QuizBlock, is PracticeBlock, is LabBlock, is OmittedBlock -> Unit
                is TextFragmentBlock, is RichTextBlock -> Unit
            }
            titlePending = false
            index++
        }
    }

    private fun isInline(block: ContentBlock) = block is TextFragmentBlock || block is RichTextBlock

    private fun inlineHtml(block: ContentBlock): String = when (block) {
        is TextFragmentBlock -> esc(block.text)
        is RichTextBlock -> block.segments.joinToString("") { if (it.isCode) "<code>${esc(it.text)}</code>" else esc(it.text) }
        else -> ""
    }

    private fun appendTable(block: TableBlock, out: StringBuilder) {
        out.append("<table>")
        block.rows.forEachIndexed { rowIndex, row ->
            out.append("<tr>")
            row.forEach { cell ->
                val tag = if (cell.header || rowIndex == 0) "th" else "td"
                out.append('<').append(tag)
                if (cell.columnSpan > 1) out.append(" colspan=\"").append(cell.columnSpan).append('"')
                if (cell.rowSpan > 1) out.append(" rowspan=\"").append(cell.rowSpan).append('"')
                out.append('>').append(esc(cell.text)).append("</").append(tag).append('>')
            }
            out.append("</tr>")
        }
        out.append("</table>\n")
    }

    internal fun esc(text: String): String = buildString(text.length + 16) {
        text.forEach { ch ->
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }

    private const val STYLE = "body{font-family:sans-serif;font-size:12pt;line-height:1.7;color:#000;margin:0}" +
        "h1{font-size:16pt;margin:0 0 10pt}h2,h3,h4{font-size:13pt;margin:10pt 0 4pt}p{margin:4pt 0}" +
        ".chk{display:flex;align-items:flex-start;gap:8pt;margin:4pt 0;break-inside:avoid}" +
        ".box{flex:none;width:11pt;height:11pt;border:1.4pt solid #000;margin-top:4pt;-webkit-print-color-adjust:exact}" +
        ".box.on{background:#000}" +
        "table{border-collapse:collapse;width:100%;margin:6pt 0}th,td{border:1pt solid #000;padding:4pt 6pt;text-align:start;vertical-align:top}" +
        "th{background:#e6e6e6;-webkit-print-color-adjust:exact}tr{break-inside:avoid}" +
        ".callout{border:1pt solid #555;padding:6pt 8pt;margin:6pt 0;break-inside:avoid}" +
        "pre{direction:ltr;text-align:left;white-space:pre-wrap;font-family:monospace}code{font-family:monospace;direction:ltr;unicode-bidi:embed}" +
        ".meta{font-size:9pt;color:#444}"
}
