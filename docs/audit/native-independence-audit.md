# ممیزی استقلال Runtime و Build از HTML/JSON قدیمی

- مخزن: `nimah69/Academy-CCTV-android-`
- شاخه: `audit/native-migration-baseline`
- تاریخ: ۲۰۲۶-۱۲-۲۸
- نوع بررسی: خواندن کد و ساختار؛ بدون حذف فایل قدیمی و بدون تغییر main

## اصل غیرقابل‌مذاکره

```
Native Kotlin Content = Single Source of Truth
```

JSON و HTML قدیمی فقط منابع تاریخی برای تطبیق هستند. Runtime و Build نهایی نباید برای نمایش یا ساخت محتوا به آن‌ها وابسته باشند.

---

## ۱. وابستگی‌های Runtime (مسیر اجرا)

| مسیر فایل | کلاس / تابع | نوع وابستگی | کاربرد فعلی | اثر حذف | جایگزین بومی | تست لازم |
|-----------|-------------|-------------|'-------------|---------|--------------|----------|
| `app/.../content/NativeContentRepository.kt` | `load()` | خواندن Assets JSON | بارگذاری `content-samples-v1.json` و `chapter-*-native.json` | اکثر درس‌ها ناپدید می‌شوند | `NativeContentRegistry` + packs کامل | تست بدون حضور فایل‌های JSON در Assets |
| `app/.../content/ContentFixtureReader.kt` | `readBundle`, `readTopics`, ... | `JSONObject` / `JSONArray` | تبدیل JSON به مدل Kotlin | از دست رفتن مسیر fallback | حذف پس از مهاجرت کامل فصل‌ها | جست‌وجوی استاتیک برای `org.json` |
| `app/.../content/PackagedAppendixLoader.kt` | `load`, `loadFirstValid` | خواندن `.json` / `.json.gz` | بارگذاری پیوست‌های A–I | پیوست‌ها خالی می‌شوند | `NativeContentPack` برای هر پیوست | تست بارگذاری بدون asset JSON |
| `app/.../content/AppendixEContent.kt` | parse مستقیم | JSON | مدل اختصاصی پیوست E | از دست رفتن چالش‌های عملیاتی | Kotlin typed pack | parity با تعداد چالش‌ها |
| `app/.../content/InterviewQuestions.kt` | parse مستقیم | JSON | پیوست H | از دست رفتن بانک مصاحبه | Kotlin typed pack | parity سوالات |
| `app/.../content/FormCardPrintHtml.kt` | تولید HTML | HTML تولیدی | چاپ فرم | چاپ از کار می‌افتد | Compose Print / PDF بومی | تست خروجی چاپ بدون WebView |
| `app/src/main/assets/*.json*` | دارایی‌ها | فایل JSON | منبع فعلی اکثر محتوا | شکست بارگذاری | داده داخل packs Kotlin | APK بدون این فایل‌ها |

### وضعیت فعلی Native Registry

- فایل: `NativeContentRegistry.kt`
- بسته‌های ثبت‌شده: ۲ (`ChapterOneLessonOnePack`, `ChapterOneLessonTwoPack`)
- درس‌های مهاجرت‌شده: `t1`, `t2`
- رفتار Repository: Native اولویت دارد؛ شناسه‌های مهاجرت‌نشده از JSON می‌آیند

---

## ۲. وابستگی‌های Build و CI

| مسیر | نوع | کاربرد | اثر حذف | جایگزین |
|------|-----|--------|---------|----------|
| `source/source-index.json` (~۸٫۵ MB) | ورودی مهاجرت | تولید فصل‌ها و Fixture | اسکریپت‌های build شکست می‌خورند | Exporter یک‌طرفه از Registry |
| `tools/build_chapter_*.py` | تولید محتوا | ساخت JSON فصل‌ها قبل از Gradle | فصل‌های تولیدشده غایب می‌شوند | حذف از مسیر Build APK |
| `tools/build_chapters.py` | تولید محتوا | تجمیع فصل‌ها | همان | همان |
| `tools/validate_*.py` | اعتبارسنجی JSON | چک Schema و پیوست‌ها | Job اعتبارسنجی شکست می‌خورد | تست‌های Kotlin روی Registry |
| `.github/workflows/android.yml` | CI | اجرای اسکریپت‌های تولید و validate قبل از Gradle | Build فعلی متوقف می‌شود | Job جدا برای ممیزی تاریخی + Build خالص Native |
| `tools/content-migration/` | ابزار مهاجرت | استخراج از منبع قدیمی | فقط ابزار تاریخی | نگه‌داری اختیاری خارج از مسیر APK |

