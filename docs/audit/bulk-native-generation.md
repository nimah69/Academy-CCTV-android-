# تولید دسته‌ای محتوای Native

## مشکل مسیر درس‌به‌درس

مهاجرت دستی ~۳۸۳ موضوع مقیاس‌پذیر نیست. مسیر صحیح:

1. `source/source-index.json` → موتور `tools/content-migration/migrate.py`
2. خروجی typed → `tools/generate_native_chapter_pack.py`
3. فایل Kotlin تولیدشده → `NativeContentRegistry`
4. Runtime فقط از Registry می‌خواند (JSON فقط fallback فصل‌های مهاجرت‌نشده)

## ابزار

```bash
python tools/generate_native_chapter_pack.py --chapter 1 \
  --index source/source-index.json \
  --out app/src/main/java/ir/cctvacademy/nativeapp/content/ChapterOneNativePack.kt \
  --class-name ChapterOneNativePack \
  --pack-id chapter-01-all
```

همین دستور برای فصل‌های ۲…۲۸ با تغییر `--chapter` و نام کلاس تکرار می‌شود.

## وضعیت فصل ۱

- ۱۹ موضوع + ۳۰ آزمون در `ChapterOneNativePack`
- practice/lab body در این pass هنوز empty است (فقط ارجاع بلوک‌ها)
- جداول بزرگ و SVG به‌صورت `OmittedBlock` یا خلاصه callout

## گام بعدی مقیاس

1. اجرای generator برای فصل‌های ۲–۲۸
2. افزودن pass دوم برای practices/labs typed
3. پس از پوشش کافی: حذف خواندن JSON از Repository
