# فاز ۲ — مدل محتوای Native و نمونه اعتبارسنجی‌شده

## ۱. محدوده و مبنای نسخه

- مخزن: `nimah69/Academy-CCTV-android-`
- شاخه: `prototype/native-compose-phase1`
- Commit مبنا و HEAD تأییدشده پیش از تغییر: `5a39d5c94205d016b68e8e203fea9c2e6050f4ac`
- SHA-256 فایل HTML: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`
- JSON ممیزی: `source-index.json`، ریشه شامل `source`, `counts`, `chapters`, `topics`, `appendices`, `quizzes`, `practice_banks`, `practices`, `labs`, `case_scenarios`, `internal_links`, `scripts`, `media_inventory`, `storage_keys` و `duplicate_html_ids` است.

این فاز فقط مدل، قرارداد Schema و نمونه محدود را اضافه می‌کند. هیچ‌یک از ۳۸۳ موضوع، ۴۷۷ سؤال، ۴۰۰ تمرین یا ۵۴ آزمایشگاه به‌صورت کامل وارد برنامه نشده‌اند. UI فعلی، Room فعلی، فایل HTML اصلی و بسته ممیزی دست‌نخورده می‌مانند.

## ۲. یافته‌های واقعی که روی طراحی اثر می‌گذارند

| موجودیت | مقدار ثبت‌شده در JSON | نکته مدل‌سازی |
|---|---:|---|
| فصل‌های آموزشی | ۲۷ | از `counts.chapters` |
| گروه‌های ناوبری | ۲۸ | ۲۷ فصل + گروه «پیوست‌های تکمیلی»؛ این دو عدد یکی نیستند |
| موضوع‌ها | ۳۸۳ | `html_id` کلید مبدأ مانند `t14` است |
| پیوست‌ها | ۹ | `html_id` مانند `apA` |
| شماره آموزشی | ۳۷۵ موضوع دارای شماره | `learning_number` مستقل از `html_id`؛ ۸ موضوع بدون شماره |
| آزمون‌های موضوعی | ۴۷۷ | بدون `source_html_id`؛ دارای `source_ref` و ordinal در موضوع |
| تمرین‌های بانک | ۴۰۰ در ۸ بانک | `id` مستقل تمرین، `t` شماره آموزشی موضوع است |
| آزمایشگاه/کارگاه | ۵۴ | بدون شناسه HTML مستقل؛ `source_ref` و ordinal مبدأ |
| سناریوها | ۱۴۱ | همگی به `apE` متصل‌اند |
| ارجاع داخلی | ۷۳۴ | هدف‌ها در ممیزی فعلی شکسته نیستند |
| جدول / SVG / تصویر | ۹۹ / ۳۰۵ / ۴۶ | ۴۶ تصویر فعلی URL خارجی دارند و در محتوای Native به Placeholder تبدیل می‌شوند |

سه دسته آزمایشگاه در مبدأ دقیقاً این‌ها هستند: `html_controls` (۳۷)، `javascript_generated` (۱۲) و `workshop` (۵). دسته‌بندی نباید به یک نوع «فرم» تقلیل پیدا کند.

## ۳. اصول هویت و ردیابی

1. `topic.id` در Native برابر شناسه پایدار HTML مانند `t14` است؛ `source_html_id` همان مقدار مبدأ را جداگانه نگه می‌دارد.
2. `learning_number=17` برای `t14` یک فیلد مستقل است؛ جست‌وجو/ارجاع با شماره آموزشی نباید کلید اصلی Room یا کلید موضوع باشد.
3. شناسه‌های آزمون و آزمایشگاه از `source_ref` پایدار ساخته می‌شوند: `quiz:<16 hex>` و `lab:<16 hex>`، با SHA-256 و ۱۶ رقم اول. `source_html_id` آن‌ها null باقی می‌ماند.
4. شناسه تمرین HTML در فیلد `source_practice_id` حفظ می‌شود؛ `native_id` از آن به‌صورت `practice:<source id>` ساخته می‌شود. شناسه تمرین با شماره موضوع اشتباه نمی‌شود.
5. شناسه بلوک بدون ID HTML از `topicHtmlId + sourcePath + rawHtmlSha256` مشتق می‌شود. `source_path` ترتیب DOM را حفظ می‌کند؛ `order` عدد محلی همان سطح است.
6. هر بلوک `source_ref`, `source_html_id`, `raw_sha256` و در صورت مجاز بودن `safe_raw_html` دارد. Hash از HTML خام پیش از پالایش گرفته می‌شود؛ Snapshot داخل اپ، URL خارجی و event handler ندارد.

## ۴. نمودار ارتباط موجودیت‌ها

```mermaid
erDiagram
    CHAPTER_GROUP ||--o{ TOPIC : contains
    TOPIC ||--o{ CONTENT_BLOCK : renders_in_order
    TOPIC ||--o{ QUIZ : owns
    TOPIC ||--o{ LAB : owns
    TOPIC ||--o{ PRACTICE : linked_by_learning_number
    APPENDIX ||--o{ CASE_SCENARIO : contains
    TOPIC ||--o{ INTERNAL_REFERENCE : source
    CONTENT_BLOCK }o--|| QUIZ : references
    CONTENT_BLOCK }o--|| LAB : references
    CONTENT_BLOCK }o--|| PRACTICE : references
    CONTENT_BLOCK }o--|| MEDIA_ASSET : may_reference
```

`PRACTICE` به موضوع از طریق `source_topic_learning_number` نگاشت می‌شود و در زمان ساخت Bundle به `topicId` resolve می‌شود. ارتباط از طریق `t` در JSON، نه از روی حدس نام شناسه تمرین.

## ۵. قرارداد داده

قرارداد کامل ماشین‌خوان در `docs/content-schema-v1.json` است. نمونه محدود واقعی در `app/src/main/assets/content-samples-v1.json` قرار دارد.

### ۵.۱ محتوای موضوع و بلوک‌ها

هر موضوع یک `blocks[]` مرتب دارد. مدل Kotlin در `content/ContentModel.kt` مستقل از Compose است و این خانواده‌ها را تعریف می‌کند:

- `HeadingBlock`، `ParagraphBlock`، `TableBlock`، `CodeBlock`، `FormulaBlock`
- `CalloutBlock` با سبک‌های `ALERT`, `TIP`, `TRAP`, `EXAMPLE`, `NOTE`, `SOURCE_TEXT`, `SECTION`, `DISCLOSURE`
- `ListBlock`, `DiagramBlock`, `ImagePlaceholderBlock`
- `QuizBlock`, `PracticeBlock`, `LabBlock`
- `ContainerBlock`, `OmittedBlock`, `UnknownHtmlBlock` برای ساختارهای هنوز طبقه‌بندی‌نشده

بلوک `h2` عنوان موضوع را با نقش `topic_title` نگه می‌دارد؛ Renderer باید همان عنوان صفحه را استفاده کند و آن را دوباره در بدنه چاپ نکند. کد Inline در Snapshot امن HTML والد حفظ می‌شود و Renderer پاراگراف باید آن را به spanهای متنی/کدی تبدیل کند.

### ۵.۲ سؤال چهارگزینه‌ای

فیلدهای JSON: `source_ref`, `source_html_id`, `topic_html_id`, `ordinal_in_topic`, `question`, `options`, `correct_option_indexes`, `explanation`, `content_html`.

در مبدأ هر ۴۷۷ سؤال چهار گزینه و دقیقاً یک پاسخ صحیح دارند. شناسه Native از `source_ref` مشتق می‌شود. `content_html` برای hash و ردیابی نگه داشته می‌شود؛ پاسخ تشریحی و گزینه‌ها داده ساختاریافته‌اند.

### ۵.۳ تمرین‌های بانک

نگاشت دقیق فیلدهای فشرده JSON:

| JSON | مدل Native | معنا / قاعده |
|---|---|---|
| `bank` | `bankNumber` | شماره بانک (۱ تا ۸) |
| `id` | `sourcePracticeId` | شناسه یکتای تمرین مبدأ، مانند `p7-3` |
| `t` | `sourceTopicLearningNumber` | شماره آموزشی موضوع، نه HTML ID |
| `l` | `level` | سطح ۱ تا ۳ طبق آرایه `LV` در اسکریپت مبدأ |
| `y` | `PracticeType` | `single`, `multi`, `numeric`, `order`, `spot` |
| `h` | `title` | عنوان تمرین |
| `q` | `prompt` | متن پرسش |
| `o` | `options` | گزینه‌ها؛ برای numeric تهی و برای spot آرایه خالی |
| `a` | `PracticeAnswer` | عدد گزینه، آرایه اندیس‌ها، مقدار عددی یا کلید ناحیه |
| `w` | `explanation` | بازخورد/توضیح پاسخ صحیح |
| `x` | `commonError` | خطای رایج |
| `s` | `safetyNote` | هشدار ایمنی؛ رشته خالی نیز عیناً حفظ شود |
| `e` | `numericRule` | در numeric آرایه `[tolerance, unit]`؛ در نمونه p7-3 برابر `[0, "آدرس"]`؛ برای سایر انواع مقدار خام صفر است |
| `g` | `spotSvg` | SVG تعاملی ثابت تمرین spot؛ با `data-k` ناحیه‌ها |
| `ga` | `uninterpretedSourceFields.ga` | معنا در ممیزی فعلی تعیین نشده؛ بدون تفسیر نگه داشته می‌شود |

`PracticeAnswer` یک Union است: `Single`, `Multiple`, `Numeric`, `Ordered`, `Spot`. به این ترتیب رشته پاسخ spot به عدد یا index تبدیل نمی‌شود.

### ۵.۴ آزمایشگاه‌ها

| دسته | ساختار مبدأ | مدل Native |
|---|---|---|
| `html_controls` | input/select/button واقعی با ID و مقدار پیش‌فرض | `LabControl`، گزینه‌های Select و `safeRawHtml` |
| `javascript_generated` | ظرف‌های mount خالی؛ کنترل‌ها و داده‌ها را JS می‌سازد | `dynamicMountIds` + ارجاع و Hash اسکریپت مبدأ؛ منطق باید بعداً Native بازنویسی شود، JS در WebView اجرا نمی‌شود |
| `workshop` | دستورالعمل، فهرست گام‌ها و معیار پذیرش | بلوک‌های متن/فهرست و Renderer کارگاه؛ موتور ورودی تعاملی فرض نمی‌شود |

برای آزمایشگاه‌های بدون `source_html_id`، `source_ref` مانند `#t14 .lab[1]` حفظ و شناسه Native قطعی تولید می‌شود.

### ۵.۵ رسانه و حرکت

- تصویر خارجی: مدل فقط `alt`, `caption`, `source_ref`, hash و وضعیت `awaiting_local_asset` دارد؛ هیچ `src`, URL یا لینک منبع تصویری در Fixture وارد نمی‌شود.
- SVG ثابت: `svg_markup` به‌صورت رشته محلی حفظ می‌شود؛ namespace استاندارد SVG به معنی درخواست شبکه نیست.
- Motion: بلوک‌های `.motion` در Fixture با `OmittedBlock` و hash مبدأ ثبت می‌شوند؛ markup متحرک وارد اپ نمی‌شود.
- SVG تمرین spot با hotspotهای `data-k` حفظ می‌شود؛ Renderer باید hit-area واقعی هر ناحیه را از هندسه SVG بسازد، نه از تقسیم حدسی عرض Canvas.

## ۶. نگاشت LocalStorage و محل ذخیره‌سازی

JSON ممیزی سه کلید زیر را ثبت کرده است:

| کلید مبدأ | ساختار/رفتار واقعی | مقصد پیشنهادی |
|---|---|---|
| `cctvAcademyProgress.v1` | `v`: آرایه شناسه‌های موضوع بازدیدشده؛ `l`: آخرین موضوع؛ `t`: `dark`/`light` | Room برای عضویت پیشرفت و آخرین موضوع؛ DataStore برای پوسته |
| `cctvAcademyQuizProgress.v1` | کلید هر موضوع با `{correct,total}`؛ پاسخ منفرد سؤال ذخیره نمی‌شود | Room `quiz_progress` با همان شمارنده‌های تجمعی |
| `cctvAcademyUX.v1` | `c`: وضعیت جمع/باز بودن Sidebar دسکتاپ؛ باز بودن Drawer موبایل پایدار نیست | DataStore فقط برای وضعیت collapse دسکتاپ |

**اصلاح مهم ممیزی:** جست‌وجوی مستقیم تمام اسکریپت‌های HTML یک کلید چهارم واقعی را نیز نشان داد: `cctvAcademyPractice.v1`. این کلید در `storage_keys` فعلی JSON ثبت نشده، چون استخراج‌گر فقط شکل‌های خاص اعلان متغیر را می‌خواند. اسکریپت تمرین آن را به صورت `K='cctvAcademyPractice.v1'` در یک اعلان چندمتغیره تعریف می‌کند. مقدار ذخیره‌شده `answered` است و برای هر `practice.id` فقط boolean درست/نادرست نگه می‌دارد؛ پاسخ خام کاربر ذخیره نمی‌شود. این مورد باید در ممیزی انتقال داده و مهاجرت فاز ذخیره‌سازی لحاظ شود.

### وضعیت Room فعلی و سازگاری

Room فعلی نسخه ۲ و Entityهای `topic_progress(topicId, visited, updatedAt)`, `quiz_progress(topicId, correct, total)`, `practice_progress(practiceId, answered, correct)` را دارد. Migration `1_2` ستون `correct` را به جدول تمرین اضافه می‌کند. در فاز ۲ هیچ Entity، نسخه DB یا Migration تغییر داده نمی‌شود.

- `topic_progress`: عضویت `v` را می‌تواند نگه دارد؛ برای حفظ دقیق `l` بهتر است در فاز ذخیره‌سازی یک رکورد کوچک `user_state.last_topic_id` افزوده شود، نه اینکه زمان جعلی در `updatedAt` قرار داده شود.
- `quiz_progress`: با `{correct,total}` مبدأ هم‌معناست؛ انتخاب سؤال ذخیره نشود.
- `practice_progress`: شناسه و boolean نتیجه را نگه دارد؛ متن پاسخ کاربر ذخیره نشود.
- `academy_settings` DataStore فعلی فقط `dark_mode` دارد؛ افزودن `sidebar_collapsed` و انتقال `t`/`c` باید در فاز ذخیره‌سازی با حفظ مقدار پیش‌فرض و تنظیمات موجود انجام شود.
- آزمایشگاه‌ها و چک‌لیست‌های غیرماندگار در حافظه بمانند؛ وضعیت آن‌ها را بدون وجود کلید مبدأ پایدار نکنیم.
- داده‌های محتوایی immutable در فایل‌های assets/JSON ساختاریافته نسخه‌دار قرار گیرند، نه در Room.

## ۷. نمونه واقعی و تطبیق با Native فعلی

Fixture چهار موضوع درخواست‌شده (۵۲ بلوک سطح اول و ۱۷۳ بلوک با احتساب زیر‌بلوک‌ها)، هفت سؤال وابسته به آن‌ها، پنج نمونه آزمایشگاه (سه آزمایشگاه از همین موضوع‌ها + یک نمونه JS-generated از t15 + یک کارگاه از t34) و دو تمرین بانک را دارد. اضافه‌کردن دو نمونه آزمایشگاه خارج از چهار موضوع فقط برای پوشش سه نوع آزمایشگاه است؛ محتوای کامل t15 یا t34 وارد Fixture نشده است.

| نمونه | آنچه از مبدأ استخراج شد | Renderer لازم | وضعیت Native موجود / شکاف |
|---|---|---|---|
| `t1` — شبکه چیست | عنوان، دیاگرام SVG ثابت، متن منبع PDF، calloutها، بخش‌های داخلی، دو QuizBlock، ExampleBlock | عنوان، SVG، متن/کال‌اوت، لیست/مثال، آزمون | در فهرست شش TopicRef فعلی نیست؛ نمونه واقعی جدید برای سنجش مدل است |
| `t14` — Ping | پیش‌نیاز و ارجاع داخلی، متن PDF، callout، بلوک Motion حذف‌شده، آزمایشگاه Ping با ۳ کنترل، QuizBlock، بخش و مثال | پیش‌نیاز/لینک داخلی، متن، Lab form، Quiz | منطق `simulatePing` در Native موجود است؛ ترتیب محتوای HTML و Motion هنوز Renderer عمومی ندارند |
| `t109` — انواع بدنه | سه ImagePlaceholder، متن، ExampleBlock با جدول، TrapBlock، Motion حذف‌شده، آزمایشگاه ۴ کنترل، QuizBlock و بخش‌های تکمیلی | Placeholder، جدول، کال‌اوت، Lab، Quiz | Native برای این موضوع صفحه اختصاصی دارد؛ متن hard-coded و اجزای جدا (`CameraBodyTable`, `SvgPanel`, `BodyTypeLab`) دارد، نه مدل بلوکی عمومی |
| `t382` — Router | callout، ExampleBlock شامل جدول و کد inline و فهرست، سه TrapBlock، بخش امنیتی، سه QuizBlock، آزمایشگاه با ۴ کنترل، هفت ارجاع | مثال تو‌در‌تو، جدول، کد inline، فهرست، ارجاع، Lab، Quiz | شناسه موضوع در SeedData هست؛ این Fixture ترتیب و روابط HTML را ساختاری می‌کند؛ Renderer عمومی و نگاشت همه بلوک‌ها هنوز پیاده نشده |
| تمرین `p7-3` | numeric، پاسخ ۳۰، tolerance صفر، واحد «آدرس»، سطح ۲، موضوع با شماره آموزشی ۷ | NumericPracticeRenderer | نمونه در SeedData فعلی وجود دارد؛ مدل جدید قاعده عددی را صریح‌تر می‌کند |
| تمرین `p331-702` | spot، پاسخ `D`، SVG با ۴ ناحیه A–D و توضیح | SpotPracticeRenderer با hit-test ناحیه‌ای | SeedData فعلی نمونه دارد اما `CoaxDiagram` با Canvas تقریبی و تقسیم عرض کار می‌کند؛ باید بعداً با هندسه واقعی SVG/hotspot جایگزین شود |

**نکته نگاشت spot:** مقدار `t=331` شماره آموزشی است و در Index به HTML ID `t330` نگاشت می‌شود؛ شناسه تمرین `p331-702` شناسه موضوع یا HTML ID نیست.

### پوشش بلوک در چهار نمونه

- `t1`: ۱ دیاگرام SVG ثابت؛ ۲ آزمون؛ بلوک‌های متنی/کال‌اوت/بخش/مثال.
- `t14`: ۱ آزمایشگاه HTML-controls و ۱ آزمون؛ Motion به‌صورت omitted ثبت شد.
- `t109`: ۳ Placeholder تصویر؛ ۱ جدول؛ ۱ آزمایشگاه HTML-controls و ۱ آزمون؛ Motion حذف شد.
- `t382`: ۱ جدول تو‌در‌تو در ExampleBlock؛ ۳ آزمون؛ ۱ آزمایشگاه HTML-controls و ۷ ارجاع داخلی.
- هیچ فرمول مستقل یا CodeBlock سطح‌بالا در این چهار نمونه انتخابی مشاهده نشد؛ مدل برای آن‌ها تعریف دارد، اما نمونه واقعی از موضوع دیگری باید در فاز انتقال اضافه شود. کدهای inline داخل HTML والد حفظ شده‌اند.
- محتوا به‌عنوان `safe_raw_html` برای تطبیق نگه داشته می‌شود؛ این رشته مستقیماً در WebView اجرا یا نمایش داده نمی‌شود.

## ۸. ساختار فایل پیشنهادی برای انتقال کامل

```text
app/src/main/
  assets/content/
    manifest-v1.json
    navigation-v1.json
    chapters/chapter-01.json ... chapter-27.json
    appendices/appendix-apA.json ... appendix-apI.json
    quizzes/quiz-bank-v1.json
    practices/practice-bank-01.json ... practice-bank-08.json
    labs/lab-catalog-v1.json
    scenarios/appendix-apE-scenarios.json
    references/internal-links-v1.json
    media/svg/<stable-id>.svg
```

در فاز انتقال، هر فایل batch با `sourceHtmlSha256`, `schemaVersion`, `sourceRef` و شمارنده رکوردهای همان batch ساخته می‌شود. تصاویر در فایل asset قرار نمی‌گیرند؛ Placeholder باقی می‌ماند. SVG ثابت فقط پس از پالایش و تست نمایش آفلاین در فایل محلی قرار می‌گیرد. اسکریپت‌های JS مبدأ فقط برای تحلیل رفتار و استخراج منطق استفاده می‌شوند و به‌عنوان کد اجرایی اپ وارد نمی‌شوند.

## ۹. Rendererهای لازم و موارد هنوز نامشخص

### Rendererهای قطعی از نمونه‌ها

1. Topic title / Heading و جلوگیری از عنوان تکراری
2. Paragraph با inline code و پیوند داخلی
3. Table با اسکرول افقی و header cell
4. Code block و Formula block
5. Callout styles (alert, tip, trap, example, note, section)
6. Static SVG diagram
7. Image placeholder
8. Quiz چهارگزینه‌ای
9. Practice single/multi/numeric/order/spot
10. Lab HTML controls، JS-generated، workshop
11. Disclosure/details و nested content blocks

### موارد نیازمند تحلیل بیشتر پیش از انتقال کامل

- ۱۲ آزمایشگاه JS-generated به اسکریپت‌های بزرگ مشترک وابسته‌اند؛ برای هرکدام باید داده و رفتار واقعی از JS جدا شود و موتور Kotlin مستقل آزمون شود.
- `ga` در داده تمرین فعلی معنای روشن و کاربرد نمونه‌ای ندارد؛ حفظ خام، نه تفسیر.
- فرمول‌ها و کدهای سطح‌بالا در نمونه‌های انتخابی حاضر نیستند؛ لازم است نمونه واقعی دیگر در دسته انتقال/آزمون بعدی انتخاب شود.
- عناصر HTML ناشناخته باید به `UnknownHtmlBlock` با snapshot و hash تبدیل شوند؛ تا زمانی که Renderer معادل ندارد حذف نشوند.
- SVGهای داخل Motion نباید با SVG ثابت اشتباه شوند؛ parent/class و رفتار animation باید در استخراج کامل لحاظ شود.
- مدل انتخاب ناحیه باید از هندسه و hotspot واقعی SVG استفاده کند؛ صرفاً نگهداری رشته `data-k` کافی نیست.

## ۱۰. اعتبارسنجی و معیار قبولی مدل

اسکریپت `tools/validate_content_samples.py` با Schema نسخه ۱ و JSON ممیزی اجرا می‌شود. کنترل‌ها شامل hash منبع، شناسه و شماره آموزشی مستقل، hash متن موضوع، یکتایی و ترتیب بلوک‌ها، شناسه‌های قطعی Quiz/Lab، گزینه و پاسخ معتبر، نوع و مقدار تمرین، hotspotهای spot، تعداد کنترل‌های Lab، ارجاع بلوک به Quiz/Lab و نبود URL خارجی در ویژگی‌های رسانه/لینک است.

ساخت مجدد Fixture با `tools/build_content_samples.py` باید خروجی یکسان تولید کند. این Fixture و Schema برای نمونه‌های فعلی تأیید می‌شوند؛ پذیرش برای مهاجرت کامل فقط پس از پوشش ساختارهای باقی‌مانده (به‌خصوص JS labs، فرمول، کد، nested table، media و unknown HTML) ممکن است.

## ۱۱. تصمیم فاز

مدل برای شروع **انتقال آزمایشی دسته‌ای** مناسب است؛ برای شروع انتقال انبوه ۳۸۳ موضوع هنوز نیاز به اصلاح/تکمیل دارد. شرط پیش از فاز ۳: افزودن نمونه واقعی Formula/Code، یک Lab از نوع JS-generated و یک Workshop به تست‌های Renderer، و تثبیت قرارداد مهاجرت کلید چهارم `cctvAcademyPractice.v1`. هیچ انتقال کامل در این فاز انجام نشده است.
