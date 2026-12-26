package ir.cctvacademy.nativeapp.ui

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.content.AcademyQuiz
import ir.cctvacademy.nativeapp.content.NativeContentRepository
import ir.cctvacademy.nativeapp.data.AcademyRepository
import ir.cctvacademy.nativeapp.domain.*

/** Held above the navigation graph so a run survives switching tabs and rotating the device. */
internal class QuizSessionHolder(initial: QuizSession? = null) {
    var session by mutableStateOf(initial)

    companion object {
        val Saver = listSaver<QuizSessionHolder, Any>(
            save = { holder ->
                holder.session?.let {
                    listOf(it.mode.name, ArrayList(it.questionIds), ArrayList(it.answers), ArrayList(it.checked), it.index, it.finished)
                } ?: emptyList()
            },
            restore = { saved ->
                @Suppress("UNCHECKED_CAST")
                QuizSessionHolder(
                    if (saved.isEmpty()) null else QuizSession(
                        QuizMode.valueOf(saved[0] as String), saved[1] as List<String>, saved[2] as List<Int>,
                        saved[3] as List<Boolean>, saved[4] as Int, saved[5] as Boolean
                    )
                )
            }
        )
    }
}

@Composable
internal fun rememberQuizSessionHolder(): QuizSessionHolder = rememberSaveable(saver = QuizSessionHolder.Saver) { QuizSessionHolder() }

