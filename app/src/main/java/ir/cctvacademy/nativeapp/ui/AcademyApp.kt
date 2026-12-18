package ir.cctvacademy.nativeapp.ui

import android.graphics.drawable.PictureDrawable
import android.widget.ImageView
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import coil.compose.SubcomposeAsyncImage
import com.caverock.androidsvg.SVG
import ir.cctvacademy.nativeapp.data.*
import ir.cctvacademy.nativeapp.domain.*
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademyApp(repo: AcademyRepository, settings: SettingsRepository, dark: Boolean) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("آکادمی CCTV", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { scope.launch { settings.setDarkMode(!dark) } }) {
                        Icon(Icons.Default.SettingsBrightness, contentDescription = "تغییر پوسته")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = nav.currentDestination?.route == "home", onClick = { nav.navigate("home") { popUpTo("home") { inclusive = true } } }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("خانه") })
                NavigationBarItem(selected = nav.currentDestination?.route == "practice", onClick = { nav.navigate("practice") }, icon = { Icon(Icons.Default.Book, null) }, label = { Text("تمرین") })
                NavigationBarItem(selected = nav.currentDestination?.route == "labs", onClick = { nav.navigate("labs") }, icon = { Icon(Icons.Default.Science, null) }, label = { Text("آزمایشگاه") })
            }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(nav, repo) }
            composable("practice") { PracticeScreen(repo) }
            composable("labs") { LabsScreen() }
            composable("chapter/{number}", arguments = listOf(navArgument("number") { type = NavType.IntType })) {
                ChapterScreen(it.arguments?.getInt("number") ?: 1, nav)
            }
            composable("topic/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                TopicScreen(it.arguments?.getString("id") ?: "t109", repo)
            }
            composable("appendix/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                AppendixScreen(it.arguments?.getString("id") ?: "apA")
            }
        }
    }
}

