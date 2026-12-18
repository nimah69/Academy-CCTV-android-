# آکادمی CCTV — نمونه اولیه Native اندروید

این شاخه نمونه ارزیابی معماری است؛ مهاجرت کامل محتوا انجام نشده و فایل مرجع HTML حذف یا تغییر داده نشده است.

## فناوری
Kotlin، Jetpack Compose، Material 3، Navigation Compose، Room، DataStore، RTL و ماژول app واحد.

## رفتار داده
- آزمون: انتخاب اول در همان صفحه قفل می‌شود؛ فقط aggregate درست/کل ذخیره می‌شود و پس از بارگذاری مجدد امکان پاسخ دوباره وجود دارد.
- تمرین: پنج نوع single، multi، numeric، order و spot؛ فقط نشانگر پاسخ‌داده‌شدن ذخیره می‌شود.
- چک‌لیست Ping مطابق آرایه واقعی JavaScript، ۱۷ مورد دارد و عمداً در Room ذخیره نمی‌شود.
- ماشین‌حساب Subnet، شبیه‌ساز Ping و جدول MAC بر اساس منطق HTML پیاده‌سازی شده‌اند.

## ساخت
Android Studio با JDK 17 و Android SDK 35. دستور CI: `gradle :app:assembleDebug :app:testDebugUnitTest`. GitHub Actions در Push به شاخه prototype، APK آزمایشی را Artifact می‌کند.

## محدودیت نمونه
این شاخه مهاجرت کامل ۳۹۲ موضوع، ۴۷۷ آزمون، ۴۰۰ تمرین یا ۵۴ آزمایشگاه نیست. عکس‌های اصلی HTML از URLهای Wikimedia دریافت می‌شوند؛ برای اجرای کاملاً آفلاین از اولین اجرا باید دارایی‌های تصویری بعداً در assets بسته‌بندی شوند.
