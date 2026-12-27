package ir.cctvacademy.nativeapp.ui

import ir.cctvacademy.nativeapp.domain.sectionKind
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.domain.KeyNote
import ir.cctvacademy.nativeapp.domain.LessonSection

/** Compact lesson header: location, text size, bookmark, title and the quick index. */
@Composable
internal fun LessonHeader(
    topicId: String,
    location: String,
    title: String,
    sections: List<LessonSection>,
    actions: @Composable () -> Unit = {},
    onSection: (LessonSection) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 2.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                location,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            actions()
            TextSizeButtons()
            BookmarkButton(topicId)
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (sections.size > 1) {
            LazyRow(Modifier.fillMaxWidth().testTag("lesson-sections"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections, key = { it.label }) { section ->
                    val tone = lightTone(sectionKind(null, section.label))
                    AssistChip(
                        colors = if (tone == null) AssistChipDefaults.assistChipColors()
                        else AssistChipDefaults.assistChipColors(containerColor = tone.container, labelColor = tone.accent),
                        onClick = { onSection(section) },
                        label = { Text(section.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 180.dp)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TextSizeButtons() {
    val context = LocalContext.current
    val prefs = remember(context) { uiPrefs(context) }
    fun step(delta: Float) {
        val next = (prefs.getFloat("font_scale", 1f) + delta).coerceIn(0.85f, 1.4f)
        prefs.edit().putFloat("font_scale", next).apply()
    }
    listOf(Triple("A−", "متن کوچک‌تر", -0.1f), Triple("A+", "متن بزرگ‌تر", 0.1f)).forEach { (label, description, delta) ->
        TextButton(
            onClick = { step(delta) },
            modifier = Modifier.widthIn(min = 40.dp).semantics { contentDescription = description },
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) { Text(label) }
    }
}

/** The highlighted note above the lesson text; tapping it jumps to where the text comes from. */
@Composable
internal fun KeyNoteCard(note: KeyNote, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("lesson-key-note").clickable(onClick = onOpen),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("نکته مهم · ${note.label}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(note.text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
