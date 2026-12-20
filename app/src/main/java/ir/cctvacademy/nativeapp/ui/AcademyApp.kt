package ir.cctvacademy.nativeapp.ui

import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.gestures.detectTapGestures
import android.widget.ImageView
import android.graphics.drawable.PictureDrawable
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
import com.caverock.androidsvg.SVG
import ir.cctvacademy.nativeapp.content.InternalLinkNavigator
import ir.cctvacademy.nativeapp.content.LocalInternalLinkNavigator
import ir.cctvacademy.nativeapp.content.SourceNavigationIndex
import ir.cctvacademy.nativeapp.content.SourceTopicInfo
import ir.cctvacademy.nativeapp.data.*
import ir.cctvacademy.nativeapp.domain.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyApp(repo: AcademyRepository, settings: SettingsRepository, dark: Boolean) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val rootTag = if (LocalLayoutDirection.current == LayoutDirection.Rtl) "academy-root-rtl" else "academy-root-ltr"
    val appContext = LocalContext.current
    val linkNavigator = remember(appContext, nav) {
        InternalLinkNavigator(loadSourceNavigationIndex(appContext)) { route ->
            nav.navigate(route) { launchSingleTop = true }
        }
    }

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
                        selected = currentRoute == "practice",
                        onClick = { nav.navigate("practice") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Book, contentDescription = null) },
                        label = { Text("تمرین") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "labs",
                        onClick = { nav.navigate("labs") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Science, contentDescription = null) },
                        label = { Text("آزمایشگاه") }
                    )
                }
            }
        ) { padding ->
            CompositionLocalProvider(LocalInternalLinkNavigator provides linkNavigator) {
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding).imePadding()) {
                composable("home") { HomeScreen(nav, repo) }
                composable("practice") { PracticeScreen(repo) }
                composable("labs") { LabsScreen() }
                composable("chapter/{number}", arguments = listOf(navArgument("number") { type = NavType.IntType })) {
                    ChapterScreen(it.arguments?.getInt("number") ?: 1, nav, repo)
                }
                composable("topic/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    TopicScreen(it.arguments?.getString("id") ?: "t109", repo)
                }
                composable("appendix/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    AppendixScreen(it.arguments?.getString("id") ?: "apA", nav)
                }
            }
            }
        }
    }
}