### شواهد CI (android.yml)

قبل از Gradle این مراحل اجباری‌اند:

1. `python tools/build_chapter_01.py` … `build_chapter_28_afta.py`
2. `validate_native_fixture.py` روی `content-samples-v1.json`
3. validate روی تمام appendix-*-native.json.gz

این یعنی حتی اگر Runtime را کامل Native کنیم، بدون اصلاح CI، Build همچنان به JSON وابسته است.

---

## ۳. وابستگی‌های تست

| مسیر | وابستگی | وضعیت |
|------|----------|--------|
| `app/src/test/.../NativeContentRegistryTest.kt` | ندارد (Registry) | اضافه‌شده؛ اجرا نشده |
| `app/src/test/.../NativeLessonParityTest.kt` | مقایسه با Parser JSON | اضافه‌شده؛ اجرا نشده |
| `app/src/androidTest/...` | Fixture و جریان UI | نیاز به بررسی پس از مهاجرت بیشتر |

---

## ۴. آنچه هنوز HTML/JSON نیست اما باید تعیین تکلیف شود

| مورد | وضعیت | تصمیم پیشنهادی |
|------|--------|----------------|
| `FormCardPrintHtml.kt` | HTML تولیدی برای چاپ | جایگزینی با Compose Print یا PDF بومی |
| `safeRawHtml` در مدل‌ها | فیلد باقی‌مانده از دوران HTML | فقط برای ردپای تاریخی؛ Runtime نباید رندر کند |
| `OmittedBlock` | صریح برای رسانه/شکل حذف‌شده | تا تأمین asset بومی نگه داشته شود |
| تصاویر در `Pics/` | WebP محلی | مجاز؛ وابستگی شبکه ندارد |

---

## ۵. معیار حذف وابستگی (پذیرش استقلال)

استقلال فقط وقتی تأیید می‌شود که **همه** موارد زیر برقرار باشند:

1. جست‌وجوی استاتیک در `app/src/main` برای `JSONObject`، `JSONArray`، `org.json` در مسیر محتوای آموزشی صفر باشد (به‌جز کد موقتی صریحاً علامت‌گذاری‌شده).
2. APK بدون فایل‌های `content-samples-v1.json` و `chapter-*-native.json` و `appendix-*-native.json.gz` قابل اجرا باشد.
3. CI بدون اجرای `build_chapter_*.py` و validateهای JSON قدیمی، APK بسازد.
4. تمام فصل‌ها، پیوست‌ها، آزمون‌ها، تمرین‌ها، آزمایشگاه‌ها و جداول در Registry باشند.
5. تست واحد + Instrumentation + آزمون آفلاین موفق باشند.
6. داده کاربر (Room/DataStore) پس از ارتقا حفظ شود.

---

## ۶. وضعیت پیشرفت (۲۰۲۶-۱۲-۲۸)

| حوزه | وضعیت |
|------|--------|
| قرارداد Native Pack + Registry | پیاده‌سازی‌شده |
| ادغام اولویت‌دار Native | پیاده‌سازی‌شده |
| درس‌های مهاجرت‌شده | ۲ از ~۳۸۳ |
| پیوست‌های مهاجرت‌شده به Kotlin خالص | ۰ از ۹ (E و H مدل اختصاصی دارند اما هنوز JSON می‌خوانند) |
| حذف JSON از Runtime | انجام نشده |
| حذف JSON از CI Build path | انجام نشده |
| اجرای تست Gradle روی این شاخه | انجام نشده |

---

## ۷. گام‌های فوری بعدی (ترتیب پیشنهادی)

1. مهاجرت بقیه ۱۹ درس فصل ۱ به packs Kotlin.
2. مهاجرت یک پیوست کامل (ترجیحاً I یا F به‌خاطر حجم کمتر) به Native Pack.
3. افزودن تست «بارگذاری بدون JSON» که با خالی‌کردن اجباری مسیر Assets شکست بخورد مگر Registry کامل باشد.
4. جدا کردن Job CI مهاجرت تاریخی از Job ساخت APK.
5. پس از تکمیل فصل‌ها و پیوست‌ها: حذف خواندن JSON از Repository و Loaderها.

---

**این سند ادعا نمی‌کند مهاجرت کامل شده است.** فقط نقشه وابستگی‌های قابل مشاهده و معیار حذف آن‌ها را ثبت می‌کند.
