# وضعیت مهاجرت محتوای Native

## فصل ۱

- ۱۹ موضوع، ۳۰ آزمون، ۱۳ تمرین و ۷ آزمایشگاه (داده و کنترل‌ها) در `content/chapter01/` و ثبت‌شده در Registry.
- برابری بلوک‌به‌بلوک با fixtureها در `NativeLessonParityTest`؛ `safeRawHtml` عمداً منتقل نمی‌شود.
- بلوک‌های تصویر و حرکت مثل قبل `OmittedBlock` هستند.

## باقی‌مانده

- فصل‌های ۲ تا ۲۸ و پیوست‌ها هنوز از JSON داخل Assets خوانده می‌شوند.
- `NativeContentRepository` هنوز همهٔ JSONها، از جمله فصل ۱، را بارگذاری می‌کند؛ نسخهٔ Kotlin اولویت دارد.
- آزمایشگاه‌های کارگاهی هنوز از HTML ساخته می‌شوند (`WorkshopContentParser`).
- Build اصلی (`android.yml`) هنوز به `source-index.json` وابسته است.
