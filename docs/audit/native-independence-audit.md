# ممیزی استقلال Runtime و Build از HTML/JSON قدیمی

- مخزن: `nimah69/Academy-CCTV-android-`
- شاخه: `audit/native-migration-baseline`
- تاریخ به‌روزرسانی: ۲۰۲۶-۱۲-۲۸
- آخرین commit معماری استقلال: `17450fb2461f084c214f1a488fe2b95025fa7594`

## اصل غیرقابل‌مذاکره

```
Native Kotlin Content = Single Source of Truth
```

JSON و HTML قدیمی فقط منابع تاریخی برای تطبیق هستند. Runtime و Build نهایی نباید برای نمایش یا ساخت محتوا به آن‌ها وابسته باشند.

---

## پیشرفت اجرایی این نوبت

| کار | وضعیت |
|-----|--------|
| ماتریس وابستگی Runtime/Build | ثبت شد |
| سخت‌کردن `NativeContentRepository` (مسیر legacy صریح + فلگ `usedLegacyJsonFallback`) | انجام شد |
| تست قرارداد استقلال `NativeIndependenceContractTest` | اضافه شد |
| Workflow جدا `native-independence.yml` روی شاخه ممیزی | اضافه شد |
| مهاجرت درس‌های بیشتر فصل ۱ | هنوز ۲ از ۱۹ |
| حذف JSON از مسیر Runtime | انجام نشده (تا تکمیل محتوا ممنوع) |
| حذف build_chapter از android.yml روی main | انجام نشده (مرز شاخه رعایت شد) |

---

## ۱. وابستگی‌های Runtime (مسیر اجرا)

| مسیر فایل | کلاس / تابع | نوع وابستگی | کاربرد فعلی | اثر حذف | جایگزین بومی | تست لازم |
|-----------|-------------|-------------|-------------|---------|--------------|----------|
| `NativeContentRepository.kt` | `load()` | خواندن Assets JSON | fallback برای محتوای مهاجرت‌نشده | اکثر درس‌ها ناپدید می‌شوند | `NativeContentRegistry` کامل | APK بدون JSON + تست واحد |
| `ContentFixtureReader.kt` | `readBundle` و … | `JSONObject`/`JSONArray` | تبدیل JSON به مدل | از دست رفتن fallback | حذف پس از مهاجرت کامل | جست‌وجوی استاتیک `org.json` |
| `PackagedAppendixLoader.kt` | `load` | `.json` / `.json.gz` | پیوست‌های A–I | پیوست‌ها خالی | Native packs پیوست | تست بدون asset |
| `AppendixEContent.kt` / `InterviewQuestions.kt` | parse | JSON | E و H | از دست رفتن محتوا | Kotlin pack | parity |
| `FormCardPrintHtml.kt` | HTML تولیدی | چاپ فرم | چاپ از کار می‌افتد | Compose/PDF بومی | تست چاپ |
| `app/src/main/assets/*.json*` | دارایی | منبع فعلی | شکست بارگذاری | داده داخل packs | APK بدون این فایل‌ها |

### فلگ‌های جدید Runtime

- `NativeContentRepository.usedLegacyJsonFallback` — اگر `true` باشد، هنوز JSON خوانده شده است.
- `NativeContentRepository.nativeTopicIds` — شناسه‌هایی که از Kotlin آمده‌اند.

---

## ۲. وابستگی‌های Build و CI

| مسیر | نوع | وضعیت |
|------|-----|--------|
| `source/source-index.json` | ورودی مهاجرت | هنوز در مخزن |
| `tools/build_chapter_*.py` | تولید JSON فصل | هنوز در `android.yml` |
| `.github/workflows/android.yml` | CI اصلی (main) | وابسته به JSON |
| `.github/workflows/native-independence.yml` | CI قرارداد Native | **جدید** — بدون pipeline مهاجرت |

---

## ۳. معیار حذف وابستگی (پذیرش استقلال)

1. جست‌وجوی استاتیک برای `JSONObject`/`JSONArray` در مسیر محتوای آموزشی صفر (یا فقط کد موقتی علامت‌گذاری‌شده).
2. APK بدون `content-samples-v1.json` و `chapter-*-native.json` و `appendix-*-native.json.gz` کامل کار کند.
3. CI ساخت APK بدون `build_chapter_*.py`.
4. تمام فصل‌ها/پیوست‌ها/آزمون‌ها/تمرین‌ها/آزمایشگاه‌ها در Registry.
5. تست واحد + Instrumentation + آفلاین موفق.
6. حفظ داده کاربر پس از ارتقا.

---

## ۴. اولویت اجرای باقی‌مانده

1. مهاجرت ۱۷ درس باقی‌مانده فصل ۱ به packs Kotlin.
2. مهاجرت یک پیوست کامل (ترجیح: I یا F).
3. اتصال `native-independence.yml` به گزارش پوشش Registry.
4. پس از پوشش کافی: حذف خواندن JSON از Repository و Loaderها روی همین شاخه ممیزی.
5. فقط پس از تأیید معیارها و دستور صریح: حذف دارایی‌های قدیمی و اصلاح `android.yml` روی مسیر انتشار.

**این سند ادعا نمی‌کند مهاجرت کامل شده است.**
