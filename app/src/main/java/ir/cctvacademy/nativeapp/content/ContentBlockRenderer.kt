package ir.cctvacademy.nativeapp.content

import ir.cctvacademy.nativeapp.ui.startStripe
import ir.cctvacademy.nativeapp.ui.lightTone
import ir.cctvacademy.nativeapp.domain.sectionKind
import ir.cctvacademy.nativeapp.domain.SectionKind
import androidx.compose.foundation.BorderStroke
import ir.cctvacademy.nativeapp.ui.AcademyButton
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Optional screen-level store of checklist states (block id -> checked), so a form card can be printed as filled in. */
val LocalChecklistStates = compositionLocalOf<SnapshotStateMap<String, Boolean>?> { null }

/** When provided, every `form-card` shows a print action that calls it (the source prints one card per button). */
val LocalFormCardPrinter = compositionLocalOf<((ContainerBlock, Map<String, Int>) -> Unit)?> { null }

/** Lesson-scoped navigation callback for opening the exact referenced practice. */
val LocalPracticeNavigator = compositionLocalOf<((String) -> Unit)?> { null }

/** Renders referenced practice items inline when a lesson provides a native card renderer. */
val LocalPracticeRenderer = compositionLocalOf<(@Composable (String) -> Unit)?> { null }

/** Lesson label -> open action, used to link "related lessons" paragraphs where the source has them. */
val LocalRelatedLessons = compositionLocalOf<Map<String, () -> Unit>> { emptyMap() }

/** Native Compose renderer for source-derived content blocks. The input list is rendered in source order. */
@Composable
fun NativeContentBlocks(blocks: List<ContentBlock>, modifier: Modifier = Modifier, labs: Map<String, AcademyLab> = emptyMap(), quizzes: Map<String, AcademyQuiz> = emptyMap(), quizResults: Map<String, Boolean> = emptyMap(), quizResultsLoaded: Boolean = true, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit = { _, _ -> }) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        blocks.forEach { block -> NativeContentBlock(block, labs, quizzes, quizResults, quizResultsLoaded, onQuizAnswered) }
    }
}

