package ir.cctvacademy.nativeapp.content

/**
 * Builds a static, self-contained RTL HTML page for printing ONE source form card (`ContainerBlock(kind = "form-card")`).
 *
 * The source page prints only the selected card when its "چاپ" button is pressed, and prints checkboxes in their
 * current state. This builder mirrors that: [checked] maps ChecklistBlock ids to their current state.
 * The page contains no scripts, no external resources and no images; it is only used as input for the system print
 * service, so the app itself remains fully native.
 */
data class FormPrintControl(val key: String, val label: String, val defaultValue: Int, val maxValue: Int = 100)

object FormCardPrintHtml {
    /** Detects only forms with verified repeated rows. */
    fun controlFor(card: ContainerBlock): FormPrintControl? {
        val content = buildString {
            append(card.text).append(' ')
            fun visit(blocks: List<ContentBlock>) {
                blocks.forEach { block -> when (block) {
                    is HeadingBlock -> append(block.text).append(' ')
                    is ParagraphBlock -> append(block.text).append(' ')
                    is TableBlock -> block.rows.flatten().forEach { append(it.text).append(' ') }
                    is ContainerBlock -> visit(block.children)
                    is CalloutBlock -> visit(block.children)
                    else -> Unit
                } }
            }
            visit(card.children)
        }
        return when {
            content.contains("جدول آدرس‌دهی IP") -> FormPrintControl("cameraCount", "تعداد دوربین", 4)
            content.contains("فرم بازدید و شناسنامه هر دوربین آنالوگ") -> FormPrintControl("cameraCount", "تعداد دوربین", 8)
            content.contains("فرم ثبت عیب و آزمون") -> FormPrintControl("recordRows", "تعداد ردیف‌های ثبت عیب", 6)
            content.contains("Chain of Custody") -> FormPrintControl("handoffRows", "تعداد ردیف‌های زنجیره تحویل", 3)
            else -> null
        }
    }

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

    fun build(card: ContainerBlock, checked: Map<String, Boolean> = emptyMap(), counts: Map<String, Int> = emptyMap()): String {
        val adjusted = applyPrintCounts(card, counts)
        val body = StringBuilder()
        val children = adjusted.children.filterNot { it is OmittedBlock }
        var titleFromChildren = false
        if (adjusted.text.isNotBlank()) {
            body.append("<h1>").append(esc(adjusted.text.trim())).append("</h1>\n")
        } else {
            titleFromChildren = children.firstOrNull() is HeadingBlock || children.firstOrNull() is ParagraphBlock
        }
        renderBlocks(children, checked, body, titleFromChildren)
        return buildString {
            append("<!DOCTYPE html>\n<html lang=\"fa\" dir=\"rtl\"><head><meta charset=\"utf-8\">")
            append("<title>").append(esc(title(adjusted))).append("</title><style>").append(STYLE).append("</style></head><body>\n")
            append("<main class=\"sheet\"><header class=\"brand\"><span class=\"brand-mark\">CCTV</span><span>آکادمی نظارت تصویری و امنیت</span><span class=\"doc-kind\">فرم عملیاتی</span></header><div class=\"rule\"></div>")
            append(body)
            append("<footer>آکادمی CCTV <span>فرم ثبت و ارزیابی</span></footer></main>")
            append("</body></html>")
        }
    }

    private fun applyPrintCounts(card: ContainerBlock, counts: Map<String, Int>): ContainerBlock {
        fun rowsFor(table: TableBlock): List<List<TableCell>> {
            val rows = table.rows
            if (rows.size < 2) return rows
            val cameraRows = rows.drop(1).filter { it.firstOrNull()?.text?.startsWith("دوربین ") == true }
            val camRows = rows.drop(1).filter { it.firstOrNull()?.text?.matches(Regex("CAM-[0-9]+")) == true }
            val faultTable = rows.firstOrNull()?.firstOrNull()?.text?.contains("کانال/دوربین") == true
            val handoffTable = rows.firstOrNull()?.any { it.text.contains("زمان و منطقه") } == true
            return when {
                cameraRows.isNotEmpty() && counts["cameraCount"] != null -> {
                    val template = cameraRows.first()
                    val fixedRows = rows.drop(1).filterNot { it in cameraRows }
                    listOf(rows.first()) + (1..counts.getValue("cameraCount")).map { number ->
                        template.mapIndexed { index, cell -> if (index == 0) cell.copy(text = "دوربین ${number.toPersianDigits()}") else cell }
                    } + fixedRows
                }
                camRows.isNotEmpty() && counts["cameraCount"] != null -> {
                    val template = camRows.first()
                    listOf(rows.first()) + (1..counts.getValue("cameraCount")).map { number ->
                        template.mapIndexed { index, cell -> if (index == 0) cell.copy(text = "CAM-$number") else cell }
                    }
                }
                faultTable && counts["recordRows"] != null -> {
                    val template = rows[1]
                    listOf(rows.first()) + List(counts.getValue("recordRows")) { template }
                }
                handoffTable && counts["handoffRows"] != null -> {
                    val template = rows[1]
                    listOf(rows.first()) + List(counts.getValue("handoffRows")) { template }
                }
                else -> rows
            }
        }
        fun transform(block: ContentBlock): ContentBlock = when (block) {
            is TableBlock -> block.copy(rows = rowsFor(block))
            is ContainerBlock -> block.copy(children = block.children.map(::transform))
            is CalloutBlock -> block.copy(children = block.children.map(::transform))
            else -> block
        }
        return card.copy(children = card.children.map(::transform))
    }

