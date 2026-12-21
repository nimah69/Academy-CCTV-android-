# بسته مهاجرت پیوست ح (apH)

این بسته شامل فایل‌های منبع‌محور پیوست ح است؛ هنوز به‌تنهایی یک Commit کامل و قابل Build نیست.

## مسیر فایل‌ها
- `app/src/main/assets/appendix-h-interview-native.json.gz` — بانک ۴۰۸ سؤال و پاسخ
- `app/src/main/java/ir/cctvacademy/nativeapp/content/InterviewQuestions.kt` — مدل، loader و جست‌وجو
- `app/src/main/java/ir/cctvacademy/nativeapp/ui/InterviewQuestionsScreen.kt` — صفحه Compose
- `app/src/test/java/ir/cctvacademy/nativeapp/content/AppendixHAssetTest.kt` — تست JVM
- `tools/build_appendix_h.py` — بازتولید asset از HTML مرجع
- `tools/validate_appendix_h.py` — اعتبارسنجی asset

## کارهای اتصال که هنوز باید در مخزن انجام شوند
1. در `AcademyApp.kt`، کلید `apH` را به `packagedAppendixAssets` اضافه کنید تا AppendixScreen فعلی asset را بارگذاری کند؛ این renderer عمومی برای بلوک‌های Appendix است و صفحه اختصاصی Compose در این بسته هنوز به Navigation متصل نشده است.
2. اگر قرار است صفحه اختصاصی استفاده شود، route مستقلی مانند `appendix-h-interview` و ورودی دسترسی از فهرست پیوست‌ها لازم است؛ قبل از آن باید منبع فهرست پیوست‌ها و UX فعلی بررسی شود. مسیر حدسی را اضافه نکنید.
3. در `.github/workflows/android.yml`، پیش از Build این دو گام را اضافه کنید:
   - نصب `json5==0.9.25` و اجرای `python tools/validate_appendix_h.py app/src/main/assets/appendix-h-interview-native.json.gz`
   - اعتبارسنجی فقط به فایل موجود نیاز دارد؛ builder برای CI ضروری نیست.
4. در `docs/APPENDIX_MIGRATION_AUDIT.md` و `PROJECT_GUIDE.md` وضعیت را پس از اتصال و اجرای CI ثبت کنید.

## منبع و راستی‌آزمایی
- HTML مرجع SHA-256: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`
- آرایه `INTERVIEW` SHA-256: `0f9c89c63b82666e65c1f3222a4f67858b8abfed551d15c6407fde08ef029313`
- asset SHA-256: `d2328c8e2d07b9e4be96c527dc1f28bf19c617cecee1fb6b645f2ffba34d2c88`
- محتوای asset: ۴۰۸ سؤال، ۲۶ فصل، ۳۷۵ شناسه موضوع.
- builder به `json5` نیاز دارد.

اعتبارسنجی محلی قبلاً موفق بوده است؛ این بسته هنوز در شاخه GitHub کامیت یا در Android build آزمایش نشده است.