@Composable
fun NativeContentBlock(block: ContentBlock, labs: Map<String, AcademyLab> = emptyMap(), quizzes: Map<String, AcademyQuiz> = emptyMap(), quizResults: Map<String, Boolean> = emptyMap(), quizResultsLoaded: Boolean = true, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit = { _, _ -> }) {
    val sourceModifier = Modifier
        .fillMaxWidth()
        .testTag("content-${block.id}")
        .semantics { contentDescription = block.source.sourceRef }
    when (block) {
        is HeadingBlock -> if (block.role != "topic_title") {
            Text(block.text, modifier = sourceModifier, style = when (block.level) {
                1 -> MaterialTheme.typography.headlineSmall
                2 -> MaterialTheme.typography.titleLarge
                else -> MaterialTheme.typography.titleMedium
            }, fontWeight = FontWeight.Bold)
        }
        is ParagraphBlock -> Text(linkLessons(block.text), modifier = sourceModifier, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Start)
        is TextFragmentBlock -> if (block.text.isNotBlank()) Text(linkLessons(block.text), modifier = sourceModifier, style = MaterialTheme.typography.bodyMedium)
        is RichTextBlock -> RichTextContent(block, sourceModifier)
        is SourceMetadataBlock -> Text(block.text, modifier = sourceModifier, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        is InlineCodeBlock -> CodeSurface(block.code, sourceModifier, block.id)
        is CodeBlock -> CodeSurface(block.code, sourceModifier, block.id)
        is FormulaBlock -> CodeSurface(block.expression, sourceModifier, block.id)
        is TableBlock -> NativeTable(block, sourceModifier)
        is ChecklistBlock -> {
            val checklistStates = LocalChecklistStates.current
            var checked by rememberSaveable(block.id) { mutableStateOf(block.initiallyChecked) }
            LaunchedEffect(block.id, checked) { checklistStates?.put(block.id, checked) }
            Row(sourceModifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = checked, onCheckedChange = { checked = it })
                Text(block.text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            }
        }
        is CalloutBlock -> CalloutSurface(block, sourceModifier, labs, quizzes, quizResults, quizResultsLoaded, onQuizAnswered)
        is ListBlock -> Column(sourceModifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEachIndexed { index, item ->
                Text(linkLessons(if (block.ordered) "${index + 1}. $item" else "• $item"), style = MaterialTheme.typography.bodyMedium)
            }
        }
        is ContainerBlock -> {
            if (block.kind == "form-card") {
                val printControl = FormCardPrintHtml.controlFor(block)
                var printCount by rememberSaveable(block.id, printControl?.key) {
                    mutableStateOf(printControl?.defaultValue?.toString().orEmpty())
                }
                Card(
                    modifier = sourceModifier,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (printControl != null) {
                            OutlinedTextField(
                                value = printCount,
                                onValueChange = { value ->
                                    if (value.length <= 3 && value.all(Char::isDigit)) printCount = value
                                },
                                modifier = Modifier.fillMaxWidth().testTag("print-count-${block.id}"),
                                label = { Text(printControl.label) },
                                supportingText = { Text("تعداد موردنظر برای خروجی چاپ (۱ تا ${printControl.maxValue})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = printCount.map { ch -> if (ch in '۰'..'۹') ('0'.code + (ch - '۰')).toChar() else ch }.joinToString("")
                                    .toIntOrNull()?.let { it !in 1..printControl.maxValue } ?: true
                            )
                        }
                        if (block.text.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    block.text,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        NativeContentBlocks(block.children, labs = labs, quizzes = quizzes, quizResults = quizResults, quizResultsLoaded = quizResultsLoaded, onQuizAnswered = onQuizAnswered)
                        val printFormCard = LocalFormCardPrinter.current
                        if (printFormCard != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                FilledTonalButton(
                                    onClick = {
                                        val parsed = printCount.map { ch -> if (ch in '۰'..'۹') ('0'.code + (ch - '۰')).toChar() else ch }.joinToString("").toIntOrNull()
                                        val count = printControl?.let { parsed?.coerceIn(1, it.maxValue) ?: it.defaultValue }
                                        printFormCard(block, if (printControl != null && count != null) mapOf(printControl.key to count) else emptyMap())
                                    },
                                    enabled = printControl == null || printCount.map { ch -> if (ch in '۰'..'۹') ('0'.code + (ch - '۰')).toChar() else ch }.joinToString("").toIntOrNull()?.let { it in 1..printControl.maxValue } == true,
                                    modifier = Modifier.testTag("print-${block.id}"),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("🖨 چاپ این فرم") }
                            }
                        }
                    }
                }
            } else {
                Column(sourceModifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (block.text.isNotBlank()) Text(block.text, fontWeight = FontWeight.SemiBold)
                    NativeContentBlocks(block.children, labs = labs, quizzes = quizzes, quizResults = quizResults, quizResultsLoaded = quizResultsLoaded, onQuizAnswered = onQuizAnswered)
                }
            }
        }
        is QuizBlock -> quizzes[block.quizId]?.let { ir.cctvacademy.nativeapp.ui.NativeQuizBlock(it, quizResults[it.id], quizResultsLoaded, onQuizAnswered) }
            ?: ReferencePending(block.id, block.source.sourceRef, "آزمون مرجع", "داده این آزمون در Fixture موجود نیست.")
        is PracticeBlock -> {
            val renderPractice = LocalPracticeRenderer.current
            if (renderPractice != null) {
                renderPractice(block.practiceId)
            } else {
                val openPractice = LocalPracticeNavigator.current
                Card(modifier = sourceModifier, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تمرین مرتبط", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (openPractice != null) {
                            AcademyButton(onClick = { openPractice(block.practiceId) }, modifier = Modifier.testTag("open-practice-${block.id}")) {
                                Text("رفتن به تمرین")
                            }
                        } else {
                            Text("برای بازکردن این تمرین، صفحهٔ درس باید ناوبری تمرین را فراهم کند.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        is LabBlock -> {
            val lab = labs[block.source.sourceRef]
            when (lab?.category) {
                LabCategory.WORKSHOP -> ir.cctvacademy.nativeapp.ui.NativeWorkshopRenderer(lab)
                LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)
                LabCategory.HTML_CONTROLS -> ir.cctvacademy.nativeapp.ui.NativeHtmlLabBlock(lab)
                else -> ReferencePending(block.id, block.source.sourceRef, "آزمایشگاه مرجع", "موتور Native این آزمایشگاه هنوز مهاجرت نشده است.")
            }
        }
        is OmittedBlock -> Unit // Visual content is excluded from the native app without a placeholder.
        is UnknownHtmlBlock -> if (block.text.isNotBlank()) Text(linkLessons(block.text), modifier = sourceModifier, style = MaterialTheme.typography.bodyMedium)
    }
}


/** Turns every known "موضوع N" inside [text] into a link to that lesson. */
@Composable
private fun linkLessons(text: AnnotatedString): AnnotatedString {
    val lessons = LocalRelatedLessons.current
    val ranges = relatedLessonLinks(text.text, lessons.keys)
    if (ranges.isEmpty()) return text
    val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    return buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
            val label = text.text.substring(range)
            addLink(LinkAnnotation.Clickable(label, linkStyle) { lessons[label]?.invoke() }, range.first, range.last + 1)
        }
    }
}

@Composable
private fun linkLessons(text: String): AnnotatedString = linkLessons(AnnotatedString(text))

@Composable
private fun RichTextContent(block: RichTextBlock, modifier: Modifier) {
    val annotated = remember(block.segments) {
        buildAnnotatedString {
            block.segments.forEach { segment ->
                if (segment.isCode) {
                    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x1F808080))) {
                        append(segment.text)
                    }
                } else append(segment.text)
            }
        }
    }
    Text(linkLessons(annotated), modifier = modifier, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Start)
}

