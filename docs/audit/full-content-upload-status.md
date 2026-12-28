# وضعیت مهاجرت محتوای Native

## فصل‌های ۱ تا ۶

- ۸۰ موضوع، ۱۰۹ آزمون، ۵۷ تمرین و ۲۵ آزمایشگاه (داده و کنترل‌ها) در `content/chapter01..06/` و ثبت‌شده در Registry.
- ۵ آزمایشگاه کارگاهی این فصل‌ها مدل typed (`WorkshopContent`) دارند و HTML ندارند.
- برابری بلوک‌به‌بلوک با fixtureها در `NativeLessonParityTest`؛ `safeRawHtml` عمداً منتقل نمی‌شود.
- بلوک‌های تصویر و حرکت مثل قبل `OmittedBlock` هستند.

## باقی‌مانده

- فصل‌های ۷ تا ۲۸ و پیوست‌ها هنوز از JSON داخل Assets خوانده می‌شوند.
- `NativeContentRepository` هنوز همهٔ JSONها، از جمله فصل‌های ۱ تا ۶، را بارگذاری می‌کند؛ نسخهٔ Kotlin اولویت دارد.
- آزمایشگاه‌های کارگاهی فصل‌های مهاجرت‌نشده (اگر باشند) هنوز از HTML ساخته می‌شوند (`WorkshopContentParser`).
- Build اصلی (`android.yml`) هنوز به `source-index.json` وابسته است.
