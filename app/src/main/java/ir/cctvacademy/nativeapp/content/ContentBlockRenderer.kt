package ir.cctvacademy.nativeapp.content

import android.graphics.drawable.PictureDrawable
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.caverock.androidsvg.SVG

/**
 * Native Compose renderer for source-derived content blocks. The input list is rendered in source order.
 * [onNavigate] receives the raw source target (for example "t17") when the reader taps an internal link;
 * resolution and navigation are the caller's job so every chapter shares one renderer.
 */
@Composable
fun NativeContentBlocks(blocks: List<ContentBlock>, modifier: Modifier = Modifier, labs: Map<String, AcademyLab> = emptyMap(), quizzes: Map<String, AcademyQuiz> = emptyMap(), onQuizAnswered: (AcademyQuiz, Boolean) -> Unit = { _, _ -> }, onNavigate: (String) -> Unit = {}) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        blocks.filterNot { it is OmittedBlock }.forEach { block -> NativeContentBlock(block, labs, quizzes, onQuizAnswered, onNavigate) }
    }
}

@Composable
fun NativeContentBlock(block: ContentBlock, labs: Map<String, AcademyLab> = emptyMap(), quizzes: Map<String, AcademyQuiz> = emptyMap(), onQuizAnswered: (AcademyQuiz, Boolean) -> Unit = { _, _ -> }, onNavigate: (String) -> Unit = {}) {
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
        is ParagraphBlock -> Text(block.text, modifier = sourceModifier, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Start)
        is TextFragmentBlock -> if (block.text.isNotBlank()) Text(block.text, modifier = sourceModifier, style = MaterialTheme.typography.bodyMedium)
        is RichTextBlock -> RichTextContent(block, sourceModifier, onNavigate)
        is SourceMetadataBlock -> Text(block.text, modifier = sourceModifier, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        is InlineCodeBlock -> CodeSurface(block.code, sourceModifier, block.id)
        is CodeBlock -> CodeSurface(block.code, sourceModifier, block.id)
        is FormulaBlock -> CodeSurface(block.expression, sourceModifier, block.id)
        is TableBlock -> NativeTable(block, sourceModifier)
        is DiagramBlock -> StaticSvg(block, sourceModifier)
        is ImagePlaceholderBlock -> Card(modifier = sourceModifier, shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("تصویر مبدأ در نسخه Native بارگذاری نمی‌شود", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                block.altText?.let { Text(it, fontWeight = FontWeight.SemiBold) }
                block.caption?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
        is CalloutBlock -> CalloutSurface(block, sourceModifier, labs, quizzes, onQuizAnswered, onNavigate)
        is ListBlock -> Column(sourceModifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEachIndexed { index, item ->
                Text(if (block.ordered) "${index + 1}. $item" else "• $item", style = MaterialTheme.typography.bodyMedium)
            }
        }
        is ContainerBlock -> Column(sourceModifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (block.text.isNotBlank()) Text(block.text, fontWeight = FontWeight.SemiBold)
            NativeContentBlocks(block.children, labs = labs, quizzes = quizzes, onQuizAnswered = onQuizAnswered, onNavigate = onNavigate)
        }
        is QuizBlock -> quizzes[block.quizId]?.let { ir.cctvacademy.nativeapp.ui.NativeQuizBlock(it, onQuizAnswered) }
            ?: ReferencePending(block.id, block.source.sourceRef, "آزمون مرجع", "داده این آزمون در Fixture موجود نیست.")
        is PracticeBlock -> ReferencePending(block.id, block.source.sourceRef, "تمرین مرجع", "موتور تمرین Native این رفرنس هنوز مهاجرت نشده است.")
        is LabBlock -> {
            val lab = labs[block.source.sourceRef]
            when (lab?.category) {
                LabCategory.WORKSHOP -> ir.cctvacademy.nativeapp.ui.NativeWorkshopRenderer(lab)
                LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)
                LabCategory.HTML_CONTROLS -> ir.cctvacademy.nativeapp.ui.NativeHtmlLabBlock(lab)
                else -> ReferencePending(block.id, block.source.sourceRef, "آزمایشگاه مرجع", "موتور Native این آزمایشگاه هنوز مهاجرت نشده است.")
            }
        }
        is OmittedBlock -> ReferencePending(block.id, block.source.sourceRef, "بخش اجرا نشده", block.reason)
        is UnknownHtmlBlock -> if (block.text.isNotBlank()) Text(block.text, modifier = sourceModifier, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun rememberLinkStyles(): TextLinkStyles {
    val color = MaterialTheme.colorScheme.primary
    return remember(color) { TextLinkStyles(SpanStyle(color = color, textDecoration = TextDecoration.Underline)) }
}

/** Appends one inline run: internal links become tappable, code stays monospace, everything else is plain. */
private fun AnnotatedString.Builder.appendSegment(segment: RichTextSegment, linkStyles: TextLinkStyles, onNavigate: (String) -> Unit) {
    val target = segment.linkTarget
    when {
        target != null -> withLink(LinkAnnotation.Clickable(tag = target, styles = linkStyles, linkInteractionListener = { onNavigate(target) })) { append(segment.text) }
        segment.isCode -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x1F808080))) { append(segment.text) }
        else -> append(segment.text)
    }
}

@Composable
private fun RichTextContent(block: RichTextBlock, modifier: Modifier, onNavigate: (String) -> Unit) {
    val linkStyles = rememberLinkStyles()
    val annotated = remember(block.segments, linkStyles, onNavigate) {
        buildAnnotatedString {
            block.segments.forEach { segment -> appendSegment(segment, linkStyles, onNavigate) }
        }
    }
    Text(annotated, modifier = modifier, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Start)
}

@Composable
private fun CodeSurface(value: String, modifier: Modifier, id: String) {
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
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
                            cell.text,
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
private fun CalloutSurface(block: CalloutBlock, modifier: Modifier, labs: Map<String, AcademyLab>, quizzes: Map<String, AcademyQuiz>, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit, onNavigate: (String) -> Unit) {
    val background = when (block.style) {
        CalloutStyle.ALERT, CalloutStyle.TRAP -> MaterialTheme.colorScheme.errorContainer
        CalloutStyle.TIP -> MaterialTheme.colorScheme.tertiaryContainer
        CalloutStyle.EXAMPLE -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = background)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            block.label?.let { Text(it, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
            if (block.children.isEmpty()) {
                if (block.text.isNotBlank()) Text(block.text, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Start)
            } else {
                CalloutChildren(block.children, labs, quizzes, onQuizAnswered, onNavigate)
            }
        }
    }
}

private fun isInlineFragment(block: ContentBlock): Boolean = block is TextFragmentBlock || block is RichTextBlock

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
private fun CalloutChildren(children: List<ContentBlock>, labs: Map<String, AcademyLab>, quizzes: Map<String, AcademyQuiz>, onQuizAnswered: (AcademyQuiz, Boolean) -> Unit, onNavigate: (String) -> Unit) {
    val groups = remember(children) { groupInlineRuns(children.filterNot { it is OmittedBlock }) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        groups.forEach { group ->
            if (group.size > 1) InlineRun(group, onNavigate)
            else NativeContentBlock(group.first(), labs, quizzes, onQuizAnswered, onNavigate)
        }
    }
}

@Composable
private fun InlineRun(parts: List<ContentBlock>, onNavigate: (String) -> Unit) {
    val first = parts.first()
    val linkStyles = rememberLinkStyles()
    val annotated = remember(parts, linkStyles, onNavigate) {
        buildAnnotatedString {
            parts.forEach { part ->
                if (part is TextFragmentBlock) {
                    append(part.text)
                } else if (part is RichTextBlock) {
                    part.segments.forEach { segment -> appendSegment(segment, linkStyles, onNavigate) }
                }
            }
        }
    }
    Text(
        annotated,
        modifier = Modifier.fillMaxWidth().testTag("content-${first.id}").semantics { contentDescription = first.source.sourceRef },
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Start,
    )
}

@Composable
private fun StaticSvg(block: DiagramBlock, modifier: Modifier) {
    val drawable = remember(block.svgMarkup) {
        runCatching {
            val normalized = block.svgMarkup
                .replace("viewbox=", "viewBox=")
                .replace("markerheight=", "markerHeight=")
                .replace("markerwidth=", "markerWidth=")
                .replace("refx=", "refX=")
                .replace("refy=", "refY=")
                .replace(Regex("var\\(--[^,]+,([^)]+)\\)")) { match -> match.groupValues[1] }
            PictureDrawable(SVG.getFromString(normalized).renderToPicture())
        }.getOrNull()
    }
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (drawable != null) {
                AndroidView(
                    factory = { context ->
                        ImageView(context).apply {
                            adjustViewBounds = true
                            scaleType = ImageView.ScaleType.FIT_CENTER
                            setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                            setImageDrawable(drawable)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 260.dp).testTag("svg-${block.id}")
                )
            } else {
                Text("نمایش SVG ثابت ممکن نشد.", color = MaterialTheme.colorScheme.error)
            }
            block.accessibilityLabel?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
            block.caption?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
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