    private fun Int.toPersianDigits(): String = toString().map { ch ->
        if (ch in '0'..'9') ('۰'.code + (ch - '0')).toChar() else ch
    }.joinToString("")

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

    private const val STYLE = "@page{size:A4;margin:12mm}" +
        "*{box-sizing:border-box}body{font-family:sans-serif;font-size:10.5pt;line-height:1.75;color:#17212b;margin:0;background:#fff}" +
        ".sheet{position:relative;min-height:273mm;border:1.2pt solid #9aa8b5;padding:10mm 11mm 16mm;background:#fff}" +
        ".brand{display:flex;align-items:center;gap:8pt;color:#263f55;font-size:9pt;font-weight:bold}" +
        ".brand-mark{display:inline-block;background:#203d55;color:#fff;padding:4pt 7pt;border-radius:3pt;letter-spacing:.5pt}" +
        ".doc-kind{margin-inline-start:auto;color:#66798a;font-weight:normal}" +
        ".rule{height:2pt;background:#b58a4b;margin:8pt 0 12pt}" +
        "h1{font-size:15pt;line-height:1.6;color:#173b56;margin:0 0 12pt;padding:0 0 7pt;border-bottom:1pt solid #d5dde4}" +
        "h2,h3,h4{font-size:12pt;color:#234a66;margin:11pt 0 5pt;break-after:avoid}p{margin:5pt 0}" +
        ".chk{display:flex;align-items:flex-start;gap:8pt;margin:5pt 0;break-inside:avoid;color:#263746}" +
        ".box{flex:none;width:11pt;height:11pt;border:1.3pt solid #43596b;border-radius:2pt;margin-top:4pt;-webkit-print-color-adjust:exact;print-color-adjust:exact}" +
        ".box.on{background:#234a66;box-shadow:inset 0 0 0 2pt #fff}" +
        "table{border-collapse:collapse;width:100%;margin:9pt 0;border:1pt solid #8797a5;font-size:9.5pt}" +
        "th,td{border:0.7pt solid #aeb9c2;padding:6pt 7pt;text-align:start;vertical-align:top}" +
        "th{background:#eaf0f4;color:#203d55;font-weight:bold;-webkit-print-color-adjust:exact;print-color-adjust:exact}" +
        "tr:nth-child(even) td{background:#f8fafb;-webkit-print-color-adjust:exact;print-color-adjust:exact}tr{break-inside:avoid}" +
        ".callout{border:1pt solid #c5d0d8;border-inline-start:3pt solid #b58a4b;background:#f7f9fa;padding:7pt 9pt;margin:8pt 0;break-inside:avoid}" +
        "pre{direction:ltr;text-align:left;white-space:pre-wrap;font-family:monospace}code{font-family:monospace;direction:ltr;unicode-bidi:embed}" +
        ".meta{font-size:8.5pt;color:#66798a}.sheet footer{position:absolute;bottom:5mm;inset-inline:11mm;border-top:.7pt solid #d5dde4;padding-top:4pt;color:#71808d;font-size:8pt;display:flex;justify-content:space-between}" +
        "ul,ol{padding-inline-start:22pt}li{margin:3pt 0}pre,table,.callout{break-inside:avoid}" +
        "@media screen{body{padding:12px;background:#eef2f5}.sheet{max-width:186mm;margin:auto;box-shadow:0 2px 12px #20304022}}"
}
