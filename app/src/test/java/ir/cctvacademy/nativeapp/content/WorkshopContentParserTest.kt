package ir.cctvacademy.nativeapp.content

import org.junit.Assert.*
import org.junit.Test

class WorkshopContentParserTest {
    private fun sourceLab(ref: String, html: String) = AcademyLab(
        id = ref,
        source = SourceTrace(sourceRef = ref, safeRawHtml = html),
        topicId = ref.substringAfter("#").substringBefore(" "),
        ordinalInTopic = 1,
        category = LabCategory.WORKSHOP,
        title = "",
        controls = emptyList(),
        dynamicMountIds = emptyList(),
        scriptRefs = emptyList(),
        safeRawHtml = html,
    )

    @Test fun allFiveOriginalInstructionalWorkshopsParseIntoOrderedSteps() {
        val sources = listOf(
            "#t34 .lab[1]" to """<div class="title">کارگاه میدانی — پیدا کردن محل Packet Loss</div><div class="desc">هدف: تشخیص محدوده افت بسته، بدون متهم‌کردن زودهنگام دوربین.</div><ol><li>از رایانه مدیریتی، به IP دوربین Ping پیوسته بفرست: در Windows از <code>ping -n 300 IP</code> و در Linux از <code>ping -c 300 IP</code> استفاده کن.</li><li>همین آزمون را به Gateway و سپس IP رابط NVR انجام بده؛ زمان و درصد افت را ثبت کن.</li><li>شمارنده‌های CRC، خطای پورت و Drop سوئیچ مسیر را پیش و پس از آزمون مقایسه کن.</li><li>آزمون را در زمان کم‌ترافیک و پرترافیک تکرار کن.</li></ol><p><b>معیار پذیرش:</b> محل احتمالی مشکل را با دست‌کم دو شاهد مشخص کن. Ping سالم به‌تنهایی سلامت استریم ویدئو را ثابت نمی‌کند.</p>""",
            "#t39 .lab[1]" to """<div class="title">کارگاه عملی — پایش امن سوئیچ با SNMPv3</div><div class="desc">هدف: دریافت داده مدیریتی بدون بازکردن دسترسی عمومی به تجهیزات.</div><ol><li>روی سوئیچ آزمایشی، یک کاربر SNMPv3 فقط‌خواندنی بساز و سطح امنیتی دارای احراز هویت و حریم خصوصی را انتخاب کن.</li><li>دسترسی را به IP سامانه مانیتورینگ محدود کن؛ دسترسی از یک IP غیرمجاز را نیز آزمایش کن.</li><li>وضعیت دستگاه و شمارنده‌های رابط شبکه را از سامانه مانیتورینگ بخوان.</li><li>قطع لینک آزمایشی را ایجاد کن و بررسی کن رخداد یا تغییر شمارنده ثبت می‌شود.</li><li>پس از آزمون، حساب آزمایشی و تنظیمات موقت را طبق رویه پروژه پاک‌سازی کن.</li></ol><p><b>معیار پذیرش:</b> سامانه مجاز داده را می‌خواند، میزبان غیرمجاز دسترسی ندارد و رخداد آزمایشی قابل مشاهده است. رمزها و کلیدها را در گزارش یا تصویر عمومی قرار نده.</p>""",
            "#t40 .lab[1]" to """<div class="title">کارگاه عیب‌یابی — ساخت ماتریس پورت‌های CCTV</div><div class="desc">هدف: تشخیص سرویس موردنیاز و مسیر مجاز ارتباط، به‌جای بازکردن همه پورت‌ها.</div><ol><li>از مستندات مدل دوربین و NVR، سرویس‌های واقعاً فعال را استخراج کن.</li><li>برای هر سرویس، پروتکل TCP یا UDP، پورت، مبدأ، مقصد و جهت آغاز ارتباط را ثبت کن.</li><li>برای نمونه، دسترسی مدیریتی HTTPS، استریم RTSP و پایش SNMP را جداگانه بررسی کن؛ شماره پورت را از تنظیمات همان دستگاه بردار.</li><li>از شبکه مدیریتی، دسترسی مجاز را آزمایش کن و از یک شبکه غیرمجاز، مسدودبودن همان سرویس را بسنج.</li><li>قواعد موقت آزمایش را حذف و فقط قواعد ضروری پروژه را نگه دار.</li></ol><p><b>معیار پذیرش:</b> هر قاعده فایروال یک سرویس، مبدأ و مقصد مشخص دارد؛ هیچ پورت صرفاً به دلیل رایج‌بودن، عمومی باز نمی‌ماند.</p>""",
            "#t59 .lab[1]" to """<div class="title">کارگاه انتخاب NVR — کنترل پهنای باند و ضبط</div><div class="desc">سناریو: ۱۶ دوربین با Bitrate بیشینه ۴Mbps به یک NVR متصل می‌شوند.</div><ol><li>مجموع جریان ورودی را حساب کن: <code>16 × 4 = 64 Mbps</code>.</li><li>برای این تمرین، ۲۵٪ حاشیه طراحی در نظر بگیر: ظرفیت هدف حدود <code>80 Mbps</code> می‌شود. این حاشیه یک فرض تمرین است، نه عدد ثابت برای همه پروژه‌ها.</li><li>عدد را با سقف پهنای باند ورودی NVR مقایسه کن؛ محدودیت Decode برای نمایش هم‌زمان را جداگانه بررسی کن.</li><li>همه دوربین‌ها را اضافه کن، ضبط را فعال کن و هم‌زمان Live View و بازپخش چند کانال را آزمایش کن.</li><li>پس از قطع و وصل کنترل‌شده شبکه، وضعیت ضبط و بازپخش فایل‌های ثبت‌شده را بررسی کن.</li></ol><p><b>معیار پذیرش:</b> ظرفیت ورودی و Decode از بار سناریو پشتیبانی کنند و ضبط واقعی با بازپخش موفق تأیید شود؛ نمایش تصویر زنده به‌تنهایی کافی نیست.</p>""",
            "#t65 .lab[1]" to """<div class="title">کارگاه پذیرش — آزمون سازگاری دوربین و NVR</div><div class="desc">هدف: ثبت نتیجه قابلیت‌های موردنیاز پیش از خرید یا تحویل پروژه.</div><ol><li>مدل، نسخه Firmware و پروفایل‌های اعلام‌شده دوربین و NVR را ثبت کن.</li><li>کشف دستگاه، افزودن با حساب اختصاصی و نمایش استریم اصلی و فرعی را آزمایش کن.</li><li>فقط قابلیت‌های موردنیاز پروژه را جداگانه بسنج: صدا، PTZ، رویداد، زمان و ضبط لبه‌ای؛ قابلیت ناموجود را «ناموفق» ثبت نکن، بلکه «پشتیبانی نمی‌شود/نیاز نیست» مشخص کن.</li><li>دوربین و NVR را یک‌بار راه‌اندازی مجدد کن و بازیابی اتصال و ادامه ضبط را بررسی کن.</li><li>نتیجه هر آزمون، نسخه Firmware و محدودیت باقی‌مانده را در صورت‌جلسه بنویس.</li></ol><p><b>معیار پذیرش:</b> تمام قابلیت‌های توافق‌شده در همان ترکیب مدل و Firmware آزموده و ثبت شده باشند. وجود نشان ONVIF یا نمایش تصویر، به‌تنهایی تأیید کامل سازگاری نیست.</p>""",
        )
        val expectedSteps = listOf(4, 5, 5, 5, 5)
        sources.forEachIndexed { index, (ref, html) ->
            val parsed = WorkshopContentParser.parse(sourceLab(ref, html))
            assertEquals(ref, expectedSteps[index], parsed.steps.size)
            assertTrue(parsed.title.isNotBlank())
            assertTrue(parsed.description.isNotBlank())
            assertTrue(parsed.acceptanceCriteria.single().contains("معیار پذیرش"))
        }
        assertTrue(WorkshopContentParser.parse(sourceLab(sources[3].first, sources[3].second)).steps.first().contains("64 Mbps"))
        assertTrue(WorkshopContentParser.parse(sourceLab(sources[4].first, sources[4].second)).steps.last().contains("Firmware"))
    }
}
