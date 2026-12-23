package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.content.*
import java.util.Locale

@Composable
fun AppendixEScreen(nav: NavHostController) {
    val context = LocalContext.current
    var loadedContent by remember(context) { mutableStateOf<AppendixEContent?>(null) }
    var contentLoaded by remember(context) { mutableStateOf(false) }
    LaunchedEffect(context) {
        loadedContent = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            PackagedAppendixLoader.loadFirstValid(
                "appendix-e-native",
                context.assets::open
            ) { json -> AppendixEReader.read(json) }
        }
        contentLoaded = true
    }
    val content = loadedContent
    var technology by rememberSaveable { mutableStateOf("all") }
    var category by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }
    val cards = remember(content, technology, category, query) {
        filterAppendixEChallenges(content?.challenges.orEmpty(), technology, category, query)
    }
    var current by rememberSaveable(content) { mutableStateOf(content?.defaultCurrentA?.toString() ?: "0.5") }
    var length by rememberSaveable(content) { mutableStateOf(content?.defaultLengthM?.toString() ?: "50") }
    var section by rememberSaveable(content) { mutableStateOf(content?.defaultSectionMm2?.toString() ?: "0.5") }
    var supply by rememberSaveable(content) { mutableStateOf(content?.defaultSupplyV?.toString() ?: "12") }
    val result = remember(current, length, section, supply, content) {
        val i = current.toDoubleOrNull(); val l = length.toDoubleOrNull()
        val s = section.toDoubleOrNull(); val v = supply.toDoubleOrNull()
        if (i != null && l != null && s != null && v != null)
            calculateDcVoltageDrop(i, l, s, v, content?.resistivity ?: 0.0175) else null
    }

    if (!contentLoaded) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (content == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("بستهٔ محتوای ضمیمه ه بارگذاری نشد.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("appendix-e-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("پیوست ه", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(content.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(content.introduction, style = MaterialTheme.typography.bodyMedium)
            if (content.references.isNotEmpty()) {
                Text("ارجاع‌های مرتبط در متن منبع", fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    content.references.forEach { reference ->
                        AssistChip(onClick = { nav.navigate("topic/${reference.href.removePrefix("#")}") }, label = { Text(reference.label) })
                    }
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ماشین‌حساب افت ولتاژ DC (کابل مس)", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ENumberField("جریان (A)", current, { current = it }, Modifier.weight(1f))
                        ENumberField("طول یک‌طرفه (m)", length, { length = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ENumberField("مقطع هر هادی (mm²)", section, { section = it }, Modifier.weight(1f))
                        ENumberField("ولتاژ منبع (V)", supply, { supply = it }, Modifier.weight(1f))
                    }
                    if (result == null) {
                        Text("مقادیر معتبر وارد کن؛ مقطع و ولتاژ منبع باید بزرگ‌تر از صفر باشند.", color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("افت ولتاژ ≈ ${String.format(Locale.US, "%.2f", result.dropV)} ولت")
                        Text("افت ≈ ${String.format(Locale.US, "%.1f", result.percent)}٪")
                        Text("ولتاژ دوربین ≈ ${String.format(Locale.US, "%.2f", result.cameraVoltageV)} ولت", fontWeight = FontWeight.Bold)
                    }
                    Text("محاسبه با مقاومت مس خالص ۰٫۰۱۷۵ و مسیر رفت‌وبرگشت انجام می‌شود. کابل CCA مقاومت بیشتری دارد. حد مجاز را از دیتاشیت بگیر و در خود دوربین با IR روشن اندازه بگیر.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("اشتباه رایج ← کار درست (پروژهٔ آنالوگ)", fontWeight = FontWeight.Bold)
                    content.commonMistakes.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        item {
            Text("فناوری", fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                content.technologyFilters.forEach { f ->
                    FilterChip(selected = technology == f.key, onClick = { technology = f.key }, label = { Text(f.label) })
                }
            }
        }
        item {
            Text("دسته‌بندی چالش‌ها", fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                content.categories.chunked(3).forEach { group ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        group.forEach { f ->
                            FilterChip(
                                modifier = Modifier.weight(1f),
                                selected = category == f.key,
                                onClick = { category = f.key },
                                label = { Text(f.label.substringBefore(" ("), maxLines = 1) }
                            )
                        }
                    }
                }
                FilterChip(selected = category == "all", onClick = { category = "all" }, label = { Text("همهٔ مراحل") })
            }
        }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().testTag("appendix-e-search"),
                label = { Text("جستجو در عنوان، علت و راه‌حل") }, singleLine = true
            )
            Text("نمایش ${cards.size} از ${content.challenges.size} چالش", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(cards, key = { it.id }) { card ->
            AppendixEChallengeCard(card)
        }
        item(key = "lesson-nav") { LessonNavigationBar("apE", nav) }
        if (cards.isEmpty()) item { Text("چالشی با این فیلترها پیدا نشد.") }
    }
}

@Composable
private fun ENumberField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true
    )
}

@Composable
private fun AppendixEChallengeCard(card: AppendixEChallenge) {
    var expanded by rememberSaveable(card.id) { mutableStateOf(false) }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(card.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(
                "${card.order} · " + when (card.technology) { "an" -> "آنالوگ"; "ip" -> "IP"; else -> "هر دو" },
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary
            )
            Text(card.cause, style = MaterialTheme.typography.bodyMedium)
            if (expanded) {
                Text("راه‌حل گام‌به‌گام", fontWeight = FontWeight.Bold)
                card.steps.forEachIndexed { index, step -> Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium) }
                Text(card.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "بستن راه‌حل" else "مشاهدهٔ راه‌حل") }
        }
    }
}
