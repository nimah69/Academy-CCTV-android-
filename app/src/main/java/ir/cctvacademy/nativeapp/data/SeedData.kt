package ir.cctvacademy.nativeapp.data
import ir.cctvacademy.nativeapp.domain.PracticeItem
data class Chapter(val number:Int,val title:String)
data class TopicRef(val id:String,val chapter:Int,val learningNumber:Int,val title:String)
data class AppendixRef(val id:String,val title:String)
object SeedData {
 val chapters = listOf(
 "مبانی شبکه و آدرس‌دهی","سیستم نظارت تصویری و ONVIF","مدل OSI و پروتکل‌های لایه‌ها","سوئیچ، PoE، VLAN و جلوگیری از Loop",
 "کیفیت شبکه و پروتکل‌های مدیریتی","مبانی امنیت اطلاعات، ریسک و شبکه","سنسور، ویدئو و کدک","لنز، نوردهی و دید در شب",
 "انواع دوربین و PTZ","پهنای باند و پایداری لینک","کابل‌کشی، فیبر، بی‌سیم و رک","ذخیره‌سازی، ضبط و پشتیبان‌گیری",
 "برق، Failover و زمان","طراحی سیستم و پوشش","امنیت فیزیکی و اتاق کنترل","شرایط محیطی و حفاظت تجهیزات",
 "امنیت حساب‌ها و تجهیزات","رمزنگاری و لاگ","استانداردها و جمع‌بندی","ابزار و تجهیزات تکنسین و نصاب",
 "راهنمای ابزار و اندازه‌گیری تکنسین","آموزش جامع دوربین آنالوگ و HD-over-Coax","دزدگیر و سیم‌کشی آلارم",
 "دوربین‌های سیم‌کارتی و شبکه سلولی (۱۸ درس)","راه‌اندازی عملی دوربین IP و NVR","راه‌اندازی عملی دوربین آنالوگ و DVR/XVR","تمرین‌های عملی"
 ).mapIndexed { i,t -> Chapter(i+1,"فصل ${i+1} — $t") }
 val appendices = listOf(
 AppendixRef("apA","واژه‌نامه جامع اصطلاحات CCTV و شبکه"),AppendixRef("apB","جدول پورت‌های IANA و پرکاربرد در CCTV"),
 AppendixRef("apC","فرم‌ها و چک‌لیست‌های قابل چاپ"),AppendixRef("apD","کیف پول جیبی تکنسین — مرجع سریع میدانی"),
 AppendixRef("apE","چالش‌های اجرایی و عملیاتی پروژه‌های آنالوگ و IP"),AppendixRef("apF","مقایسه برندهای رایج CCTV و شبکه"),
 AppendixRef("apG","۱۸ سناریوی متنوع — تمرین طراحی پروژه"),AppendixRef("apH","سؤال‌های مصاحبه با پاسخ‌های کوتاه"),
 AppendixRef("apI","قالب پاسخ مصاحبه: جمله‌های آماده و الگوی ۹مرحله‌ای عیب‌یابی")
 )
 val topics = listOf(
 TopicRef("t14",1,17,"Ping"),
 TopicRef("t15",1,18,"عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست"),
 TopicRef("t381",1,8,"CIDR و ساب‌نت‌بندی: محاسبه شبکه، Broadcast و تعداد میزبان"),
 TopicRef("t382",1,10,"Router و مسیریابی: چگونه بسته از شبکهٔ دوربین به شبکهٔ دیگر می‌رسد"),
 TopicRef("t16",3,31,"مدل OSI — هفت لایه"),
 TopicRef("t17",3,32,"لایه Physical"),
 TopicRef("t18",3,33,"لایه Data Link"),
 TopicRef("t19",3,34,"لایه Network"),
 TopicRef("t20",3,35,"لایه Transport"),
 TopicRef("t21",3,36,"TCP"),
 TopicRef("t22",3,37,"UDP"),
 TopicRef("t23",3,38,"تفاوت TCP و UDP"),
 TopicRef("t24",3,39,"Unicast، Multicast، Broadcast و IGMP"),
 TopicRef("t33",3,40,"MTU"),
 TopicRef("t383",4,42,"سوئیچ مدیریتی و غیرمدیریتی و جدول MAC"),
 TopicRef("t109",9,124,"انواع بدنه: Dome، Bullet، Turret، Box")
 )
 const val coaxialSpotSvg = """<svg aria-label="مقطع کابل کواکسیال با چهار بخش A تا D" role="img" viewBox="0 0 326 150" xmlns="http://www.w3.org/2000/svg"><g aria-label="بخش A" class="pq-hot" data-k="A" role="button" tabindex="0"><rect fill="#374151" height="80" rx="6" width="96" x="14" y="30"></rect><rect class="hit" height="84" rx="7" width="100" x="12" y="28"></rect></g><g aria-label="بخش B" class="pq-hot" data-k="B" role="button" tabindex="0"><rect fill="#cbd5e1" height="56" width="70" x="110" y="42"></rect><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="50" y2="50"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="60" y2="60"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="70" y2="70"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="80" y2="80"></line><line stroke="#64748b" stroke-width="1.5" x1="110" x2="180" y1="90" y2="90"></line><rect class="hit" height="60" width="74" x="108" y="40"></rect></g><g aria-label="بخش C" class="pq-hot" data-k="C" role="button" tabindex="0"><rect fill="#f8fafc" height="36" stroke="#94a3b8" width="70" x="180" y="52"></rect><rect class="hit" height="40" width="74" x="178" y="50"></rect></g><g aria-label="بخش D" class="pq-hot" data-k="D" role="button" tabindex="0"><rect fill="#b45309" height="12" rx="3" width="62" x="250" y="64"></rect><rect class="hit" height="24" width="66" x="248" y="58"></rect></g><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="62" y="138">A</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="145" y="138">B</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="215" y="138">C</text><text style="direction:ltr;unicode-bidi:isolate;font-size:15px;" text-anchor="middle" x="281" y="138">D</text></svg>"""
 val practices = listOf(
 PracticeItem("p3-1",3,"single","تشخیص IPv4 معتبر","کدام آدرس می‌تواند IPv4 معتبر برای یک دوربین باشد؟",listOf("192.168.1.20","192.168.1.256","192.168.1.20.5","192.168.1.-20"),listOf(0),explanation="IPv4 چهار بخش دارد و هر بخش بین ۰ تا ۲۵۵ است.",commonError="۲۵۶ از بازه بیرون است؛ پنج بخش یا علامت منفی هم معتبر نیست."),
 PracticeItem("p5-2",5,"multi","تشخیص بازهٔ Private","کدام آدرس‌ها در بازهٔ خصوصی (Private) هستند؟ (چند پاسخ)",listOf("10.4.2.9","172.20.5.7","172.32.1.1","192.168.50.3","8.8.8.8"),listOf(0,1,3),explanation="بازه‌های خصوصی: 10.0.0.0/8، 172.16.0.0 تا 172.31.255.255 و 192.168.0.0/16.",commonError="172.32.x.x خارج از بازهٔ خصوصی ۱۷۲ است و 8.8.8.8 آدرس عمومی است."),
 PracticeItem("p7-3",7,"numeric","محاسبهٔ میزبان‌های Subnet","در شبکهٔ 192.168.10.0/27 چند آدرس میزبان قابل‌استفاده وجود دارد؟",numericAnswer=30.0,unit="آدرس",explanation="/27 یعنی ۳۲ آدرس؛ آدرس شبکه و Broadcast کنار می‌روند، پس ۳۰ میزبان.",commonError="فراموش‌کردن کم‌کردن آدرس شبکه و Broadcast (جواب ۳۲)."),
 PracticeItem("p12-7",12,"order","برنامه‌ریزی IP ثابت","مراحل برنامه‌ریزی IP ثابت دوربین‌ها را مرتب کن.",listOf("تعیین زیرشبکه و بازهٔ جداگانه برای دوربین‌ها","ثبت جدول IP، MAC و محل نصب هر دوربین","تنظیم IP یکتا روی هر دوربین","Ping هر دوربین و ثبت نتیجه","کنترل arp -a و ثبت نهایی در مستندات"),listOf(0,1,2,3,4),explanation="اول برنامه و جدول، بعد تنظیم، بعد تست و ثبت؛ این ترتیب IP تکراری را کم می‌کند.",commonError="تنظیم بدون جدول باعث IP تکراری و گم‌شدن سابقه می‌شود."),
 PracticeItem("p331-702",331,"spot","شناخت اجزای کواکسیال","روی بخشی بزن که سیگنال تصویر را روی رسانای وسط حمل می‌کند.",spotAnswer="D",explanation="سیگنال ویدئو روی رسانای مرکزی (D) حرکت می‌کند؛ بافته یا braid (B) مسیر برگشت/شیلد است، دی‌الکتریک (C) عایق وسط است و A روکش بیرونی.",commonError="بافته را با رسانای وسط اشتباه می‌گیرند. اگر این دو به هم برسند سیگنال اتصال کوتاه می‌شود.",spotSvg=coaxialSpotSvg)
 )
 const val topic109FullText = """فصل ۹ · موضوع ۱۲۴
انواع بدنه: Dome، Bullet، Turret، Box
مقایسه ظاهری دو فرم بدنه واقعی Bullet و Dome؛ این عکس نمونه دو نوع است و نماینده Turret یا Box نیست
پدیدآورنده: Myotus؛ مجوز: CC BY-SA 4.0.
صفحه منبع و جزئیات مجوز
متن کامل PDF — بخش دوم، سؤال ۵۳-۵۵ و تکمیلی
Dome: دوربین گنبدی. مزایا: ظاهر مناسب، مناسب فضای داخلی، برخی مدل‌ها مقاوم در برابر تخریب، مناسب نصب سقفی.  Bullet: ظاهر استوانه‌ای/لوله‌ای. مزایا: مناسب فضای بیرونی، امکان استفاده از IR قوی، جهت دید مشخص.

Turret: ساختار چرخشی برای تنظیم جهت لنز. نصب و تنظیم آسان.

Box: بدنه اصلی دوربین جدا از لنز است. امکان انتخاب لنز مناسب.
چرا مهم است
انتخاب اشتباه بدنه = ظاهر بد، نصب سخت، یا عدم مقاومت در برابر شرایط. هر بدنه برای کاربرد خاصی مناسب است.
جدول مقایسه
بدنه
محل نصب
مزیت
Dome
سقف داخل
ظاهر زیبا، ضد تخریب
Bullet
دیوار بیرون
IR قوی، دید مشخص
Turret
سقف/دیوار
تنظیم آسان، IR خوب
Box
با لنز جدا
انعطاف لنز
دام رایج
برای فضای بیرونی، درجه IP متناسب با آب‌وهوا و IK متناسب با خطر ضربه را از دیتاشیت بررسی کن؛ شکل Dome به‌تنهایی مقاومت محیطی یا ضدتخریب‌بودن را تضمین نمی‌کند.
موشن: چهار نوع بدنه دوربین
Dome
Bullet
Turret
Box
آزمایشگاه: برای هر نقطه کدام بدنه؟
ورودی داخل ساختمان
—
Dome
Bullet
Turret
محوطه بیرونی با IR قوی
—
Dome
Bullet
Turret
صندوق فروشگاه
—
Dome
Bullet
Turret
بررسی
برای دیوار یا محوطهٔ بیرونی با نیاز به IR قوی و جهت دید مشخص، کدام بدنه معمولاً مناسب‌تر است؟
Bullet
Dome داخلی
Box
Turret
تکمیل آموزشی — کاربرد و ارزیابی فنی
انتخاب بدنه را فقط بر اساس ظاهر انجام نده؛ درجه حفاظت IP، مقاومت IK، دمای کاری، محل نصب و امکان تنظیم زاویه را از دیتاشیت بررسی کن. گنبد شفاف نیز ممکن است بازتاب IR ایجاد کند.
آموزش برای مبتدی
Dome، Bullet، Turret و Box شکل بدنه و شیوه نصب دوربین را توصیف می‌کنند، نه کیفیت تصویر را. انتخاب را با محل نصب، احتمال دستکاری، انعکاس IR، دید موردنیاز و حفاظت محیطی انجام بده.
کنترل گنبد دوربین در عیب‌یابی شب
در Domeهای دارای IR داخلی، گنبد کثیف، خراشیده یا خیس می‌تواند نور را به لنز برگرداند. از گنبد اصلی و سازگار با همان مدل استفاده کن؛ افزودن طلق یا شیشه دیگر ممکن است بازتاب یا خطای فوکوس ایجاد کند. رینگ فومی اطراف لنز باید سالم و در تماس با گنبد باشد. برای نظافت، روش سازنده و پارچه نرم را به کار ببر؛ سطح را پولیش نکن و از حلال‌هایی مانند استون یا بنزین استفاده نکن. پس از تمیزکاری، تصویر روز و شب را دوباره کنترل کن.
نمونه واقعی دوربین Dome نصب‌شده روی نمای ساختمان؛ برای شناخت محفظه گنبدی و پایه نصب. پدیدآورنده: Artechvideo؛ مجوز CC BY-SA 4.0.
صفحه منبع، مشخصات و مجوز
·
متن مجوز
نمونه نصب واقعی دوربین Turret؛ زاویه تصویر و آرایه LED پیرامون لنز قابل مشاهده است. پدیدآورنده: ADIM GÜVENLİK | CCTV/ALARM*CEO HASAN KANDALLI؛ مجوز: CC BY-SA 4.0.
صفحه منبع، مشخصات و مجوز
·
متن مجوز"""
 const val quizQuestion = "برای دیوار یا محوطهٔ بیرونی با نیاز به IR قوی و جهت دید مشخص، کدام بدنه معمولاً مناسب‌تر است؟"
 val quizOptions = listOf("Bullet","Dome داخلی","Box","Turret")
 const val quizWhy = "بدنه Bullet معمولاً برای نصب بیرونی و جهت‌دهی مشخص کاربرد دارد و بسیاری از مدل‌ها IR داخلی دارند؛ درجه حفاظت و برد واقعی هر مدل را جداگانه بررسی کن."
}