# وضعیت آپلود متن کامل فصل ۱

هدف: انتقال **متن کامل** هر موضوع به Kotlin بدون خلاصه و بدون وابستگی Runtime به JSON برای IDهای مهاجرت‌شده.

## انجام‌شده روی شاخه `audit/native-migration-baseline`

| Pack | موضوع | وضعیت |
|------|--------|--------|
| `ChapterOneTopic_t2Pack` | LAN و WAN | **متن کامل آپلود شد** |
| `ChapterOneTopic_t10Pack` | MAC Address | **متن کامل آپلود شد** |
| بقیه ۱۷ موضوع فصل ۱ | — | تولید کامل شد؛ در صف آپلود |

## فایل محلی آماده

تمام ۱۹ pack کامل (بلوک‌ها + آزمون + تمرین) تولید شده‌اند:

- مسیر تولید: از `source/source-index.json` + `tools/content-migration/migrate.py`
- آرشیو: در محیط کار `chapter1_full_native_packs.zip`

## Registry

فعلاً فقط packهای آپلودشده ثبت می‌شوند تا Build نشکند.
با هر آپلود موفق، همان pack به `NativeContentRegistry` اضافه می‌شود.

## وابستگی JSON

برای IDهای داخل Registry → Runtime از Kotlin می‌خواند (اولویت Native).
برای بقیه → هنوز fallback JSON (موقت تا اتمام آپلود).