@Composable
internal fun QuizScreen(nav: NavHostController, repo: AcademyRepository, holder: QuizSessionHolder) {
    val context = LocalContext.current
    var bundle by remember(context) { mutableStateOf(NativeContentRepository.cachedOrNull()) }
    LaunchedEffect(context) { bundle = NativeContentRepository.load(context) }
    val quizzes = remember(bundle) { bundle?.quizzes?.associateBy { it.id }.orEmpty() }
    if (quizzes.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val session = holder.session
    when {
        session == null -> QuizSetup(repo, quizzes) { holder.session = it }
        session.finished -> QuizResult(nav, session, quizzes) { holder.session = null }
        else -> QuizRun(session, quizzes, onChange = { holder.session = it }, onQuit = { holder.session = null })
    }
}

@Composable
private fun QuizColumn(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("quiz-list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
private fun QuizSetup(repo: AcademyRepository, quizzes: Map<String, AcademyQuiz>, onStart: (QuizSession) -> Unit) {
    val catalog = rememberChapterCatalog(repo)
    var exam by rememberSaveable { mutableStateOf(false) }
    // 0 means every chapter.
    var chapter by rememberSaveable { mutableIntStateOf(0) }
    var count by rememberSaveable { mutableIntStateOf(10) }
    var picking by remember { mutableStateOf(false) }
    var wrongOnly by rememberSaveable { mutableStateOf(false) }
    var wrongIds by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(repo) { wrongIds = repo.wrongQuizIds() }
    val pool = remember(catalog.chapters, quizzes, chapter, wrongOnly, wrongIds) {
        val topicIds = catalog.chapters.firstOrNull { it.number == chapter }?.topicIds?.toSet()
        quizzes.values.filter { (topicIds == null || it.topicId in topicIds) && (!wrongOnly || it.id in wrongIds.orEmpty()) }.map { it.id }
    }
    QuizColumn {
        item { Text("آزمون", style = MaterialTheme.typography.titleLarge) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !exam, onClick = { exam = false }, label = { Text("تمرینی") })
                FilterChip(selected = exam, onClick = { exam = true; wrongOnly = false }, label = { Text("امتحانی") })
            }
        }
        item {
            Text(
                if (exam) "نتیجه و پاسخ درست در پایان نشان داده می‌شود." else "بعد از هر سؤال، پاسخ درست و توضیح را می‌بینی.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            FilterChip(selected = wrongOnly, onClick = { wrongOnly = !wrongOnly; if (wrongOnly) exam = false }, label = { Text("فقط پاسخ‌های نادرست درس‌ها") })
        }
        item {
            Box {
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth().testTag("quiz-scope")) {
                    Text(catalog.chapters.firstOrNull { it.number == chapter }?.title ?: "همه‌ی فصل‌ها")
                }
                DropdownMenu(expanded = picking, onDismissRequest = { picking = false }) {
                    DropdownMenuItem(text = { Text("همه‌ی فصل‌ها") }, onClick = { chapter = 0; picking = false })
                    catalog.chapters.forEach { row ->
                        DropdownMenuItem(text = { Text(row.title) }, onClick = { chapter = row.number; picking = false })
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 40, 0).forEach { option ->
                    FilterChip(selected = count == option, onClick = { count = option }, label = { Text(if (option == 0) "همه" else "$option سؤال") })
                }
            }
        }
        item { Text(if (wrongOnly && wrongIds == null) "در حال بارگذاری…" else "${pool.size} سؤال در این محدوده", style = MaterialTheme.typography.bodySmall) }
        if (wrongOnly && wrongIds != null && pool.isEmpty()) item { Text("در این محدوده پاسخ نادرستی از درس‌ها ثبت نشده است.") }
        item {
            AcademyButton(
                onClick = { onStart(newQuizSession(if (exam) QuizMode.EXAM else QuizMode.PRACTICE, pool, count.takeIf { it > 0 })) },
                enabled = pool.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().testTag("quiz-start")
            ) { Text("شروع") }
        }
        item {
            Text(
                "پاسخ‌های این بخش جدا از آزمون داخل درس‌هاست و آن‌ها را تغییر نمی‌دهد.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuizRun(session: QuizSession, quizzes: Map<String, AcademyQuiz>, onChange: (QuizSession) -> Unit, onQuit: () -> Unit) {
    val quiz = quizzes[session.questionIds[session.index]] ?: return
    val selected = session.answers[session.index]
    val checked = session.checked[session.index]
    var confirmFinish by remember { mutableStateOf(false) }
    var confirmQuit by remember { mutableStateOf(false) }
    QuizColumn {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("سؤال ${session.index + 1} از ${session.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                TextButton(onClick = { confirmQuit = true }) { Text("انصراف") }
            }
        }
        item {
            LinearProgressIndicator(progress = { (session.index + 1f) / session.size }, modifier = Modifier.fillMaxWidth().height(4.dp))
        }
        item(key = "question-${quiz.id}") { Text(quiz.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        quiz.options.forEachIndexed { index, option ->
            item(key = "${quiz.id}-$index") {
                HomeCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable(enabled = !checked, role = Role.RadioButton) { onChange(session.choose(index)) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == index, onClick = null, modifier = Modifier.padding(end = 8.dp))
                        Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        if (checked) {
            item { Verdict(quiz, selected) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (session.mode == QuizMode.EXAM) {
                    OutlinedButton(onClick = { onChange(session.move(-1)) }, enabled = session.index > 0, modifier = Modifier.weight(1f)) { Text("قبلی") }
                }
                val needsCheck = session.mode == QuizMode.PRACTICE && !checked
                AcademyButton(
                    onClick = {
                        when {
                            needsCheck -> onChange(session.check())
                            !session.isLast -> onChange(session.move(1))
                            session.unanswered > 0 -> confirmFinish = true
                            else -> onChange(session.finish())
                        }
                    },
                    enabled = !needsCheck || selected != NO_ANSWER,
                    modifier = Modifier.weight(1f).testTag("quiz-next")
                ) {
                    Text(if (needsCheck) "ثبت پاسخ" else if (session.isLast) "پایان و نتیجه" else "بعدی")
                }
            }
        }
        if (session.mode == QuizMode.EXAM && !session.isLast) {
            item {
                TextButton(onClick = { if (session.unanswered > 0) confirmFinish = true else onChange(session.finish()) }, modifier = Modifier.testTag("quiz-finish")) {
                    Text("پایان آزمون")
                }
            }
        }
    }
    if (confirmFinish) {
        ConfirmDialog("${session.unanswered} سؤال بی‌پاسخ مانده است. آزمون تمام شود؟", "تمام شود", { confirmFinish = false }) {
            onChange(session.finish())
        }
    }
    if (confirmQuit) {
        ConfirmDialog("این دور کنار گذاشته شود؟", "کنار بگذار", { confirmQuit = false }, onQuit)
    }
}

@Composable
private fun ConfirmDialog(message: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(message) },
        confirmButton = { TextButton(onClick = { onDismiss(); onConfirm() }) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ادامه می‌دهم") } }
    )
}

@Composable
private fun Verdict(quiz: AcademyQuiz, answer: Int) {
    val correct = isCorrect(quiz, answer)
    HomeCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (correct) "✓ درست" else if (answer == NO_ANSWER) "بی‌پاسخ" else "✗ نادرست",
                color = if (correct) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
            if (!correct) {
                Text(
                    "پاسخ درست: " + quiz.correctOptionIndexes.mapNotNull { quiz.options.getOrNull(it) }.joinToString("، "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(quiz.explanation, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun QuizResult(nav: NavHostController, session: QuizSession, quizzes: Map<String, AcademyQuiz>, onRestart: () -> Unit) {
    val correct = session.correctCount(quizzes)
    val missed = session.questionIds.indices.filter { !isCorrect(quizzes[session.questionIds[it]], session.answers[it]) }
    QuizColumn {
        item { Text("نتیجه", style = MaterialTheme.typography.titleLarge) }
        item {
            Text(
                "$correct از ${session.size} درست · ${correct * 100 / session.size.coerceAtLeast(1)}٪",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("quiz-score")
            )
        }
        item { AcademyButton(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text("دور جدید") } }
        if (missed.isNotEmpty()) item { Text("مرور سؤال‌های نادرست و بی‌پاسخ", style = MaterialTheme.typography.titleMedium) }
        missed.forEach { position ->
            val quiz = quizzes[session.questionIds[position]] ?: return@forEach
            item(key = "missed-${quiz.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Text(quiz.question, style = MaterialTheme.typography.titleSmall)
                    Verdict(quiz, session.answers[position])
                    TextButton(onClick = { nav.navigate("topic/" + Uri.encode(quiz.topicId)) }) { Text("مطالعه‌ی درس این سؤال") }
                }
            }
        }
    }
}