@Composable
private fun CodeSurface(value: String, modifier: Modifier, id: String) {
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainerLowest, shape = RoundedCornerShape(8.dp)) {
            Text(value, Modifier.padding(12.dp).testTag("code-$id"), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Start)
        }
    }
}

@Composable
private fun NativeTable(block: TableBlock, modifier: Modifier) {
    val columns = block.rows.maxOfOrNull { row -> row.sumOf { it.columnSpan.coerceAtLeast(1) } } ?: 1
    // Narrow tables share the available width; wide tables keep fixed columns and scroll horizontally.
    val fitsScreen = columns <= 4
    val scrollState = rememberScrollState()
    Column(if (fitsScreen) modifier else modifier.horizontalScroll(scrollState), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        block.rows.forEachIndexed { rowIndex, row ->
            Row(
                (if (fitsScreen) Modifier.fillMaxWidth() else Modifier).height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                row.forEach { cell ->
                    val span = cell.columnSpan.coerceAtLeast(1)
                    Surface(
                        modifier = (if (fitsScreen) Modifier.weight(span.toFloat()) else Modifier.width(128.dp * span.toFloat())).fillMaxHeight(),
                        color = if (cell.header) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            linkLessons(cell.text),
                            Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
                            fontWeight = if (cell.header || rowIndex == 0) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
                val used = row.sumOf { it.columnSpan.coerceAtLeast(1) }
                if (fitsScreen && used < columns) Spacer(Modifier.weight((columns - used).toFloat()))
            }
        }
    }
}

@Composable
private fun CalloutSurface(block: CalloutBlock, modifier: Modifier, labs: Map<String, AcademyLab>, quizzes: Map<String, AcademyQuiz>, quizResults: Map<String, Boolean>, quizResultsLoaded: Boolean, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit) {
    val kind = sectionKind(block.style, block.label)
    val tone = lightTone(kind)
    val warning = kind == SectionKind.WARNING
    val accent = tone?.accent ?: when (block.style) {
        CalloutStyle.ALERT, CalloutStyle.TRAP -> MaterialTheme.colorScheme.error
        CalloutStyle.TIP, CalloutStyle.EXAMPLE -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = tone?.container ?: MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (tone != null) accent.copy(alpha = 0.45f) else if (warning) accent else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().then(if (tone != null) Modifier.startStripe(accent) else Modifier).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            block.label?.let { Text(it, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent) }
            if (block.children.isEmpty()) {
                if (block.text.isNotBlank()) Text(linkLessons(block.text), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Start)
            } else {
                CalloutChildren(block.children, labs, quizzes, quizResults, quizResultsLoaded, onQuizAnswered)
            }
        }
    }
}

// A lesson link that the source keeps as its own element still belongs to the surrounding sentence.
private fun isInlineFragment(block: ContentBlock): Boolean = block is TextFragmentBlock || block is RichTextBlock ||
    (block is UnknownHtmlBlock && block.text.trim().let { relatedLessonLinks(it, setOf(it)).isNotEmpty() })

private fun groupInlineRuns(blocks: List<ContentBlock>): List<List<ContentBlock>> {
    val groups = mutableListOf<MutableList<ContentBlock>>()
    blocks.forEach { block ->
        val last = groups.lastOrNull()
        if (last != null && isInlineFragment(block) && isInlineFragment(last.last())) last.add(block) else groups.add(mutableListOf(block))
    }
    return groups
}

/** Consecutive inline pieces of one source paragraph (text, links, code) are shown as a single wrapped paragraph. */
@Composable
private fun CalloutChildren(children: List<ContentBlock>, labs: Map<String, AcademyLab>, quizzes: Map<String, AcademyQuiz>, quizResults: Map<String, Boolean>, quizResultsLoaded: Boolean, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit) {
    val groups = remember(children) { groupInlineRuns(children) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        groups.forEach { group ->
            if (group.size > 1) InlineRun(group)
            else NativeContentBlock(group.first(), labs, quizzes, quizResults, quizResultsLoaded, onQuizAnswered)
        }
    }
}

@Composable
private fun InlineRun(parts: List<ContentBlock>) {
    val first = parts.first()
    val annotated = remember(parts) {
        buildAnnotatedString {
            parts.forEach { part ->
                if (part is TextFragmentBlock) {
                    append(part.text)
                } else if (part is UnknownHtmlBlock) {
                    append(part.text)
                } else if (part is RichTextBlock) {
                    part.segments.forEach { segment ->
                        if (segment.isCode) {
                            withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x1F808080))) { append(segment.text) }
                        } else append(segment.text)
                    }
                }
            }
        }
    }
    Text(
        linkLessons(annotated),
        modifier = Modifier.fillMaxWidth().testTag("content-${first.id}").semantics { contentDescription = first.source.sourceRef },
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Start,
    )
}

@Composable
private fun ReferencePending(id: String, sourceRef: String, title: String, detail: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("content-$id").semantics { contentDescription = sourceRef },
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall)
        }
    }
}
