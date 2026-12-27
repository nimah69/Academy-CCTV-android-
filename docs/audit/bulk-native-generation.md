# تولید دسته‌ای محتوای Native (نه درس‌به‌درس)

## اصل

مهاجرت دستی ~۳۸۳ موضوع مقیاس‌پذیر نیست.

```
source-index.json
    → tools/content-migration/migrate.py
    → tools/generate_native_chapter_pack.py
    → ChapterXXNativePack*.kt
    → NativeContentRegistry
```

Runtime برای شناسه‌های ثبت‌شده فقط از Registry می‌خواند.

## وضعیت فصل ۱ (شاخه audit/native-migration-baseline)

| Pack | شناسه‌ها | نقش |
|------|---------|-----|
| `ChapterOneNativePackA` | t1,t2,t3,t10,t5 | ثبت‌شده |
| `ChapterOneNativePackB` | t6,t7,t381,t8,t382 | ثبت‌شده |
| `ChapterOneNativePackC` | t9,t11,t12,t137,t138 | ثبت‌شده |
| `ChapterOneNativePackD` | t13,t14,t15,t4 | ثبت‌شده |

**۱۹/۱۹ موضوع فصل ۱** در Registry هستند (بدون وابستگی Runtime به JSON برای این IDها).

متن بدنه فعلاً فشرده است؛ برای بازتولید کامل بلوک‌ها:

```bash
python tools/generate_native_chapter_pack.py --chapter 1 \
  --index source/source-index.json \
  --out app/src/main/java/ir/cctvacademy/nativeapp/content/ChapterOneNativePack.kt \
  --class-name ChapterOneNativePack \
  --pack-id chapter-01-all
```

سپس Registry را به یک pack واحد (یا A–D بازتولیدشده) وصل کن.

## مقیاس به کل دوره

```bash
for c in $(seq 1 28); do
  python tools/generate_native_chapter_pack.py --chapter "$c" \
    --out "app/src/main/java/ir/cctvacademy/nativeapp/content/Chapter${c}NativePack.kt"
done
```

Pass دوم: practices و labs typed.  
Pass سوم: حذف JSON از `NativeContentRepository` پس از پوشش کامل.