@Composable
private fun HomeScreen(nav: androidx.navigation.NavHostController, repo: AcademyRepository) {
    var visited by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { visited = repo.visitedCount() }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("آکادمی آموزش نظارت تصویری و امنیت فیزیکی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("نمونه اولیه Native · پیشرفت ثبت‌شده: " + visited + " موضوع", modifier = Modifier.padding(top = 8.dp))
                    Text("این نسخه برای ارزیابی معماری و رفتار نمونه‌هاست؛ تمام محتوای آکادمی هنوز منتقل نشده است.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        item { Text("فصل‌ها · ۲۷ فصل", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        items(SeedData.chapters) { chapter ->
            Card(Modifier.fillMaxWidth().clickable { nav.navigate("chapter/" + chapter.number) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(chapter.title, modifier = Modifier.weight(1f))
                    Text("›", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        item { Text("پیوست‌ها · ۹ مورد", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
        items(SeedData.appendices) { appendix ->
            OutlinedCard(Modifier.fillMaxWidth().clickable { nav.navigate("appendix/" + appendix.id) }) {
                Text(appendix.id + " · " + appendix.title, Modifier.padding(14.dp))
            }
        }
    }
}

@Composable
private fun ChapterScreen(number: Int, nav: androidx.navigation.NavHostController) {
    val chapter = SeedData.chapters.firstOrNull { it.number == number }
    val topics = SeedData.topics.filter { it.chapter == number }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(chapter?.title ?: "فصل " + number, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item { Text("موضوع‌های نمونه این فصل", style = MaterialTheme.typography.titleMedium) }
        if (topics.isEmpty()) item {
            Text("فهرست عنوان فصل از HTML مرجع استخراج شده است؛ محتوای این فصل هنوز وارد نمونه نشده و در این مرحله چیزی حذف یا بازنویسی نشده است.")
        }
        items(topics) { topic ->
            Card(Modifier.fillMaxWidth().clickable { nav.navigate("topic/" + topic.id) }) {
                Column(Modifier.padding(14.dp)) {
                    Text("موضوع " + topic.learningNumber, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    Text(topic.title, fontWeight = FontWeight.SemiBold)
                    Text("شناسه HTML: " + topic.id, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AppendixScreen(id: String) {
    val item = SeedData.appendices.firstOrNull { it.id == id }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(item?.title ?: id, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("شناسه مرجع HTML: " + id)
        Text("مسیر ناوبری پیوست در نمونه فعال است. محتوای کامل پیوست‌ها در این مرحله مهاجرت نشده است؛ نسخه HTML مرجع بدون تغییر نگهداری می‌شود.")
    }
}

@Composable
private fun TopicScreen(id: String, repo: AcademyRepository) {
    LaunchedEffect(id) { repo.markVisited(id) }
    when (id) {
        "t109" -> Topic109Screen(repo)
        "t381" -> SubnetTopicScreen()
        "t14" -> PingTopicScreen()
        "t15" -> ChecklistTopicScreen()
        "t383" -> MacTopicScreen()
        "t382" -> SimpleTopic("Router و مسیریابی: چگونه بسته از شبکهٔ دوربین به شبکهٔ دیگر می‌رسد", "Gateway در واقع یک Router است. وقتی NVR در یک شبکه و دوربین در شبکهٔ دیگر باشد، یا بخواهی از بیرون به دستگاه برسی، بسته باید از Router عبور کند.")
        else -> SimpleTopic("موضوع " + id, "این موضوع در فهرست نمونه موجود نیست.")
    }
}

@Composable
private fun SimpleTopic(title: String, body: String) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodyLarge)
    }
}

private const val cameraPhoto1 = "https://upload.wikimedia.org/wikipedia/commons/3/36/Bullet_camera_and_Vandal_Dome_camera.jpg"
private const val cameraPhoto2 = "https://upload.wikimedia.org/wikipedia/commons/8/8e/Security_Dome_Camera.jpg"
private const val cameraPhoto3 = "https://upload.wikimedia.org/wikipedia/commons/8/89/Aggi_6.png"

private const val cameraSvg = """<svg viewBox="0 0 460 140" xmlns="http://www.w3.org/2000/svg">
<g><ellipse cx="60" cy="70" fill="#eef1ff" rx="30" ry="25" stroke="#4f6ef7" stroke-width="2"/><text fill="#4f6ef7" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="60" y="115">Dome</text></g>
<g><rect fill="#ecfdf5" height="30" rx="15" stroke="#059669" stroke-width="2" width="70" x="150" y="55"/><circle cx="155" cy="70" fill="#059669" r="6"/><text fill="#059669" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="185" y="115">Bullet</text></g>
<g><ellipse cx="320" cy="65" fill="#fdf6e3" rx="25" ry="20" stroke="#d4a72c" stroke-width="2"/><circle cx="320" cy="65" fill="#d4a72c" r="8"/><text fill="#8a6d1a" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="320" y="115">Turret</text></g>
<g><rect fill="#fef2f2" height="30" rx="4" stroke="#dc2626" stroke-width="2" width="60" x="380" y="55"/><rect fill="#dc2626" height="20" rx="2" width="15" x="385" y="60"/><text fill="#dc2626" font-family="Tahoma" font-size="11" font-weight="800" text-anchor="middle" x="410" y="115">Box</text></g></svg>"""

@Composable
private fun Topic109Screen(repo: AcademyRepository) {
    val scope = rememberCoroutineScope()
    var quizChoice by remember { mutableIntStateOf(-1) }
    var quizDone by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("فصل ۹ · موضوع ۱۲۴", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Text("انواع بدنه: Dome، Bullet، Turret، Box", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SourceImage(cameraPhoto1, "دو دوربین مداربسته واقعی از نوع Bullet و Vandal Dome در یک نصب بیرونی", "مقایسه ظاهری دو فرم بدنه واقعی Bullet و Dome؛ این عکس نمونه دو نوع است و نماینده Turret یا Box نیست. پدیدآورنده: Myotus؛ مجوز: CC BY-SA 4.0. صفحه منبع و جزئیات مجوز.")
        Text("متن کامل PDF — بخش دوم، سؤال ۵۳-۵۵ و تکمیلی", fontWeight = FontWeight.Bold)
        Text("Dome: دوربین گنبدی. مزایا: ظاهر مناسب، مناسب فضای داخلی، برخی مدل‌ها مقاوم در برابر تخریب، مناسب نصب سقفی.  Bullet: ظاهر استوانه‌ای/لوله‌ای. مزایا: مناسب فضای بیرونی، امکان استفاده از IR قوی، جهت دید مشخص.\n\nTurret: ساختار چرخشی برای تنظیم جهت لنز. نصب و تنظیم آسان.\n\nBox: بدنه اصلی دوربین جدا از لنز است. امکان انتخاب لنز مناسب.")
        Text("چرا مهم است", fontWeight = FontWeight.Bold)
        Text("انتخاب اشتباه بدنه = ظاهر بد، نصب سخت، یا عدم مقاومت در برابر شرایط. هر بدنه برای کاربرد خاصی مناسب است.")
        Text("جدول مقایسه", fontWeight = FontWeight.Bold)
        CameraBodyTable()
        Text("دام رایج", fontWeight = FontWeight.Bold)
        Text("برای فضای بیرونی، درجه IP متناسب با آب‌وهوا و IK متناسب با خطر ضربه را از دیتاشیت بررسی کن؛ شکل Dome به‌تنهایی مقاومت محیطی یا ضدتخریب‌بودن را تضمین نمی‌کند.")
        Text("موشن: چهار نوع بدنه دوربین", fontWeight = FontWeight.Bold)
        SvgPanel(cameraSvg)
        BodyTypeLab()
        Card {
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
        Text("تکمیل آموزشی — کاربرد و ارزیابی فنی", fontWeight = FontWeight.Bold)
        Text("انتخاب بدنه را فقط بر اساس ظاهر انجام نده؛ درجه حفاظت IP، مقاومت IK، دمای کاری، محل نصب و امکان تنظیم زاویه را از دیتاشیت بررسی کن. گنبد شفاف نیز ممکن است بازتاب IR ایجاد کند.")
        Text("آموزش برای مبتدی", fontWeight = FontWeight.Bold)
        Text("Dome، Bullet، Turret و Box شکل بدنه و شیوه نصب دوربین را توصیف می‌کنند، نه کیفیت تصویر را. انتخاب را با محل نصب، احتمال دستکاری، انعکاس IR، دید موردنیاز و حفاظت محیطی انجام بده.")
        Text("کنترل گنبد دوربین در عیب‌یابی شب", fontWeight = FontWeight.Bold)
        Text("در Domeهای دارای IR داخلی، گنبد کثیف، خراشیده یا خیس می‌تواند نور را به لنز برگرداند. از گنبد اصلی و سازگار با همان مدل استفاده کن؛ افزودن طلق یا شیشه دیگر ممکن است بازتاب یا خطای فوکوس ایجاد کند. رینگ فومی اطراف لنز باید سالم و در تماس با گنبد باشد. برای نظافت، روش سازنده و پارچه نرم را به کار ببر؛ سطح را پولیش نکن و از حلال‌هایی مانند استون یا بنزین استفاده نکن. پس از تمیزکاری، تصویر روز و شب را دوباره کنترل کن.")
        SourceImage(cameraPhoto2, "دو دوربین نظارتی با محفظه گنبدی و پایه نصب بیرونی؛ نمونه واقعی بدنه Dome", "نمونه واقعی دوربین Dome نصب‌شده روی نمای ساختمان؛ برای شناخت محفظه گنبدی و پایه نصب. پدیدآورنده: Artechvideo؛ مجوز CC BY-SA 4.0. صفحه منبع، مشخصات و مجوز · متن مجوز.")
        SourceImage(cameraPhoto3, "دوربین مداربسته Turret نصب‌شده در گوشه سقف با لنز و آرایه LED مادون‌قرمز", "نمونه نصب واقعی دوربین Turret؛ زاویه تصویر و آرایه LED پیرامون لنز قابل مشاهده است. پدیدآورنده: ADIM GÜVENLİK | CCTV/ALARM*CEO HASAN KANDALLI؛ مجوز: CC BY-SA 4.0. صفحه منبع، مشخصات و مجوز · متن مجوز.")
        Text("اعتبار تصاویر: Myotus، Artechvideo و ADIM GÜVENLİK؛ مجوزهای درج‌شده در HTML مرجع: CC BY-SA 4.0. پیوند منبع در خود تصویر از طریق URL اصلی Wikimedia است.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SourceImage(url: String, alt: String, caption: String = alt) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp)) {
            SubcomposeAsyncImage(
                model = url, contentDescription = alt,
                loading = { Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
                error = { CameraPlaceholder() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp, max = 250.dp)
            )
            Text(caption, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(6.dp))
        }
    }
}

@Composable
private fun CameraPlaceholder() {
    Box(Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        Text("نمای جایگزین دوربین · تصویر اصلی برای بارگذاری به اینترنت نیاز دارد", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SvgPanel(svg: String) {
    Card(Modifier.fillMaxWidth()) {
        AndroidView(
            factory = { context ->
                ImageView(context).apply {
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                    val clean = svg.replace("viewbox=", "viewBox=")
                    setImageDrawable(PictureDrawable(SVG.getFromString(clean).renderToPicture()))
                }
            },
            modifier = Modifier.fillMaxWidth().height(150.dp)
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
                    Box(Modifier.width(116.dp).border(1.dp, MaterialTheme.colorScheme.outline).padding(8.dp)) {
                        Text(cell, fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                    }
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
    Card {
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
                result = if (correct == 3) "✓ همه درست
ورودی داخل: Dome · محوطه بیرونی: Bullet · صندوق: Turret"
                else "$correct از ۳ درست
ورودی داخلی → Dome · محوطه بیرونی با IR → Bullet · صندوق/فروشگاه → Turret."
            }) { Text("بررسی") }
            result?.let { Text(it) }
        }
    }
}

@Composable
private fun SubnetTopicScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CIDR و ساب‌نت‌بندی: محاسبه شبکه، Broadcast و تعداد میزبان", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("در پروژه‌های بزرگ، یک شبکهٔ /24 با ۲۵۴ آدرس کافی نیست یا لازم است دوربین‌ها، NVR و مدیریت در بخش‌های جدا باشند. هر زیرشبکه یک مرز اعتماد است که می‌توان برایش ACL نوشت. اگر ماسک را اشتباه بنویسی، دو دستگاه کنار هم همدیگر را «شبکهٔ دیگر» می‌بینند.")
        Text("تعداد میزبان قابل‌استفاده = 2^(32−n) − 2 (آدرس شبکه و Broadcast کم می‌شوند). اندازه بلوک = 256 − mask.")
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
            Box(Modifier.width(124.dp).border(1.dp, MaterialTheme.colorScheme.outline).padding(7.dp)) {
                Text(cell, fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
            }
        } } }
    }
}

@Composable
private fun SubnetLabCard() {
    var ip by remember { mutableStateOf("192.168.10.77") }
    var prefix by remember { mutableStateOf("26") }
    var result by remember { mutableStateOf(calculateSubnet(ip, 26)) }
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("آزمایشگاه: ماشین‌حساب ساب‌نت", fontWeight = FontWeight.Bold)
            Text("آدرس IPv4 و طول پیشوند را وارد کن.")
            OutlinedTextField(ip, { ip = it }, label = { Text("IP Address") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix (۰ تا ۳۲)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Button(onClick = { result = calculateSubnet(ip, prefix.toIntOrNull() ?: -1) }) { Text("محاسبه") }
            result?.let {
                Text("Mask: " + it.mask + "
Network: " + it.network + "
Broadcast: " + it.broadcast +
                    (if (it.firstHost != null) "
Range: " + it.firstHost + " - " + it.lastHost else "") + "
Usable hosts: " + it.usableHosts,
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(10.dp))
            } ?: Text("Invalid IP or prefix", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PingTopicScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("آزمایشگاه: شبیه‌سازی Ping و تشخیص علت خطا", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Ping از ICMP استفاده می‌کند. پاسخ‌ندادن همیشه به معنی خرابی دستگاه نیست؛ ممکن است ICMP در Firewall مسدود شده باشد. پاسخ موفق نیز فقط دسترسی IP را نشان می‌دهد و سلامت RTSP، HTTP یا ضبط NVR را ثابت نمی‌کند.")
        PingSimulatorCard()
    }
}

@Composable
private fun PingSimulatorCard() {
    var ip by remember { mutableStateOf("192.168.1.50") }
    var condition by remember { mutableStateOf(PingCondition.OK) }
    var result by remember { mutableStateOf<PingResult?>(null) }
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("IP مقصد", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(ip, { ip = it }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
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
            result?.let { Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(10.dp)) { Text(it.headline, fontWeight = FontWeight.Bold); Text(it.detail) }
            } }
        }
    }
}

@Composable
private fun ChecklistTopicScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست — ۱۲ مورد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Ping فقط نشان می‌دهد مسیر شبکه تا IP برقرار است؛ پورت، احراز هویت و تنظیمات Stream جداگانه بررسی می‌شوند.")
        Text("موارد PDF: نام کاربری و رمز عبور، پورت سرویس، پروتکل ارتباطی، ONVIF، سازگاری دوربین و NVR، تنظیمات Stream، پهنای باند، Firewall، ACL، Firmware، تنظیمات Codec و وضعیت سرویس‌های دوربین.")
        PingChecklistCard()
    }
}

@Composable
private fun PingChecklistCard() {
    val checked = remember { mutableStateListOf<Boolean>().apply { repeat(pingChecklistItems.size) { add(false) } } }
    val count = checked.count { it }
    Card {
        Column(Modifier.padding(14.dp)) {
            Text("چک‌لیست تعاملی · " + pingChecklistItems.size + " مورد در JavaScript فعلی HTML", fontWeight = FontWeight.Bold)
            pingChecklistItems.forEachIndexed { index, item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked[index], { checked[index] = it })
                    Text((index + 1).toString() + ". " + item, modifier = Modifier.weight(1f), fontSize = 13.sp)
                }
            }
            Text(if (count == checked.size) "✓ چک‌لیست کامل" else "$count از " + checked.size + " بررسی شده", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MacTopicScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("سوئیچ مدیریتی و غیرمدیریتی و جدول MAC", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Switch در جدول MAC می‌نویسد هر آدرس MAC پشت کدام پورت است. با دیدن MAC مبدأ هر فریم، آن را به پورت ورودی نسبت می‌دهد؛ مقصد ناشناخته یا Broadcast به همه پورت‌ها (جز ورودی) Flood می‌شود.")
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
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("شبیه‌ساز جدول MAC", fontWeight = FontWeight.Bold)
            Text("مبدأ")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) { names.forEachIndexed { i, label -> FilterChip(selected = source == i+1, onClick = { source=i+1 }, label = { Text(label.take(8)) }) } }
            Text("مقصد")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { names.forEachIndexed { i, label -> FilterChip(selected = destination == i+1, onClick = { destination=i+1 }, label = { Text(label.take(8)) }) } }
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
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("تمرین‌های نمونه · پنج نوع واقعی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        items(SeedData.practices) { item -> PracticeCard(item, repo) }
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
    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.title + " · " + item.type, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(item.question, fontWeight = FontWeight.Bold)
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
                "numeric" -> OutlinedTextField(numeric, { if (!checked) numeric=it }, label = { Text("پاسخ عددی (" + item.unit + ")") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), enabled = !checked)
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
                "spot" -> {
                    Text("بخش موردنظر را روی مقطع کابل انتخاب کن:")
                    CoaxDiagram(spot) { if (!checked) spot=it }
                    Text("انتخاب: " + (spot ?: "هیچ‌کدام"))
                }
            }
            Button(onClick = {
                if (!checked) {
                    correct=validatePractice(item,selected,numeric,order,spot)
                    checked=true
                    scope.launch { repo.markPracticeAnswered(item.id) }
                }
            }, enabled = !checked && when(item.type) { "single" -> selected.isNotEmpty(); "multi" -> selected.isNotEmpty(); "numeric" -> numeric.isNotBlank(); "order" -> true; "spot" -> spot!=null; else -> false }) { Text("بررسی پاسخ") }
            if (checked) {
                Text(if(correct) "✓ پاسخ درست" else "✗ پاسخ نادرست", fontWeight = FontWeight.Bold, color = if(correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                Text(item.explanation)
                Text("خطای رایج: " + item.commonError, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun CoaxDiagram(selected: String?, onSelect: (String) -> Unit) {
    Canvas(Modifier.fillMaxWidth().height(150.dp).pointerInput(Unit) {
        detectTapGestures { point ->
            val ratio=point.x/size.width
            onSelect(when { ratio<0.34f -> "A"; ratio<0.55f -> "B"; ratio<0.77f -> "C"; else -> "D" })
        }
    }) {
        val sx=size.width/326f; val sy=size.height/150f
        fun x(v:Float)=v*sx
        fun y(v:Float)=v*sy
        drawRoundRect(Color(0xFF374151), androidx.compose.ui.geometry.Offset(x(14f),y(30f)), androidx.compose.ui.geometry.Size(x(96f),y(80f)), cornerRadius=androidx.compose.ui.geometry.CornerRadius(6f*sx))
        drawRect(Color(0xFFCBD5E1), androidx.compose.ui.geometry.Offset(x(110f),y(42f)), androidx.compose.ui.geometry.Size(x(70f),y(56f)))
        drawRect(Color(0xFFF8FAFC), androidx.compose.ui.geometry.Offset(x(180f),y(52f)), androidx.compose.ui.geometry.Size(x(70f),y(36f)))
        drawRect(Color(0xFFB45309), androidx.compose.ui.geometry.Offset(x(250f),y(64f)), androidx.compose.ui.geometry.Size(x(62f),y(12f)))
        val paint=android.graphics.Paint().apply { color=android.graphics.Color.BLACK; textSize=14f*sy; textAlign=android.graphics.Paint.Align.CENTER }
        listOf("A" to 62f,"B" to 145f,"C" to 215f,"D" to 281f).forEach { (label,pos) -> drawContext.canvas.nativeCanvas.drawText(label,x(pos),y(138f),paint) }
        selected?.let { key ->
            val pos=when(key) { "A" -> 62f; "B" -> 145f; "C" -> 215f; else -> 281f }
            drawCircle(Color(0xFF1976D2),radius=10f*sx,center=androidx.compose.ui.geometry.Offset(x(pos),y(15f)))
        }
    }
}