@Composable
private fun HomeScreen(nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    val context = LocalContext.current
    val contentBundle = remember(context) {
        runCatching {
            context.assets.open("content-samples-v1.json").bufferedReader(Charsets.UTF_8).use {
                ir.cctvacademy.nativeapp.content.ContentFixtureReader.readBundle(it.readText())
            }
        }.getOrNull()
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
        visitedIds = allTopicIds.filter { repo.topicProgress(it)?.visited == true }.toSet()
        recentTopicId = repo.latestVisitedTopic()?.topicId?.takeIf { id -> allTopicIds.contains(id) }
    }
    val totalSampleTopics = sourceTopics.size + SeedData.topics.count { it.chapter !in availableChapterNumbers }
    val progress = if (totalSampleTopics == 0) 0f else visitedIds.size.toFloat() / totalSampleTopics

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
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
                        "پیشرفت موضوعات موجود در نمونه  ·  ${visitedIds.size} از ${totalSampleTopics}",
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
                    label = "موضوع نمونه",
                    icon = { Icon(Icons.Default.Article, contentDescription = null) }
                )
                AcademyMetric(
                    modifier = Modifier.weight(1f),
                    value = visitedIds.size.toString(),
                    label = "مطالعه‌شده",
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
                        Text(ir.cctvacademy.nativeapp.content.BidiText.display(chapterTitle), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (chapterTopics.isEmpty()) "فهرست موضوعات هنوز در نمونه Native موجود نیست" else "$completed از ${chapterTopics.size} موضوع موجود مطالعه شده",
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
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display(appendix.title), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ChapterScreen(number: Int, nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    val context = LocalContext.current
    val bundle = remember(context) {
        runCatching {
            context.assets.open("content-samples-v1.json").bufferedReader(Charsets.UTF_8).use {
                ir.cctvacademy.nativeapp.content.ContentFixtureReader.readBundle(it.readText())
            }
        }.getOrNull()
    }
    val fixtureGroup = bundle?.chapterGroups?.firstOrNull {
        it.displayOrder == number && it.kind == ir.cctvacademy.nativeapp.content.GroupKind.CHAPTER
    }
    val fixtureTopics = fixtureGroup?.topicIds.orEmpty().mapNotNull { id ->
        bundle?.topics?.firstOrNull { it.id == id }
    }.sortedBy { it.displayOrder }.map { topic ->
        Triple(topic.id, topic.learningNumber?.toString() ?: topic.displayLabel, topic.title)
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
        visitedIds = topics.filter { repo.topicProgress(it.first)?.visited == true }.map { it.first }.toSet()
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("آکادمی  /  فصل‌ها", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(chapterTitle), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                if (topics.isEmpty()) "این فصل در فهرست مرجع وجود دارد؛ محتوای آن هنوز به نمونه Native منتقل نشده است."
                else "${visitedIds.size} از ${topics.size} موضوع نمونه مطالعه شده",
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
                        "فهرست عنوان فصل از HTML مرجع استخراج شده است؛ محتوای این فصل هنوز وارد نمونه نشده و در این مرحله چیزی حذف یا بازنویسی نشده است.",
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
                            if (isVisited) Icon(Icons.Default.Check, contentDescription = "مطالعه شده", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            else Text(topic.second.toIntOrNull()?.toPersianDigits() ?: topic.second, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("موضوع ${topic.second.toIntOrNull()?.toPersianDigits() ?: topic.second}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(ir.cctvacademy.nativeapp.content.BidiText.display(topic.third), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(if (isVisited) "مطالعه شده" else "برای مطالعه باز کن", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun loadSourceNavigationIndex(context: android.content.Context): SourceNavigationIndex =
    runCatching {
        context.assets.open("source-topic-index-v1.json").bufferedReader(Charsets.UTF_8).use { SourceNavigationIndex.parse(it.readText()) }
    }.getOrDefault(SourceNavigationIndex.EMPTY)

@Composable
private fun AppendixScreen(id: String, nav: androidx.navigation.NavHostController) {
    val context = LocalContext.current
    val bundle = remember(context) {
        runCatching {
            context.assets.open("content-samples-v1.json").bufferedReader(Charsets.UTF_8).use {
                ir.cctvacademy.nativeapp.content.ContentFixtureReader.readBundle(it.readText())
            }
        }.getOrNull()
    }
    val appendix = bundle?.appendices?.firstOrNull { it.sourceHtmlId == id }
    var query by remember(id) { mutableStateOf("") }
    var selectedCategory by remember(id) { mutableStateOf<String?>(null) }
    val filteredPorts = remember(appendix?.ports, query, selectedCategory) {
        ir.cctvacademy.nativeapp.content.filterAcademyPorts(appendix?.ports.orEmpty(), query, selectedCategory)
    }
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(appendix?.title ?: SeedData.appendices.firstOrNull { it.id == id }?.title ?: id,
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("شناسه مرجع HTML: $id", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (appendix == null) {
            Text("محتوای این پیوست هنوز به Native منتقل نشده است؛ محتوای مرجع حفظ شده است.")
        } else {
            ir.cctvacademy.nativeapp.content.NativeContentBlocks(appendix.blocks)
            if (appendix.ports.isNotEmpty()) {
                HorizontalDivider()
                Text("فهرست پورت‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("جست‌وجو در پورت، سرویس، کاربرد، پروتکل و ریسک") },
                    singleLine = true
                )
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selectedCategory == null, { selectedCategory = null }, label = { Text("همه") })
                    appendix.portCategories.forEach { (key, label) ->
                        FilterChip(selectedCategory == key, { selectedCategory = if (selectedCategory == key) null else key },
                            label = { Text(label) })
                    }
                }
                Text("نمایش ${filteredPorts.size} از ${appendix.ports.size} پورت",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                if (filteredPorts.isEmpty()) {
                    Text("نتیجه‌ای پیدا نشد.", modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    filteredPorts.forEach { port ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(port.service, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(port.port, style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary)
                                }
                                Text("پروتکل: ${port.protocol}  •  ${appendix.portCategories[port.category] ?: port.category}",
                                    style = MaterialTheme.typography.labelMedium)
                                Text(port.description, style = MaterialTheme.typography.bodyMedium)
                                Text("ریسک امنیتی: ${port.risk}", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            appendix.references.forEach { reference ->
                when (reference.kind) {
                    "internal" -> {
                        if (reference.targetExists && reference.targetId != null) {
                            TextButton(onClick = { nav.navigate("topic/${reference.targetId}") }) {
                                Text(reference.label)
                            }
                        } else {
                            Text("${reference.label} — مقصد در منبع موجود نیست.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    "external" -> TextButton(onClick = {
                        runCatching { uriHandler.openUri(reference.href) }
                    }) { Text("مرجع رسمی: ${reference.label}") }
                }
            }
        }
    }
}

@Composable
private fun TopicScreen(id: String, repo: AcademyRepository) {
    LaunchedEffect(id) { repo.markVisited(id) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val contentBundle = remember(context) {
        runCatching {
            context.assets.open("content-samples-v1.json").bufferedReader(Charsets.UTF_8).use {
                ir.cctvacademy.nativeapp.content.ContentFixtureReader.readBundle(it.readText())
            }
        }.getOrNull()
    }
    val fixtureTopics = contentBundle?.topics?.associateBy { it.id }.orEmpty()
    val fixtureLabs = contentBundle?.labs?.associateBy { it.source.sourceRef }.orEmpty()
    val fixtureQuizzes = contentBundle?.quizzes?.associateBy { it.id }.orEmpty()
    val fixtureTopic = fixtureTopics[id]
    val sourceInfo = LocalInternalLinkNavigator.current?.index?.topics?.get(id)
    val topic = SeedData.topics.firstOrNull { it.id == id }
    val chapter = topic?.let { item -> SeedData.chapters.firstOrNull { it.number == item.chapter } }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "آکادمی  /  ${chapter?.title?.substringBefore("—")?.trim() ?: "مطالعه"}  /  موضوع",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                ir.cctvacademy.nativeapp.content.BidiText.display(topic?.title ?: fixtureTopic?.title ?: sourceInfo?.title ?: when (id) {
                    "t109" -> "انواع بدنه: Dome، Bullet، Turret، Box"
                    "t381" -> "CIDR و ساب‌نت‌بندی"
                    "t14" -> "Ping"
                    "t15" -> "عیب‌یابی Ping و NVR"
                    "t383" -> "سوئیچ و جدول MAC"
                    "t382" -> "Router و مسیریابی"
                    else -> "موضوع $id"
                }),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                Text("وضعیت مطالعه در این بازدید ثبت می‌شود", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (fixtureTopic != null) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                    ir.cctvacademy.nativeapp.content.NativeContentBlocks(
                        fixtureTopic.blocks,
                        labs = fixtureLabs,
                        quizzes = fixtureQuizzes,
                        onQuizAnswered = { quiz, correct ->
                            val questionCount = fixtureQuizzes.values.count { it.topicId == quiz.topicId }
                            scope.launch(start = kotlinx.coroutines.CoroutineStart.ATOMIC) { repo.recordQuiz(quiz.topicId, correct, questionCount) }
                        }
                    )
                }
            } else when (id) {
                "t381" -> SubnetTopicScreen(topic?.title)
                "t15" -> ChecklistTopicScreen()
                "t383" -> MacTopicScreen(topic?.title)
                else -> TopicNotMigrated(id, sourceInfo)
            }
        }
    }
}

/** Controlled destination for a valid source topic that has not been migrated yet (or an unknown id). */
@Composable
private fun TopicNotMigrated(id: String, info: SourceTopicInfo?) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (info != null) {
            Text("این موضوع در منبع وجود دارد ولی هنوز به نسخه Native مهاجرت نشده است.", style = MaterialTheme.typography.bodyLarge)
            Text(listOfNotNull(info.displayLabel.takeIf { it.isNotBlank() }, info.chapter?.let { "فصل $it" }).joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("شناسه مرجع: $id", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text("این مقصد در منبع آکادمی پیدا نشد.", style = MaterialTheme.typography.bodyLarge)
            Text("شناسه مرجع: $id", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SimpleTopic(title: String, body: String, pageTitle: String? = null) {
    AcademyArticleColumn {
        AcademyArticleHeading(title, pageTitle)
        AcademyArticleBody(body)
    }
}


private const val cameraSvg = """<svg viewBox="0 0 460 140" xmlns="http://www.w3.org/2000/svg">
<g><ellipse cx="60" cy="70" fill="#eef1ff" rx="30" ry="25" stroke="#4f6ef7" stroke-width="2"/><text fill="#4f6ef7" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="60" y="115">Dome</text></g>
<g><rect fill="#ecfdf5" height="30" rx="15" stroke="#059669" stroke-width="2" width="70" x="150" y="55"/><circle cx="155" cy="70" fill="#059669" r="6"/><text fill="#059669" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="185" y="115">Bullet</text></g>
<g><ellipse cx="320" cy="65" fill="#fdf6e3" rx="25" ry="20" stroke="#d4a72c" stroke-width="2"/><circle cx="320" cy="65" fill="#d4a72c" r="8"/><text fill="#8a6d1a" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="320" y="115">Turret</text></g>
<g><rect fill="#fef2f2" height="30" rx="4" stroke="#dc2626" stroke-width="2" width="60" x="380" y="55"/><rect fill="#dc2626" height="20" rx="2" width="15" x="385" y="60"/><text fill="#dc2626" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="410" y="115">Box</text></g></svg>"""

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
        OfflineImagePanel("Bullet و Vandal Dome", "مقایسه دو فرم بدنه واقعی Bullet و Dome؛ این نمونه نماینده Turret یا Box نیست. نمایش تصویر خارجی در نسخه Native غیرفعال است.")
        CameraBodyTable()
        SvgPanel(cameraSvg)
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
        OfflineImagePanel("نمونه بدنه Dome", "نمونه HTML: دوربین Dome نصب‌شده روی نمای ساختمان؛ نمایش تصویر خارجی در نسخه Native غیرفعال است.")
        OfflineImagePanel("نمونه بدنه Turret", "نمونه HTML: دوربین Turret نصب‌شده در گوشه سقف؛ نمایش تصویر خارجی در نسخه Native غیرفعال است.")
    }
}

@Composable
private fun OfflineImagePanel(title: String, description: String) {
    AcademyArticleSurface(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text("فضای تصویر · در نسخه Native غیرفعال", style = MaterialTheme.typography.bodySmall)
            }
            Text("جایگاه تصویر · نمایش آفلاین", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SvgPanel(svg: String) {
    AcademyArticleSurface(Modifier.fillMaxWidth()) {
        AndroidView(
            factory = { context ->
                ImageView(context).apply {
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                    val clean = svg.replace("viewbox=", "viewBox=")
                    runCatching { PictureDrawable(SVG.getFromString(clean).renderToPicture()) }
                        .onSuccess { setImageDrawable(it) }
                }
            },
            modifier = Modifier.fillMaxWidth().height(150.dp).testTag("camera-svg")
        )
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
    var ip by remember { mutableStateOf("192.168.10.77") }
    var prefix by remember { mutableStateOf("26") }
    var result by remember { mutableStateOf(calculateSubnet(ip, 26)) }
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
    var ip by remember { mutableStateOf("192.168.1.50") }
    var condition by remember { mutableStateOf(PingCondition.OK) }
    var result by remember { mutableStateOf<PingResult?>(null) }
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
    val checked = remember { mutableStateListOf<Boolean>().apply { repeat(pingChecklistItems.size) { add(false) } } }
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
    var source by remember { mutableIntStateOf(1) }
    var destination by remember { mutableIntStateOf(3) }
    var state by remember { mutableStateOf(MacState()) }
    var message by remember { mutableStateOf("آماده.") }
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
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("آزمایشگاه‌های نمونه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { SubnetLabCard() }
        item { PingSimulatorCard() }
        item { MacSimulatorCard() }
        item { PingChecklistCard() }
        item { Text("چک‌لیست فقط در حافظه صفحه نگهداری می‌شود؛ مطابق HTML، وضعیت آن در Room ذخیره نمی‌شود.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun PracticeScreen(repo: AcademyRepository) {
    val context = LocalContext.current
    val navigator = LocalInternalLinkNavigator.current
    // Single source of truth: the generated content fixture (no hand-written duplicates).
    val practices = remember(context) {
        runCatching {
            context.assets.open("content-samples-v1.json").bufferedReader(Charsets.UTF_8).use {
                ir.cctvacademy.nativeapp.content.ContentFixtureReader.readPractices(it.readText())
            }
        }.getOrDefault(emptyList())
    }
    val groups = remember(practices, navigator) { ir.cctvacademy.nativeapp.content.groupPracticesByChapter(practices, navigator?.index) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("تمرین‌ها", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${practices.size} تمرین از بانک تمرین منبع؛ فقط تمرین‌های فصل‌های مهاجرت‌شده نمایش داده می‌شوند", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        groups.forEach { (chapter, chapterPractices) ->
            item(key = "chapter-$chapter") {
                Text(chapter?.let { c -> SeedData.chapters.firstOrNull { it.number == c }?.title ?: "فصل $c" } ?: "سایر",
                    style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            items(chapterPractices, key = { it.item.id }) { practice -> PracticeCard(practice.item, repo) }
        }
    }
}

@Composable
private fun PracticeCard(item: PracticeItem, repo: AcademyRepository) {
    val scope = rememberCoroutineScope()
    val shuffled = remember(item.id) { item.options.indices.shuffled() }
    var selected by remember(item.id) { mutableStateOf(setOf<Int>()) }
    var numeric by remember(item.id) { mutableStateOf("") }
    var order by remember(item.id) { mutableStateOf(item.options.indices.shuffled()) }
    var spot by remember(item.id) { mutableStateOf<String?>(null) }
    var checked by remember(item.id) { mutableStateOf(false) }
    var correct by remember(item.id) { mutableStateOf(false) }
    var progressLoaded by remember(item.id) { mutableStateOf(false) }
    var savedProgress by remember(item.id) { mutableStateOf<PracticeProgress?>(null) }
    LaunchedEffect(item.id) {
        savedProgress = repo.practiceProgress(item.id)
        if (savedProgress != null) {
            checked = true
            correct = savedProgress?.correct == true
        }
        progressLoaded = true
    }
    AcademyArticleSurface {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.title) + " · " + item.type, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.question), fontWeight = FontWeight.Bold)
            when(item.type) {
                "single" -> shuffled.forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected.contains(index), onClick = { if (!checked) selected=setOf(index) }, enabled = !checked)
                        Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.options[index]))
                    }
                }
                "multi" -> shuffled.forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = selected.contains(index), onCheckedChange = { on -> if (!checked) selected=if(on) selected+index else selected-index }, enabled = !checked)
                        Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.options[index]))
                    }
                }
                "numeric" -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(numeric, { if (!checked) numeric=it }, label = { Text("پاسخ عددی (" + item.unit + ")") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), enabled = !checked)
                }
                "order" -> {
                    Text("با دکمه‌ها ترتیب را اصلاح کن:")
                    order.forEachIndexed { position, originalIndex ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ir.cctvacademy.nativeapp.content.BidiText.display((position+1).toString() + ". " + item.options[originalIndex]), modifier = Modifier.weight(1f), fontSize = 13.sp)
                            Column {
                                TextButton(onClick = { if (!checked && position>0) { val m=order.toMutableList(); val v=m.removeAt(position); m.add(position-1,v); order=m } }, enabled = !checked && position>0) { Text("↑") }
                                TextButton(onClick = { if (!checked && position<order.lastIndex) { val m=order.toMutableList(); val v=m.removeAt(position); m.add(position+1,v); order=m } }, enabled = !checked && position<order.lastIndex) { Text("↓") }
                            }
                        }
                    }
                }
                "spot" -> {
                    Text("بخش موردنظر را روی تصویر انتخاب کن:")
                    CoaxDiagram(item.spotSvg, spot) { if (!checked) spot=it }
                    Text("انتخاب: " + (spot ?: "هیچ‌کدام"))
                }
            }
            Button(onClick = {
                if (!checked) {
                    correct=validatePractice(item,selected,numeric,order,spot)
                    checked=true
                    savedProgress=PracticeProgress(item.id,true,correct)
                    scope.launch { repo.markPracticeAnswered(item.id,correct) }
                }
            }, enabled = progressLoaded && !checked && when(item.type) { "single" -> selected.isNotEmpty(); "multi" -> selected.isNotEmpty(); "numeric" -> numeric.isNotBlank(); "order" -> true; "spot" -> false; else -> false }) { Text("بررسی پاسخ") }
            if (checked) {
                if (savedProgress?.correct == null) {
                    Text("پاسخ قبلاً ثبت شده؛ نتیجه آن در نسخه قبلی ذخیره نشده است.", fontWeight = FontWeight.SemiBold)
                } else {
                    Text(if(correct) "✓ پاسخ درست" else "✗ پاسخ نادرست", fontWeight = FontWeight.Bold, color = if(correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.explanation))
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display("خطای رایج: " + item.commonError), style = MaterialTheme.typography.bodySmall)
                    if (item.safetyNote.isNotBlank()) Text(ir.cctvacademy.nativeapp.content.BidiText.display("نکتهٔ ایمنی: " + item.safetyNote), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CoaxDiagram(svg: String?, selected: String?, onSelect: (String) -> Unit) {
    val geometry = remember(svg) { svg?.let { parseSpotSvgGeometry(it) } }
    val picture = remember(svg) {
        svg?.let { source ->
            runCatching { SVG.getFromString(source).renderToPicture(326, 150) }.getOrNull()
        }
    }
    if (svg == null || geometry == null || picture == null) {
        Text("نقشهٔ ناحیه‌ها در دادهٔ این تمرین موجود نیست.")
        return
    }
    Canvas(
        Modifier.fillMaxWidth().height(150.dp).pointerInput(geometry) {
            detectTapGestures { point ->
                hitTestSpotSvg(geometry, point.x, point.y, size.width.toFloat(), size.height.toFloat())?.let(onSelect)
            }
        }
    ) {
        drawContext.canvas.nativeCanvas.drawPicture(
            picture,
            android.graphics.RectF(0f, 0f, size.width, size.height)
        )
        val bounds = geometry.zones.firstOrNull { it.key == selected }?.bounds
        if (bounds != null) {
            val scale = minOf(size.width / geometry.viewBox.width, size.height / geometry.viewBox.height)
            val offsetX = (size.width - geometry.viewBox.width * scale) / 2f
            val offsetY = (size.height - geometry.viewBox.height * scale) / 2f
            drawRect(
                color = Color(0xFF1976D2),
                topLeft = androidx.compose.ui.geometry.Offset(offsetX + bounds.x * scale, offsetY + bounds.y * scale),
                size = androidx.compose.ui.geometry.Size(bounds.width * scale, bounds.height * scale),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )
        }
    }
}