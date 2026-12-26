package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import ir.cctvacademy.nativeapp.data.*
import ir.cctvacademy.nativeapp.domain.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyApp(repo: AcademyRepository, settings: SettingsRepository, dark: Boolean) {
    val context = LocalContext.current
    var loadAttempt by remember { mutableIntStateOf(0) }
    var contentReady by remember { mutableStateOf(ir.cctvacademy.nativeapp.content.NativeContentRepository.cachedOrNull() != null) }
    var loadFinished by remember { mutableStateOf(contentReady) }
    LaunchedEffect(context, loadAttempt) {
        if (!contentReady) {
            loadFinished = false
            contentReady = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context) != null
            loadFinished = true
        }
    }
    if (!contentReady) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (!loadFinished) CircularProgressIndicator()
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("بارگذاری محتوای آموزشی ناموفق بود.")
                Text(ir.cctvacademy.nativeapp.content.NativeContentRepository.failedAssets.joinToString("\n"), style = MaterialTheme.typography.bodySmall)
                Button(onClick = { loadFinished = false; loadAttempt++ }) { Text("تلاش مجدد") }
            }
        }
        return
    }
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val rootTag = if (LocalLayoutDirection.current == LayoutDirection.Rtl) "academy-root-rtl" else "academy-root-ltr"

    val prefs = remember(context) { context.getSharedPreferences("academy_ui", android.content.Context.MODE_PRIVATE) }
    var uiVersion by remember { mutableIntStateOf(0) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> uiVersion++ }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val fontScale = prefs.getFloat("font_scale", 1f)
    val density = androidx.compose.ui.platform.LocalDensity.current
    CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * fontScale)) {
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        Scaffold(
            modifier = Modifier.testTag(rootTag),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                                Text("آکادمی CCTV", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("آموزش نظارت تصویری و امنیت", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    actions = {
                        if (ir.cctvacademy.nativeapp.content.NativeContentRepository.failedAssets.isNotEmpty()) { TextButton(onClick = { (context as? android.app.Activity)?.recreate() }) { Text("محتوای ناقص؛ تلاش مجدد") } }
                        TextButton(onClick = { nav.navigate("search") { launchSingleTop = true } }) { Text("جست‌وجو") }
                        IconButton(onClick = { scope.launch { settings.setDarkMode(!dark) } }) {
                            Icon(Icons.Default.SettingsBrightness, contentDescription = "تغییر پوسته")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home" || currentRoute.startsWith("chapter/") || currentRoute.startsWith("topic/") || currentRoute.startsWith("appendix/"),
                        onClick = { nav.navigate("home") { popUpTo("home") { inclusive = true }; launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("خانه") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "learning",
                        onClick = { nav.navigate("learning") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                        label = { Text("آموزش") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "practice" || currentRoute.startsWith("practice/"),
                        onClick = { nav.navigate("practice") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Book, contentDescription = null) },
                        label = { Text("تمرین") }
                    )
                    NavigationBarItem(
                        modifier = Modifier.testTag("nav-labs"),
                        selected = currentRoute == "labs",
                        onClick = { nav.navigate("labs") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Science, contentDescription = null) },
                        label = { Text("آزمایشگاه") }
                    )
                    NavigationBarItem(
                        selected = currentRoute in listOf("more", "bookmarks", "history", "settings"),
                        onClick = { nav.navigate("more") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Description, contentDescription = null) },
                        label = { Text("بیشتر") }
                    )
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding).imePadding()) {
                composable("home") { HomeScreen(nav, repo) }
                composable("learning") { AcademyLibrary(nav, "learning", repo) }
                composable("more") { AcademyLibrary(nav, "more", repo) }
                composable("bookmarks") { AcademyLibrary(nav, "bookmarks", repo) }
                composable("history") { AcademyLibrary(nav, "history", repo) }
                composable("settings") { AcademyLibrary(nav, "settings", repo) }
                composable("search") { AcademySearchScreen(nav) }
                composable("practice") { PracticeScreen(repo, onOpenTopic = { id -> nav.navigate("topic/" + android.net.Uri.encode(id)) }) }
                composable("practice/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    PracticeScreen(repo, it.arguments?.getString("id"), onOpenTopic = { id -> nav.navigate("topic/" + android.net.Uri.encode(id)) })
                }
                composable("labs") { LabsScreen() }
                composable("chapter/{number}", arguments = listOf(navArgument("number") { type = NavType.IntType })) {
                    ChapterScreen(it.arguments?.getInt("number") ?: 1, nav, repo)
                }
                composable("topic/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    val topicId = it.arguments?.getString("id") ?: "t109"
                    WithLessonNavigation(topicId, nav) { TopicScreen(topicId, nav, repo) }
                }
                composable("appendix/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    val appendixId = it.arguments?.getString("id") ?: "apA"
                    WithLessonNavigation(appendixId, nav) {
                        when (appendixId) {
                            "apH" -> InterviewQuestionsScreen(nav)
                            "apE" -> AppendixEScreen(nav)
                            else -> AppendixScreen(appendixId, nav)
                        }
                    }
                }
            }
        }
    }
    }
}

/** Keeps the previous / index / next keys visible below every lesson and appendix. */
@Composable
private fun WithLessonNavigation(id: String, nav: androidx.navigation.NavHostController, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LessonNavigationBar(id, nav)
    }
}

