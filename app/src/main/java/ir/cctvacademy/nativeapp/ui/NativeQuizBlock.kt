package ir.cctvacademy.nativeapp.ui

import ir.cctvacademy.nativeapp.domain.SectionKind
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

/** Single-answer quiz renderer matching the HTML exercise's one-answer-per-page-session behavior. */
@Composable
fun NativeQuizBlock(quiz: AcademyQuiz, savedAnswer: Boolean?, answerLoaded: Boolean, onAnswered: (AcademyQuiz, Boolean) -> Unit) {
    var selected by rememberSaveable(quiz.id) { mutableIntStateOf(-1) }
    var answered by rememberSaveable(quiz.id) { mutableStateOf(false) }
    LaunchedEffect(quiz.id, answerLoaded, savedAnswer) {
        if (answerLoaded && savedAnswer != null) { answered = true; selected = -2 }
    }
    val correct = if (selected == -2) savedAnswer == true else selected in quiz.correctOptionIndexes
    Card(
        Modifier.fillMaxWidth().semantics { contentDescription = quiz.source.sourceRef },
        colors = CardDefaults.cardColors(containerColor = lightTone(SectionKind.QUIZ)?.container ?: MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(quiz.question, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            quiz.options.forEachIndexed { index, option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected == index, onClick = { if (!answered) selected = index }, enabled = !answered)
                    Text(option, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            AcademyButton(onClick = {
                if (!answered && selected >= 0) {
                    answered = true
                    onAnswered(quiz, correct)
                }
            }, enabled = answerLoaded && !answered && selected >= 0) { Text("ثبت پاسخ") }
            if (answered) {
                Text(if (correct) "✓ درست" else "✗ نادرست", color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Text(quiz.explanation, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
