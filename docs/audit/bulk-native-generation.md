# تولید دسته‌ای محتوای Native

مسیر: `fixtureهای ممیزی‌شده → ContentFixtureReader (همان parser اپ) → tools/native-gen → content/chapterNN/*Pack.kt → NativeContentRegistry`

```bash
python3 tools/build_chapter_01.py
ORG_JSON_JAR=/path/to/org.json.jar python3 tools/generate_native_chapter_pack.py 1
```

- ابزار فقط زمان مهاجرت لازم است و جزو Build اپ نیست.
- فهرست packها در `NativeContentRegistry` دستی ثبت می‌شود.
- برای نوع بلوک ناشناخته، جدول خالی و کارگاهی که متنی خارج از فیلدهای typed داشته باشد متوقف می‌شود.
- فصل‌های ۱ تا ۶ تولید و آزمایش شده‌اند. برای فصل‌های دیگر، ورودی fixtureها و دستور build باید جداگانه بررسی شوند.