@Composable
private fun HomeScreen(nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    val context = LocalContext.current
    var contentBundle by remember(context) { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    LaunchedEffect(context) {
        contentBundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
    }
    val sourceChapters = contentBundle?.chapterGroups
        ?.filter { it.kind == ir.cctvacademy.nativeapp.content.GroupKind.CHAPTER }
        ?.sortedBy { it.displayOrder }
        .orEmpty()
    val sourceTopics = contentBundle?.topics.orEmpty()
    val availableChapterNumbers = sourceChapters.map { it.displayOrder }.toSet()
    val chapterRows = SeedData.chapters.map { chapter ->
        val sourceGroup = sourceChapters.firstOrNull { it.displayOrder == chapter.number }
        Triple(chapter.number, sourceGroup?.title ?: chapter.title, sourceGroup?.topicIds.orEmpty())
    }
    var visitedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var recentTopicId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(contentBundle) {
        val allTopicIds = (sourceTopics.map { it.id } + SeedData.topics.filter { it.chapter !in availableChapterNumbers }.map { it.id }).distinct()
        visitedIds = repo.visitedTopicIds(allTopicIds)
        recentTopicId = repo.latestVisitedTopic()?.topicId?.takeIf { id -> allTopicIds.contains(id) }
    }
    val totalSampleTopics = sourceTopics.size + SeedData.topics.count { it.chapter !in availableChapterNumbers }
    val progress = if (totalSampleTopics == 0) 0f else visitedIds.size.toFloat() / totalSampleTopics

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("home-list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("CCTV  /  NETWORK  /  SECURITY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("دانش فنی، از نصب تا عیب‌یابی", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "مرجع یادگیری سامانه‌های نظارت تصویری و زیرساخت امنیت فیزیکی",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (recentTopicId == null) "مسیر یادگیری را آغاز کن" else "به مطالعه ادامه بده", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f), style = MaterialTheme.typography.labelLarge)
                            Text(
                                recentTopicId?.let { id -> sourceTopics.firstOrNull { it.id == id }?.title ?: SeedData.topics.firstOrNull { it.id == id }?.title } ?: "از مبانی شبکه و CCTV شروع کن",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                    }
                    Text(
                        "موضوعات بازدیدشده  ·  ${visitedIds.size} از ${totalSampleTopics}",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.20f)
                    )
                    Button(
                        onClick = { nav.navigate("topic/" + (recentTopicId ?: SeedData.topics.firstOrNull()?.id ?: "t109")) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(if (recentTopicId == null) "شروع مطالعه" else "ادامه مطالعه")
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    }
                }
            }
        }
        item { DashboardShortcuts(nav) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AcademyMetric(
                    modifier = Modifier.weight(1f),
                    value = chapterRows.size.toString(),
                    label = "فصل آموزشی",
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) }
                )
                AcademyMetric(
                    modifier = Modifier.weight(1f),
                    value = totalSampleTopics.toString(),
                    label = "موضوع آموزشی",
                    icon = { Icon(Icons.Default.Article, contentDescription = null) }
                )
                AcademyMetric(
                    modifier = Modifier.weight(1f),
                    value = visitedIds.size.toString(),
                    label = "بازدیدشده",
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) }
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("مسیرهای اصلی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("تمرین دانش و کار با ابزارهای شبکه", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AcademyQuickAction(
                    modifier = Modifier.weight(1f),
                    title = "تمرین‌ها",
                    subtitle = "۵ نوع تمرین",
                    icon = { Icon(Icons.Default.FactCheck, contentDescription = null) },
                    onClick = { nav.navigate("practice") }
                )
                AcademyQuickAction(
                    modifier = Modifier.weight(1f),
                    title = "آزمایشگاه",
                    subtitle = "۳ شبیه‌ساز",
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null) },
                    onClick = { nav.navigate("labs") }
                )
            }
        }
        item {
            Text("فصل‌ها · ${chapterRows.size} فصل", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(chapterRows, key = { it.first }) { chapter ->
            val chapterNumber = chapter.first
            val chapterTitle = chapter.second
            val chapterTopics = if (chapter.third.isNotEmpty()) chapter.third.mapNotNull { id -> sourceTopics.firstOrNull { it.id == id }?.id } else SeedData.topics.filter { it.chapter == chapterNumber }.map { it.id }
            val completed = chapterTopics.count { it in visitedIds }
            val chapterProgress = if (chapterTopics.isEmpty()) 0f else completed.toFloat() / chapterTopics.size
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { nav.navigate("chapter/" + chapterNumber) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(30.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(chapterNumber.toString().padStart(2, '0'), color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(9.dp))
                        Text(chapterTitle, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (chapterTopics.isEmpty()) "فهرست موضوعات هنوز در نمونه Native موجود نیست" else "$completed از ${chapterTopics.size} موضوع موجود بازدید شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        if (chapterTopics.isNotEmpty()) Text("${(chapterProgress * 100).toInt()}٪", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    if (chapterTopics.isNotEmpty()) {
                        LinearProgressIndicator(
                            progress = { chapterProgress },
                            modifier = Modifier.fillMaxWidth().height(3.dp),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Text("پیوست‌های مرجع", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
        items(SeedData.appendices, key = { it.id }) { appendix ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { nav.navigate("appendix/" + appendix.id) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("${appendixDisplayLabel(appendix.id)} — ${appendix.title}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ChapterScreen(number: Int, nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    val context = LocalContext.current
    var bundle by remember(context) { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    LaunchedEffect(context) {
        bundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
    }
    val fixtureGroup = bundle?.chapterGroups?.firstOrNull {
        it.displayOrder == number && it.kind == ir.cctvacademy.nativeapp.content.GroupKind.CHAPTER
    }
    val fixtureTopics = fixtureGroup?.topicIds.orEmpty().mapNotNull { id ->
        bundle?.topics?.firstOrNull { it.id == id }
    }.sortedBy { it.displayOrder }.map { topic ->
        Triple(topic.id, topic.learningNumber?.toString() ?: topic.displayLabel.takeUnless { it.isBlank() || it.matches(Regex("[A-Za-z]+[-_]?[0-9]+")) } ?: "—", topic.title)
    }
    // A present source group is authoritative, including an intentionally empty topic list.
    val topics = if (fixtureGroup != null) fixtureTopics else {
        SeedData.topics.filter { it.chapter == number }.sortedBy { it.learningNumber }.map {
            Triple(it.id, it.learningNumber.toString(), it.title)
        }
    }
    val chapterTitle = fixtureGroup?.title ?: SeedData.chapters.firstOrNull { it.number == number }?.title ?: "فصل $number"
    var visitedIds by remember(number) { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(number, topics) {
        visitedIds = repo.visitedTopicIds(topics.map { it.first })
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("آکادمی  /  فصل‌ها", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(chapterTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                if (topics.isEmpty()) "این فصل در فهرست مرجع وجود دارد؛ فعلاً موضوعی برای نمایش در برنامه ندارد."
                else "${visitedIds.size} از ${topics.size} موضوع بازدید شده",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 7.dp)
            )
        }
        if (topics.isNotEmpty()) {
            item {
                LinearProgressIndicator(
                    progress = { visitedIds.size.toFloat() / topics.size },
                    modifier = Modifier.fillMaxWidth().height(5.dp),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
        if (topics.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "عنوان فصل از HTML مرجع استخراج شده است. محتوای این فصل هنوز در برنامه در دسترس نیست.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        items(topics, key = { it.first }) { topic ->
            val isVisited = topic.first in visitedIds
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { nav.navigate("topic/" + topic.first) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isVisited) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isVisited) Icon(Icons.Default.Check, contentDescription = "بازدید شده", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            else Text(topic.second, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("موضوع ${topic.second}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(topic.third, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(if (isVisited) "بازدید شده" else "برای مطالعه باز کن", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Appendices packaged as independent assets (`<base>.json.gz` in the repository), keyed by source HTML id. */
private val packagedAppendixAssets = mapOf(
    "apA" to "appendix-a-native",
    "apB" to "appendix-b-native",
    "apC" to "appendix-c-native",
    "apD" to "appendix-d-native",
    "apF" to "appendix-f-native",
    "apG" to "appendix-g-native",
    "apI" to "appendix-i-native",
)

private fun appendixDisplayLabel(id: String): String {
    val labels = mapOf("apA" to "پیوست الف", "apB" to "پیوست ب", "apC" to "پیوست ج", "apD" to "پیوست د", "apE" to "پیوست ه", "apF" to "پیوست و", "apG" to "پیوست ز", "apH" to "پیوست ح", "apI" to "پیوست ط")
    return labels[id] ?: "پیوست"
}

private fun appendixPlainText(blocks: List<ir.cctvacademy.nativeapp.content.ContentBlock>): String =
    blocks.joinToString("\n\n") { block ->
        when (block) {
            is ir.cctvacademy.nativeapp.content.HeadingBlock -> block.text
            is ir.cctvacademy.nativeapp.content.ParagraphBlock -> block.text
            is ir.cctvacademy.nativeapp.content.TextFragmentBlock -> block.text
            is ir.cctvacademy.nativeapp.content.ChecklistBlock -> "☐ " + block.text
            is ir.cctvacademy.nativeapp.content.TableBlock -> block.rows.joinToString("\n") { row -> row.joinToString(" | ") { it.text } }
            is ir.cctvacademy.nativeapp.content.CalloutBlock -> listOfNotNull(block.label, block.text, appendixPlainText(block.children)).filter { it.isNotBlank() }.joinToString("\n")
            is ir.cctvacademy.nativeapp.content.ContainerBlock -> listOf(block.text, appendixPlainText(block.children)).filter { it.isNotBlank() }.joinToString("\n")
            is ir.cctvacademy.nativeapp.content.ListBlock -> block.items.joinToString("\n")
            is ir.cctvacademy.nativeapp.content.RichTextBlock -> block.segments.joinToString("") { it.text }
            is ir.cctvacademy.nativeapp.content.CodeBlock -> block.code
            is ir.cctvacademy.nativeapp.content.InlineCodeBlock -> block.code
            is ir.cctvacademy.nativeapp.content.FormulaBlock -> block.expression
            is ir.cctvacademy.nativeapp.content.SourceMetadataBlock -> block.text
            is ir.cctvacademy.nativeapp.content.UnknownHtmlBlock -> block.text
            else -> ""
        }
    }

@Composable
private fun AppendixScreen(id: String, nav: androidx.navigation.NavHostController) {
    val context = LocalContext.current
    var bundle by remember(context) { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    LaunchedEffect(context) { bundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context) }
    val currentBundle = bundle
    var appendix by remember(currentBundle, id) { mutableStateOf<ir.cctvacademy.nativeapp.content.AcademyAppendix?>(null) }
    LaunchedEffect(currentBundle, id, context) {
        appendix = currentBundle?.appendices?.firstOrNull { it.sourceHtmlId == id }
            ?: if (currentBundle == null) null else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                packagedAppendixAssets[id]?.let { base ->
                    ir.cctvacademy.nativeapp.content.PackagedAppendixLoader.load(base) { name -> context.assets.open(name) }
                }
            }
    }
    val currentAppendix = appendix
    var query by rememberSaveable(id) { mutableStateOf("") }
    var selectedCategory by rememberSaveable(id) { mutableStateOf<String?>(null) }
    val filteredPorts = remember(currentAppendix?.ports, query, selectedCategory) {
        ir.cctvacademy.nativeapp.content.filterAcademyPorts(currentAppendix?.ports.orEmpty(), query, selectedCategory)
    }
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val checklistStates = rememberSaveable(id, saver = ChecklistStatesSaver) { mutableStateMapOf<String, Boolean>() }
    val printFormCard = remember(context, checklistStates) {
        { card: ir.cctvacademy.nativeapp.content.ContainerBlock, counts: Map<String, Int> ->
            if (!FormCardPrinter.print(context, card, checklistStates.toMap(), counts)) {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, ir.cctvacademy.nativeapp.content.FormCardPrintHtml.title(card))
                    putExtra(android.content.Intent.EXTRA_TEXT, appendixPlainText(listOf(card)))
                }
                context.startActivity(android.content.Intent.createChooser(intent, "اشتراک‌گذاری / چاپ فرم"))
            }
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "appendix-title") {
            Text("${appendixDisplayLabel(id)} — ${currentAppendix?.title ?: SeedData.appendices.firstOrNull { it.id == id }?.title ?: id}",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item(key = "appendix-source-id") {
            Text("شناسه مرجع HTML: $id", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (currentAppendix != null) {
            item(key = "appendix-share") {
                TextButton(onClick = {
                    val text = currentAppendix.title + "\n\n" + appendixPlainText(currentAppendix.blocks)
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, currentAppendix.title)
                        putExtra(android.content.Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(android.content.Intent.createChooser(intent, "اشتراک‌گذاری / چاپ پیوست"))
                }) { Text("اشتراک‌گذاری یا چاپ") }
            }
            val insertAt = currentAppendix.glossaryInsertIndex.coerceIn(0, currentAppendix.blocks.size)
            val firstBlocks = if (currentAppendix.glossary.isNotEmpty()) currentAppendix.blocks.take(insertAt) else currentAppendix.blocks
            val remainingBlocks = if (currentAppendix.glossary.isNotEmpty()) currentAppendix.blocks.drop(insertAt) else emptyList()
            items(items = firstBlocks.filterNot { it is ir.cctvacademy.nativeapp.content.OmittedBlock }, key = { "block-${it.id}" }) { block ->
                CompositionLocalProvider(
                    ir.cctvacademy.nativeapp.content.LocalChecklistStates provides checklistStates,
                    ir.cctvacademy.nativeapp.content.LocalFormCardPrinter provides printFormCard
                ) { ir.cctvacademy.nativeapp.content.NativeContentBlock(block) }
            }
            if (currentAppendix.glossary.isNotEmpty()) {
                item(key = "appendix-glossary") {
                    GlossarySection(currentAppendix.glossary, currentAppendix.glossaryCategories)
                }
                items(items = remainingBlocks.filterNot { it is ir.cctvacademy.nativeapp.content.OmittedBlock }, key = { "block-${it.id}" }) { block ->
                    CompositionLocalProvider(
                        ir.cctvacademy.nativeapp.content.LocalChecklistStates provides checklistStates,
                        ir.cctvacademy.nativeapp.content.LocalFormCardPrinter provides printFormCard
                    ) { ir.cctvacademy.nativeapp.content.NativeContentBlock(block) }
                }
            }
            if (currentAppendix.ports.isNotEmpty()) {
                item(key = "appendix-ports-divider") { HorizontalDivider() }
                item(key = "appendix-ports-title") {
                    Text("فهرست پورت‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                item(key = "appendix-ports-search") {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("جست‌وجو در پورت، سرویس، کاربرد، پروتکل و ریسک") }, singleLine = true
                    )
                }
                item(key = "appendix-ports-categories") {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selectedCategory == null, { selectedCategory = null }, label = { Text("همه") })
                        currentAppendix.portCategories.forEach { (key, label) ->
                            FilterChip(selectedCategory == key, { selectedCategory = if (selectedCategory == key) null else key },
                                label = { Text(label) })
                        }
                    }
                }
                item(key = "appendix-ports-count") {
                    Text("نمایش ${filteredPorts.size} از ${currentAppendix.ports.size} پورت",
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (filteredPorts.isEmpty()) {
                    item(key = "appendix-ports-empty") {
                        Text("نتیجه‌ای پیدا نشد.", modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(items = filteredPorts, key = { "port-${it.port}-${it.protocol}" }) { port ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(port.service, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(port.port, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("پروتکل: ${port.protocol}  •  ${currentAppendix.portCategories[port.category] ?: port.category}",
                                    style = MaterialTheme.typography.labelMedium)
                                Text(port.description, style = MaterialTheme.typography.bodyMedium)
                                Text("ریسک امنیتی: ${port.risk}", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            items(items = currentAppendix.references) { reference ->
                when (reference.kind) {
                    "internal" -> {
                        val targetAvailable = reference.targetExists && reference.targetId != null &&
                            (bundle?.topics?.any { it.id == reference.targetId } == true ||
                                SeedData.topics.any { it.id == reference.targetId })
                        if (targetAvailable) {
                            TextButton(onClick = { nav.navigate("topic/${reference.targetId}") }) { Text(reference.label) }
                        } else {
                            Text("${reference.label} — مقصد در نسخه Native هنوز منتقل نشده است.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    "external" -> TextButton(onClick = { runCatching { uriHandler.openUri(reference.href) } }) {
                        Text("مرجع رسمی: ${reference.label}")
                    }
                }
            }
        } else {
            item(key = "appendix-pending") {
                Text("محتوای این پیوست هنوز به Native منتقل نشده است؛ محتوای مرجع حفظ شده است.")
            }
        }
    }
}
@Composable
private fun TopicScreen(id: String, nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    LaunchedEffect(id) { repo.markVisited(id) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var contentBundle by remember(context) { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    LaunchedEffect(context) {
        contentBundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
    }
    // Build lookup indexes once per loaded bundle, not on every Compose recomposition.
    val fixtureTopics = remember(contentBundle) { contentBundle?.topics?.associateBy { it.id }.orEmpty() }
    val fixtureLabs = remember(contentBundle) { contentBundle?.labs?.associateBy { it.source.sourceRef }.orEmpty() }
    val fixtureQuizzes = remember(contentBundle) { contentBundle?.quizzes?.associateBy { it.id }.orEmpty() }
    val fixtureTopic = fixtureTopics[id]
    val quizResults = remember(id) { mutableStateMapOf<String, Boolean>() }
    var quizResultsLoaded by remember(id) { mutableStateOf(false) }
    LaunchedEffect(id, contentBundle) {
        quizResults.clear()
        val quizIds = contentBundle?.quizzes?.filter { it.topicId == id }?.map { it.id }.orEmpty()
        repo.quizAnswers(quizIds).forEach { (quizId, answer) ->
            quizResults[quizId] = answer.correct
        }
        quizResultsLoaded = true
    }
    val topic = SeedData.topics.firstOrNull { it.id == id }
    val chapter = topic?.let { item -> SeedData.chapters.firstOrNull { it.number == item.chapter } }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val bookmarkPrefs = LocalContext.current.getSharedPreferences("academy_ui", android.content.Context.MODE_PRIVATE)
            var bookmarked by remember(id) { mutableStateOf(id in bookmarkPrefs.getStringSet("bookmarks", emptySet()).orEmpty()) }
            TextButton(onClick = {
                val ids = bookmarkPrefs.getStringSet("bookmarks", emptySet()).orEmpty().toMutableSet()
                if (bookmarked) ids.remove(id) else ids.add(id)
                bookmarkPrefs.edit().putStringSet("bookmarks", ids).apply()
                bookmarked = !bookmarked
            }) { Text(if (bookmarked) "حذف نشان" else "نشان‌گذاری") }
            Text(
                "آکادمی  /  ${chapter?.title?.substringBefore("—")?.trim() ?: "مطالعه"}  /  موضوع",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                topic?.title ?: fixtureTopic?.title ?: when (id) {
                    "t109" -> "انواع بدنه: Dome، Bullet، Turret، Box"
                    "t381" -> "CIDR و ساب‌نت‌بندی"
                    "t14" -> "Ping"
                    "t15" -> "عیب‌یابی Ping و NVR"
                    "t383" -> "سوئیچ و جدول MAC"
                    "t382" -> "Router و مسیریابی"
                    else -> "موضوع $id"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                Text("بازدید از این موضوع ثبت می‌شود؛ به معنی اتمام مطالعه نیست.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (fixtureTopic != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(14.dp).testTag("topic-content-list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        fixtureTopic.blocks,
                        key = { it.id }
                    ) { block ->
                        CompositionLocalProvider(
                            ir.cctvacademy.nativeapp.content.LocalPracticeNavigator provides { practiceId ->
                                nav.navigate("practice/${android.net.Uri.encode(practiceId)}")
                            }
                        ) {
                            ir.cctvacademy.nativeapp.content.NativeContentBlock(
                                block,
                                labs = fixtureLabs,
                                quizzes = fixtureQuizzes,
                                quizResults = quizResults,
                                quizResultsLoaded = quizResultsLoaded,
                                onQuizAnswered = { quiz, correct -> scope.launch {
                                    repo.recordQuizAnswer(quiz.id, quiz.topicId, correct)
                                    quizResults[quiz.id] = correct
                                } }
                            )
                        }
                    }
                }
            } else when (id) {
                "t381" -> SubnetTopicScreen(topic?.title)
                "t15" -> ChecklistTopicScreen()
                "t383" -> MacTopicScreen(topic?.title)
                else -> SimpleTopic("موضوع " + id, "این موضوع در فهرست نمونه موجود نیست.")
            }
        }
    }
}

@Composable
private fun SimpleTopic(
    title: String,
    body: String,
    pageTitle: String? = null,
) {
    AcademyArticleColumn {
        AcademyArticleHeading(title, pageTitle)
        AcademyArticleBody(body)
    }
}


@Composable
private fun Topic109Screen(repo: AcademyRepository, pageTitle: String?) {
    val scope = rememberCoroutineScope()
    var quizChoice by remember { mutableIntStateOf(-1) }
    var quizDone by remember { mutableStateOf(false) }
    val articleText = remember(pageTitle) {
        val normalizedTitle = pageTitle?.trim()?.replace(Regex("\\s+"), " ")
        if (normalizedTitle.isNullOrEmpty()) SeedData.topic109FullText
        else SeedData.topic109FullText.lines()
            .filterNot { it.trim().replace(Regex("\\s+"), " ") == normalizedTitle }
            .joinToString("\n")
    }
    AcademyArticleColumn {
        AcademyArticleBody(articleText)
        CameraBodyTable()
        BodyTypeLab()
        AcademyArticleSurface {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(SeedData.quizQuestion, fontWeight = FontWeight.Bold)
                SeedData.quizOptions.forEachIndexed { index, option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = quizChoice == index, onClick = { if (!quizDone) quizChoice = index }, enabled = !quizDone)
                        Text(option)
                    }
                }
                Button(onClick = {
                    if (!quizDone && quizChoice >= 0) {
                        quizDone = true
                        scope.launch { repo.recordQuiz("t109", quizChoice == 0) }
                    }
                }, enabled = !quizDone && quizChoice >= 0) { Text("ثبت پاسخ") }
                if (quizDone) {
                    Text(if (quizChoice == 0) "✓ پاسخ درست" else "✗ پاسخ نادرست", color = if (quizChoice == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Text(SeedData.quizWhy)
                }
            }
        }
    }
}

@Composable
private fun CameraBodyTable() {
    val rows = listOf(
        listOf("بدنه", "محل نصب", "مزیت"),
        listOf("Dome", "سقف داخل", "ظاهر زیبا، ضد تخریب"),
        listOf("Bullet", "دیوار بیرون", "IR قوی، دید مشخص"),
        listOf("Turret", "سقف/دیوار", "تنظیم آسان، IR خوب"),
        listOf("Box", "با لنز جدا", "انعطاف لنز")
    )
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        rows.forEachIndexed { i, row ->
            Row {
                row.forEach { cell ->
                    AcademyArticleTableCell(cell, isHeader = i == 0, width = 116.dp)
                }
            }
        }
    }
}

@Composable
private fun BodyTypeLab() {
    val labels = listOf("ورودی داخل ساختمان", "محوطه بیرونی با IR قوی", "صندوق فروشگاه")
    val expected = listOf("Dome", "Bullet", "Turret")
    val choices = listOf("—", "Dome", "Bullet", "Turret")
    val values = remember { mutableStateListOf("—", "—", "—") }
    var result by remember { mutableStateOf<String?>(null) }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("آزمایشگاه: برای هر نقطه کدام بدنه؟", fontWeight = FontWeight.Bold)
            labels.forEachIndexed { index, label ->
                var expanded by remember { mutableStateOf(false) }
                Text(label)
                Box {
                    OutlinedButton(onClick = { expanded = true }) { Text(values[index]) }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        choices.forEach { choice -> DropdownMenuItem(text = { Text(choice) }, onClick = { values[index] = choice; result = null; expanded = false }) }
                    }
                }
            }
            Button(onClick = {
                val correct = expected.indices.count { values[it] == expected[it] }
                result = if (correct == 3) """✓ همه درست
ورودی داخل: Dome · محوطه بیرونی: Bullet · صندوق: Turret"""
                else """$correct از ۳ درست
ورودی داخلی → Dome · محوطه بیرونی با IR → Bullet · صندوق/فروشگاه → Turret."""
            }) { Text("بررسی") }
            result?.let { Text(it) }
        }
    }
}

@Composable
private fun SubnetTopicScreen(pageTitle: String?) {
    AcademyArticleColumn {
        AcademyArticleHeading("CIDR و ساب‌نت‌بندی: محاسبه شبکه، Broadcast و تعداد میزبان", pageTitle)
        AcademyArticleBody("در پروژه‌های بزرگ، یک شبکهٔ /24 با ۲۵۴ آدرس کافی نیست یا لازم است دوربین‌ها، NVR و مدیریت در بخش‌های جدا باشند. هر زیرشبکه یک مرز اعتماد است که می‌توان برایش ACL نوشت. اگر ماسک را اشتباه بنویسی، دو دستگاه کنار هم همدیگر را «شبکهٔ دیگر» می‌بینند.")
        AcademyArticleBody("تعداد میزبان قابل‌استفاده = 2^(32−n) − 2 (آدرس شبکه و Broadcast کم می‌شوند). اندازه بلوک = 256 − mask.")
        SubnetReferenceTable()
        SubnetLabCard()
    }
}

@Composable
private fun SubnetReferenceTable() {
    val rows = listOf(
        listOf("CIDR", "ماسک", "میزبان قابل‌استفاده"),
        listOf("/16", "255.255.0.0", "۶۵٬۵۳۴"),
        listOf("/20", "255.255.240.0", "۴٬۰۹۴"),
        listOf("/22", "255.255.252.0", "۱٬۰۲۲"),
        listOf("/23", "255.255.254.0", "۵۱۰"),
        listOf("/24", "255.255.255.0", "۲۵۴"),
        listOf("/25", "255.255.255.128", "۱۲۶"),
        listOf("/26", "255.255.255.192", "۶۲"),
        listOf("/27", "255.255.255.224", "۳۰"),
        listOf("/28", "255.255.255.240", "۱۴"),
        listOf("/29", "255.255.255.248", "۶"),
        listOf("/30", "255.255.255.252", "۲")
    )
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        rows.forEachIndexed { i, row -> Row { row.forEach { cell ->
            AcademyArticleTableCell(cell, isHeader = i == 0, width = 124.dp)
        } } }
    }
}

@Composable
private fun SubnetLabCard() {
    var ip by rememberSaveable { mutableStateOf("192.168.10.77") }
    var prefix by rememberSaveable { mutableStateOf("26") }
    var result by rememberSaveable { mutableStateOf(calculateSubnet(ip, 26)) }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("آزمایشگاه: ماشین‌حساب ساب‌نت", fontWeight = FontWeight.Bold)
            Text("آدرس IPv4 و طول پیشوند را وارد کن.")
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { OutlinedTextField(ip, { ip = it }, label = { Text("IP Address") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()) }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix (۰ تا ۳۲)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
            Button(onClick = { result = calculateSubnet(ip, prefix.trim().substringBefore(".").toIntOrNull() ?: -1) }) { Text("محاسبه") }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                result?.let {
                    val lines = buildList {
                        add("Mask: " + it.mask)
                        add("Network: " + it.network)
                        add("Broadcast: " + it.broadcast)
                        if (it.firstHost != null) add("Range: " + it.firstHost + " - " + it.lastHost)
                        add("Usable hosts: " + it.usableHosts)
                    }
                    Text(lines.joinToString(System.lineSeparator()),
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(10.dp))
                } ?: Text("Invalid IP or prefix", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun PingTopicScreen() {
    AcademyArticleColumn {
        AcademyArticleHeading("آزمایشگاه: شبیه‌سازی Ping و تشخیص علت خطا")
        AcademyArticleBody("Ping از ICMP استفاده می‌کند. پاسخ‌ندادن همیشه به معنی خرابی دستگاه نیست؛ ممکن است ICMP در Firewall مسدود شده باشد. پاسخ موفق نیز فقط دسترسی IP را نشان می‌دهد و سلامت RTSP، HTTP یا ضبط NVR را ثابت نمی‌کند.")
        PingSimulatorCard()
    }
}

@Composable
private fun PingSimulatorCard() {
    var ip by rememberSaveable { mutableStateOf("192.168.1.50") }
    var condition by rememberSaveable { mutableStateOf(PingCondition.OK) }
    var result by rememberSaveable { mutableStateOf<PingResult?>(null) }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("IP مقصد", fontWeight = FontWeight.SemiBold)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { OutlinedTextField(ip, { ip = it }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)) }
            Text("شرایط شبکه")
            val labels = listOf("همه چیز سالم", "ICMP در فایروال مسدود", "VLAN اشتباه", "دستگاه خاموش است")
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }) { Text(labels[condition.ordinal]) }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    PingCondition.values().forEachIndexed { index, value -> DropdownMenuItem(text = { Text(labels[index]) }, onClick = { condition = value; expanded = false }) }
                }
            }
            Button(onClick = { result = simulatePing(ip, condition) }) { Text("شبیه‌سازی Ping") }
            result?.let { AcademyArticleSurface(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.padding(10.dp)) { Text(it.headline, fontWeight = FontWeight.Bold); Text(it.detail) }
            } }
        }
    }
}

@Composable
private fun ChecklistTopicScreen() {
    AcademyArticleColumn {
        AcademyArticleHeading("عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست — ۱۲ مورد")
        AcademyArticleBody("Ping فقط نشان می‌دهد مسیر شبکه تا IP برقرار است؛ پورت، احراز هویت و تنظیمات Stream جداگانه بررسی می‌شوند.")
        AcademyArticleBody("موارد PDF: نام کاربری و رمز عبور، پورت سرویس، پروتکل ارتباطی، ONVIF، سازگاری دوربین و NVR، تنظیمات Stream، پهنای باند، Firewall، ACL، Firmware، تنظیمات Codec و وضعیت سرویس‌های دوربین.")
        PingChecklistCard()
    }
}

@Composable
private fun PingChecklistCard() {
    val checked = rememberSaveable(saver = BooleanStateListSaver) { mutableStateListOf<Boolean>().apply { repeat(pingChecklistItems.size) { add(false) } } }
    val count = checked.count { it }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp)) {
            Text("چک‌لیست تعاملی · " + pingChecklistItems.size + " مورد در JavaScript فعلی HTML", fontWeight = FontWeight.Bold)
            pingChecklistItems.forEachIndexed { index, item ->
                AcademyChecklistRow(
                    label = (index + 1).toString() + ". " + item,
                    checked = checked[index],
                    onCheckedChange = { checked[index] = it }
                )
            }
            Text(if (count == checked.size) "✓ چک‌لیست کامل" else "$count از " + checked.size + " بررسی شده", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MacTopicScreen(pageTitle: String?) {
    AcademyArticleColumn {
        AcademyArticleHeading("سوئیچ مدیریتی و غیرمدیریتی و جدول MAC", pageTitle)
        AcademyArticleBody("Switch در جدول MAC می‌نویسد هر آدرس MAC پشت کدام پورت است. با دیدن MAC مبدأ هر فریم، آن را به پورت ورودی نسبت می‌دهد؛ مقصد ناشناخته یا Broadcast به همه پورت‌ها (جز ورودی) Flood می‌شود.")
        MacSimulatorCard()
    }
}

@Composable
private fun MacSimulatorCard() {
    var source by rememberSaveable { mutableIntStateOf(1) }
    var destination by rememberSaveable { mutableIntStateOf(3) }
    var state by rememberSaveable { mutableStateOf(MacState()) }
    var message by rememberSaveable { mutableStateOf("آماده.") }
    val names = listOf("دوربین ۱ (پورت ۱)", "دوربین ۲ (پورت ۲)", "NVR (پورت ۳)", "لپ‌تاپ (پورت ۴)")
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("شبیه‌ساز جدول MAC", fontWeight = FontWeight.Bold)
            Text("مبدأ")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) { names.forEachIndexed { i, label -> FilterChip(selected = source == i+1, onClick = { source=i+1 }, label = { Text(label.take(8)) }) } }
            Text("مقصد")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) { names.forEachIndexed { i, label -> FilterChip(selected = destination == i+1, onClick = { destination=i+1 }, label = { Text(label.take(8)) }) } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { val step=sendMacFrame(state,source,destination); state=step.state; message=step.message }) { Text("ارسال فریم") }
                OutlinedButton(onClick = { state=MacState(); message="جدول پاک شد." }) { Text("پاک‌کردن جدول") }
            }
            Text(message, fontWeight = FontWeight.SemiBold)
            Text("جدول MAC:", fontWeight = FontWeight.Bold)
            if (state.learned.isEmpty()) Text("(خالی)") else state.learned.toSortedMap().forEach { (device, port) -> Text(names[device-1] + " ← پورت " + port) }
        }
    }
}

@Composable
private fun LabsScreen() {
    LazyColumn(Modifier.fillMaxSize().testTag("labs-list"), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("آزمایشگاه‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { SubnetLabCard() }
        item { PingSimulatorCard() }
        item { MacSimulatorCard() }
        item { PingChecklistCard() }
        item { Text("چک‌لیست فقط در حافظه صفحه نگهداری می‌شود؛ مطابق HTML، وضعیت آن در Room ذخیره نمی‌شود.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun PracticeScreen(repo: AcademyRepository, selectedPracticeId: String? = null, onOpenTopic: (String) -> Unit = {}) {
    val context = LocalContext.current
    var bundle by remember(context) { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    LaunchedEffect(context) {
        bundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
    }
    val practices = remember(bundle, selectedPracticeId) {
        val sourcePractices = bundle?.practices.orEmpty()
        val selected = selectedPracticeId?.let {
            ir.cctvacademy.nativeapp.content.resolvePracticeReference(it, sourcePractices)
        }
        val mapped = sourcePractices.filter { it.type != ir.cctvacademy.nativeapp.content.PracticeType.SPOT }.map { it.toPracticeItem() }
        if (selectedPracticeId == null) mapped else mapped.filter { it.id == selected?.id }
    }
    var typeFilter by rememberSaveable { mutableStateOf("all") }
    var statusFilter by rememberSaveable { mutableStateOf("all") }
    var progressById by remember { mutableStateOf<Map<String, PracticeProgress>>(emptyMap()) }
    var progressLoaded by remember { mutableStateOf(false) }
    var bankFilter by rememberSaveable { mutableIntStateOf(0) }
    var levelFilter by rememberSaveable { mutableIntStateOf(0) }
    var keepVisible by remember { mutableStateOf<Set<String>>(emptySet()) }
    var resetGeneration by rememberSaveable { mutableIntStateOf(0) }
    var confirmResetAll by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(practices) {
        if (practices.isNotEmpty()) {
            progressById = repo.practiceProgresses(practices.map { it.id })
        }
        progressLoaded = true
    }
    val filter = if (selectedPracticeId == null) PracticeFilter(bankFilter, levelFilter, typeFilter, statusFilter) else PracticeFilter()
    val answeredIds = progressById.filterValues { it.answered }.keys
    val visible = filterPractices(practices, filter, answeredIds, keepVisible)
    val banks = remember(practices) { practices.map { it.bankNumber }.filter { it > 0 }.distinct().sorted() }
    // Like the HTML source, clearing answers applies to the whole selected category.
    val resettable = practices.filter { (filter.bank == 0 || it.bankNumber == filter.bank) && it.id in answeredIds }.map { it.id }
    val graded = visible.mapNotNull { progressById[it.id]?.correct }
    val percent = if (graded.isEmpty()) 0 else Math.round(graded.count { it } * 100f / graded.size)
    if (confirmResetAll) AlertDialog(
        onDismissRequest = { confirmResetAll = false },
        title = { Text("پاسخ‌های این تمرین‌ها پاک شود؟") },
        text = { Text((if (filter.bank == 0) "همهٔ دسته‌ها" else "دستهٔ ${filter.bank}") + " · ${resettable.size} پاسخ. پیشرفت سایر بخش‌ها حفظ می‌شود.") },
        confirmButton = { TextButton(onClick = {
            confirmResetAll = false
            val ids = resettable
            scope.launch {
                repo.resetPractices(ids)
                progressById = progressById - ids.toSet()
                keepVisible = emptySet()
                resetGeneration++
            }
        }) { Text("تأیید") } },
        dismissButton = { TextButton(onClick = { confirmResetAll = false }) { Text("انصراف") } }
    )
    LazyColumn(Modifier.fillMaxSize().testTag("practice-list"), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(if (selectedPracticeId == null) "تمرین‌های آکادمی" else "تمرین مرتبط با درس", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${visible.size} از ${practices.size} تمرین · پاسخ‌داده‌شده: ${progressById.values.count { it.answered }}", style = MaterialTheme.typography.bodySmall)
            if (selectedPracticeId == null) {
                Text("درصد درست در فهرست فعلی: $percent٪", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    (listOf(0) + banks).forEach { bank ->
                        FilterChip(selected = bankFilter == bank, onClick = { bankFilter = bank; keepVisible = emptySet() }, label = { Text(if (bank == 0) "همه دسته‌ها" else "دستهٔ $bank") })
                    }
                }
                if (bankFilter != 0) {
                    bundle?.topics?.firstOrNull { it.sourceHtmlId == "t${363 + bankFilter}" }?.let { Text(it.title, style = MaterialTheme.typography.bodySmall) }
                }
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    listOf(0 to "همهٔ سطح‌ها", 1 to "مبتدی", 2 to "متوسط", 3 to "پیشرفته").forEach { (level, label) ->
                        FilterChip(selected = levelFilter == level, onClick = { levelFilter = level; keepVisible = emptySet() }, label = { Text(label) })
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("all" to "همه", "single" to "تک‌گزینه‌ای", "multi" to "چندگزینه‌ای", "numeric" to "عددی", "order" to "ترتیبی").forEach { (key, label) ->
                        FilterChip(selected = typeFilter == key, onClick = { typeFilter = key; keepVisible = emptySet() }, label = { Text(label) })
                    }
                }
                Row {
                    listOf("all" to "همه", "done" to "پاسخ‌داده", "pending" to "بدون پاسخ").forEach { (key, label) ->
                        FilterChip(selected = statusFilter == key, onClick = { statusFilter = key; keepVisible = emptySet() }, label = { Text(label) })
                    }
                }
                TextButton(onClick = { confirmResetAll = true }, enabled = resettable.isNotEmpty()) { Text("پاک‌کردن پاسخ‌ها") }
            }
        }
        if (visible.isEmpty()) {
            item { Text(if (selectedPracticeId == null) "تمرینی برای نمایش در بسته محتوای فعلی وجود ندارد." else "تمرین ارجاع‌شده در بسته محتوای فعلی پیدا نشد.") }
        } else {
            // A new key after a bulk reset drops the saved card state.
            items(visible, key = { "${it.id}:$resetGeneration" }) { item ->
                val topicId = bundle?.practices?.firstOrNull { it.id == item.id }?.topicId
                val destination = bundle?.topics?.firstOrNull { it.sourceHtmlId == topicId && it.blocks.isNotEmpty() }?.id
                PracticeCard(
                    item, repo, progressById[item.id], progressLoaded, destination, onOpenTopic,
                    onAnswered = { progress -> keepVisible = keepVisible + item.id; progressById = progressById + (item.id to progress) },
                    onReset = { progressById = progressById - item.id },
                )
            }
        }
    }
}

@Composable
private fun PracticeCard(
    item: PracticeItem,
    repo: AcademyRepository,
    initialProgress: PracticeProgress?,
    progressLoaded: Boolean,
    destination: String?,
    onOpenTopic: (String) -> Unit,
    onAnswered: (PracticeProgress) -> Unit,
    onReset: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var confirmReset by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    val shuffled = rememberSaveable(item.id, attempt) { item.options.indices.shuffled() }
    var selected by rememberSaveable(item.id, attempt) { mutableStateOf(setOf<Int>()) }
    var numeric by rememberSaveable(item.id, attempt) { mutableStateOf("") }
    var order by rememberSaveable(item.id, attempt) { mutableStateOf(item.options.indices.shuffled()) }
    var spot by rememberSaveable(item.id, attempt) { mutableStateOf<String?>(null) }
    var savedProgress by rememberSaveable(item.id, initialProgress) { mutableStateOf(initialProgress) }
    var checked by rememberSaveable(item.id, initialProgress) { mutableStateOf(initialProgress != null) }
    var correct by rememberSaveable(item.id, initialProgress) { mutableStateOf(initialProgress?.correct == true) }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.title + " · " + when (item.type) { "single" -> "تک‌گزینه‌ای"; "multi" -> "چندگزینه‌ای"; "numeric" -> "عددی"; "order" -> "ترتیبی"; "spot" -> "تصویری"; else -> "نوع نامشخص" }, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(item.question, fontWeight = FontWeight.Bold)
            if (destination != null) {
                TextButton(onClick = { onOpenTopic(destination) }) { Text("مشاهده درس مرتبط") }
            } else {
                Text("درس مرتبط در بسته فعلی در دسترس نیست.", style = MaterialTheme.typography.bodySmall)
            }
            when(item.type) {
                "single" -> shuffled.forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected.contains(index), onClick = { if (!checked) selected=setOf(index) }, enabled = !checked)
                        Text(item.options[index])
                    }
                }
                "multi" -> shuffled.forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = selected.contains(index), onCheckedChange = { on -> if (!checked) selected=if(on) selected+index else selected-index }, enabled = !checked)
                        Text(item.options[index])
                    }
                }
                "numeric" -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(numeric, { if (!checked) numeric=it }, label = { Text("پاسخ عددی (" + item.unit + ")") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), enabled = !checked)
                }
                "order" -> {
                    Text("با دکمه‌ها ترتیب را اصلاح کن:")
                    order.forEachIndexed { position, originalIndex ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text((position+1).toString() + ". " + item.options[originalIndex], modifier = Modifier.weight(1f), fontSize = 13.sp)
                            Column {
                                TextButton(onClick = { if (!checked && position>0) { val m=order.toMutableList(); val v=m.removeAt(position); m.add(position-1,v); order=m } }, enabled = !checked && position>0) { Text("↑") }
                                TextButton(onClick = { if (!checked && position<order.lastIndex) { val m=order.toMutableList(); val v=m.removeAt(position); m.add(position+1,v); order=m } }, enabled = !checked && position<order.lastIndex) { Text("↓") }
                            }
                        }
                    }
                }
                "spot" -> Text("این تمرین به تصویر آموزشی نیاز دارد و فعلاً قابل پاسخ‌گویی نیست.")
            }
            Button(onClick = {
                if (!checked) {
                    correct=validatePractice(item,selected,numeric,order,spot)
                    checked=true
                    val progress = PracticeProgress(item.id,true,correct)
                    savedProgress=progress
                    scope.launch { repo.markPracticeAnswered(item.id,correct); onAnswered(progress) }
                }
            }, enabled = progressLoaded && !checked && when(item.type) { "single" -> selected.isNotEmpty(); "multi" -> selected.isNotEmpty(); "numeric" -> numeric.isNotBlank(); "order" -> true; "spot" -> false; else -> false }) { Text("بررسی پاسخ") }
            if (checked) {
                TextButton(onClick = { confirmReset = true }) { Text("پاسخ دوباره") }
                if (confirmReset) AlertDialog(
                    onDismissRequest = { confirmReset = false },
                    title = { Text("پاک کردن نتیجه این تمرین؟") },
                    confirmButton = { TextButton(onClick = {
                        scope.launch {
                            repo.resetPractice(item.id)
                            savedProgress = null
                            checked = false
                            correct = false
                            attempt++
                            onReset()
                            confirmReset = false
                        }
                    }) { Text("تأیید") } },
                    dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("انصراف") } }
                )
                if (savedProgress?.correct == null) {
                    Text("پاسخ قبلاً ثبت شده؛ نتیجه آن در نسخه قبلی ذخیره نشده است.", fontWeight = FontWeight.SemiBold)
                } else {
                    Text(if(correct) "✓ پاسخ درست" else "✗ پاسخ نادرست", fontWeight = FontWeight.Bold, color = if(correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Text(item.explanation)
                    Text("خطای رایج: " + item.commonError, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}


@Composable
private fun AcademySearchScreen(nav: androidx.navigation.NavHostController) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var entries by remember(context) { mutableStateOf<List<SearchEntry>?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(context, attempt) {
        finished = false
        val bundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
        entries = bundle?.let { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { buildSearchIndex(it, context.assets::open) } }
        finished = true
    }
    val results = remember(entries, query) { searchEntries(entries.orEmpty(), query) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("جست‌وجوی درس و پیوست", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("عبارت جست‌وجو") })
        }
        if (!finished) item { Text("در حال بارگذاری…") }
        else if (entries == null) item { Button(onClick = { attempt++ }) { Text("تلاش مجدد") } }
        else if (normalizeSearch(query).length >= 2 && results.isEmpty()) item { Text("نتیجه‌ای یافت نشد.") }
        items(results, key = { it.route }) { entry ->
            TextButton(onClick = { nav.navigate(entry.route) }) { Text(entry.label) }
        }
    }
}

/** Lessons (with their quizzes) from the bundle, appendices from their packaged assets. */
private fun buildSearchIndex(
    bundle: ir.cctvacademy.nativeapp.content.ContentBundle,
    open: (String) -> java.io.InputStream,
): List<SearchEntry> {
    val quizzes = bundle.quizzes.groupBy { it.topicId }
    val topics = bundle.topics.map { topic ->
        val quizText = quizzes[topic.sourceHtmlId].orEmpty().joinToString(" ") { (listOf(it.question, it.explanation) + it.options).joinToString(" ") }
        SearchEntry(
            "topic/" + android.net.Uri.encode(topic.id), topic.displayLabel + " · " + topic.title, "",
            appendixPlainText(topic.blocks) + " " + quizText,
        )
    }
    val appendices = SeedData.appendices.map { ref ->
        val asset = packagedAppendixAssets[ref.id] ?: if (ref.id == "apE") "appendix-e-native" else "appendix-h-interview-native"
        val body = ir.cctvacademy.nativeapp.content.PackagedAppendixLoader.loadFirstValid(asset, open, ::jsonSearchText).orEmpty()
        SearchEntry("appendix/" + ref.id, appendixDisplayLabel(ref.id) + " · " + ref.title, "", body)
    }
    return topics + appendices
}

@Composable
private fun DashboardShortcuts(nav: androidx.navigation.NavHostController) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("academy_ui", android.content.Context.MODE_PRIVATE) }
    val labels = linkedMapOf("search" to "جست‌وجو", "practice" to "تمرین", "labs" to "آزمایشگاه")
    var selected by remember { mutableStateOf(prefs.getStringSet("shortcuts", labels.keys).orEmpty().toSet()) }
    var editing by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("میان‌برها", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { editing = !editing }) { Text(if (editing) "پایان" else "ویرایش") }
        }
        labels.forEach { (key, label) ->
            if (editing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = key in selected, onCheckedChange = { checked ->
                        selected = if (checked) selected + key else selected - key
                        prefs.edit().putStringSet("shortcuts", selected).apply()
                    })
                    Text(label)
                }
            } else if (key in selected) {
                OutlinedButton(onClick = { nav.navigate(key) { launchSingleTop = true } }, modifier = Modifier.fillMaxWidth()) { Text(label) }
            }
        }
    }
}

@Composable
private fun AcademyLibrary(nav: androidx.navigation.NavHostController, page: String, repo: AcademyRepository) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("academy_ui", android.content.Context.MODE_PRIVATE) }
    var scale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    var table by remember { mutableStateOf(prefs.getBoolean("table", false)) }
    var bundle by remember { mutableStateOf<ir.cctvacademy.nativeapp.content.ContentBundle?>(null) }
    var ids by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(page) {
        bundle = ir.cctvacademy.nativeapp.content.NativeContentRepository.load(context)
        val topics = bundle?.topics.orEmpty()
        ids = when (page) {
            "bookmarks" -> prefs.getStringSet("bookmarks", emptySet()).orEmpty().toList()
            "history" -> topics.mapNotNull { t -> repo.topicProgress(t.id)?.takeIf { it.visited }?.let { t.id to it.updatedAt } }.sortedByDescending { it.second }.map { it.first }
            else -> emptyList()
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (page) {
            "more" -> {
                item { Text("بیشتر", style = MaterialTheme.typography.headlineMedium) }
                items(listOf("bookmarks" to "نشان‌ها", "history" to "تاریخچه", "settings" to "تنظیمات", "search" to "جست‌وجو")) { entry ->
                    OutlinedButton(onClick = { nav.navigate(entry.first) }, modifier = Modifier.fillMaxWidth()) { Text(entry.second) }
                }
            }
            "settings" -> {
                item { Text("اندازه متن: " + (scale * 100).toInt() + "٪") }
                item { Slider(value = scale, onValueChange = { scale = it; prefs.edit().putFloat("font_scale", it).apply() }, valueRange = 0.85f..1.4f) }
            }
            "learning" -> {
                item { Text("آموزش", style = MaterialTheme.typography.headlineMedium) }
                item { TextButton(onClick = { nav.navigate("search") }) { Text("جست‌وجوی موضوع") } }
                item { TextButton(onClick = { table = !table; prefs.edit().putBoolean("table", table).apply() }) { Text(if (table) "نمای کارت" else "نمای فهرست") } }
                items(SeedData.chapters) { ch ->
                    Surface(modifier = Modifier.fillMaxWidth().clickable { nav.navigate("chapter/" + ch.number) }, shape = MaterialTheme.shapes.medium, tonalElevation = if (table) 0.dp else 2.dp) {
                        Text(ch.number.toString() + " · " + ch.title, Modifier.padding(if (table) 8.dp else 16.dp))
                    }
                }
            }
            else -> {
                item { Text(if (page == "bookmarks") "نشان‌ها" else "تاریخچه", style = MaterialTheme.typography.headlineMedium) }
                if (ids.isEmpty()) item { Text("موردی برای نمایش نیست.") }
                items(ids) { id ->
                    TextButton(onClick = { nav.navigate("topic/" + android.net.Uri.encode(id)) }) {
                        Text(bundle?.topics?.firstOrNull { it.id == id }?.title ?: SeedData.topics.firstOrNull { it.id == id }?.title ?: id)
                    }
                }
            }
        }
    }
}
