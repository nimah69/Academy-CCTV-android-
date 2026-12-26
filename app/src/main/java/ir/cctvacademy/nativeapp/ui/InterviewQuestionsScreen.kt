package ir.cctvacademy.nativeapp.ui

import androidx.navigation.NavHostController
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.PackagedInterviewQuestions
import ir.cctvacademy.nativeapp.content.filterInterviewQuestions
import ir.cctvacademy.nativeapp.data.SeedData

@Composable
fun InterviewQuestionsScreen(nav: NavHostController) {
    val context = LocalContext.current
    var questions by remember(context) { mutableStateOf<List<ir.cctvacademy.nativeapp.content.InterviewQuestion>?>(null) }
    var topicIds by remember(context) { mutableStateOf(SeedData.topics.map { it.id }.toSet()) }
    var questionsLoaded by remember(context) { mutableStateOf(false) }
    LaunchedEffect(context) {
        val fixture = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
        questions = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            PackagedInterviewQuestions.load { name -> context.assets.open(name) }
        }
        topicIds = fixture?.topics.orEmpty().map { it.id }.toSet() + SeedData.topics.map { it.id }
        questionsLoaded = true
    }
    var query by rememberSaveable { mutableStateOf("") }
    var revealed by rememberSaveable { mutableStateOf(setOf<String>()) }
    val questionItems = questions.orEmpty()
    val filtered = remember(questionItems, query) { filterInterviewQuestions(questionItems, query) }

    if (!questionsLoaded) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("پیوست ح — سؤال‌های مصاحبه با پاسخ‌های کوتاه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("روش مطالعه: اول سؤال را ببین، خودت جواب بده، سپس پاسخ را بخوان. اگر جوابت را نگفتی، یعنی هنوز آماده نیستی.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("جست‌وجو در سؤال، پاسخ، فصل و موضوع") }, singleLine = true
            )
            Text("نمایش ${filtered.size} از ${questionItems.size} سؤال", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        when {
            questions == null -> Text("بانک سؤال بارگذاری نشد.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
            filtered.isEmpty() -> Text("سؤالی پیدا نشد.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("آموزش برای مبتدی وقتی تصویر نداریم، از برق و چراغ لینک شروع کن؛ سپس کابل و PoE را با ابزار مناسب بسنج، IP و دسترسی شبکه را بررسی کن و بعد سراغ سرویس تصویر، تنظیمات و NVR برو. هر مرحله باید با نتیجه آزمون تأیید شود، نه با تعویض حدسی قطعه.", style = MaterialTheme.typography.bodyMedium)
                    Text("راهنمای پاسخ به پرسش‌های حوزه نهم: در پاسخ فنی، فقط تعریف اصطلاح کافی نیست؛ معماری، فرض‌ها، آزمون میدانی، نتیجه قابل ثبت، محدودیت مدل/اپراتور و اقدام امن بعدی را نیز بیان کن. پاسخ‌هایی که IP عمومی، باند، پورت یا سازگاری یکسان را برای همه مدل‌ها فرض می‌کنند، نیازمند اصلاح‌اند.", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { nav.navigate("appendix/apI") }) { Text("برای «چطور بگویم؟» و الگوی ۹مرحله‌ای عیب‌یابی: پیوست ط") }
                }
                itemsIndexed(filtered, key = { _, item -> item.id }) { index, item ->
                    if (index == 0 || filtered[index - 1].chapter != item.chapter) {
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                            Text(item.chapter, modifier = Modifier.fillMaxWidth().padding(12.dp), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("${index + 1}. ${item.question}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                revealed = if (item.id in revealed) revealed - item.id else revealed + item.id
                            }) { Text(if (item.id in revealed) "پنهان‌کردن پاسخ" else "نمایش پاسخ") }
                            if (item.id in revealed) Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                                Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("پاسخ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    Text(item.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                }
                            }
                            if (item.topicId in topicIds) {
                                TextButton(onClick = { nav.navigate("topic/${item.topicId}") }, contentPadding = PaddingValues(0.dp)) {
                                    Text("موضوع مرتبط: ${item.topicLabel}")
                                }
                            } else {
                                Text("موضوع مرتبط: ${item.topicLabel} · مقصد هنوز در Native موجود نیست", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
