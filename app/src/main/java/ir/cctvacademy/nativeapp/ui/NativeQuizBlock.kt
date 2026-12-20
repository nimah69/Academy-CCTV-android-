package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.AcademyQuiz
import ir.cctvacademy.nativeapp.domain.QuizSession

/** Single-answer quiz renderer matching the HTML exercise's one-answer-per-page-session behavior. */
@Composable
fun NativeQuizBlock(quiz: AcademyQuiz, onAnswered: (AcademyQuiz, Boolean) -> Unit) {
    // The session store restores the answered state after leaving and re-entering the topic (source: page session).
    val sessionAnswer = QuizSession.answerOf(quiz.id)
    var selected by rememberSaveable(quiz.id) { mutableIntStateOf(sessionAnswer ?: -1) }
    var answered by rememberSaveable(quiz.id) { mutableStateOf(sessionAnswer != null) }
    val correct = selected in quiz.correctOptionIndexes
    Card(
        Modifier.fillMaxWidth().semantics { contentDescription = quiz.source.sourceRef },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(quiz.question), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            quiz.options.forEachIndexed { index, option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected == index, onClick = { if (!answered) selected = index }, enabled = !answered)
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display(option), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(onClick = {
                if (!answered && selected >= 0) {
                    answered = true
                    // Only the first answer of the session is reported, so re-entry or double taps never double count.
                    if (QuizSession.tryAnswer(quiz.id, selected)) onAnswered(quiz, correct)
                }
            }, enabled = !answered && selected >= 0) { Text("ثبت پاسخ") }
            if (answered) {
                Text(if (correct) "✓ درست" else "✗ نادرست", color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Text(ir.cctvacademy.nativeapp.content.BidiText.display(quiz.explanation), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
