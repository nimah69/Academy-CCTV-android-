# Appendix Migration Audit

**Status (updated 2026-12-21):** source audit completed for all nine appendices. **Native migrations present: Appendix B (ports) and Appendix A (glossary). Appendix C source-derived gzip asset is now packaged in GitHub and loaded by `AppendixScreen`; its 21 form cards, 70 checklists and 18 tables have structural validation in CI and a JVM asset-reader test. Per-card printing remains a known gap; do not mark print parity complete.** Appendices D–I remain placeholders. The latest CI for the current documentation baseline is recorded in `PROJECT_GUIDE.md`; on-device confirmation remains pending.  
**Source:** `index.html` / audited `source-index.json`  
**Source HTML SHA-256:** `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`  
**Native branch:** `prototype/native-compose-phase1`  
**Original audit head:** `4701ab35b1d24a46c3527ed1b95d00ec9ad4e619` (the sections below titled "audit" describe that snapshot; see "Current Native baseline" for the present state)

## Scope and policy

All nine source appendices are included in this audit. Preserve Persian text, ordering, tables, links as safe internal references, and non-visual interactions. Do not ship source JavaScript, external image URLs, SVG, diagrams, image captions, alt text, or descriptions of visual media. Do not embed source HTML in a WebView. Convert supported content to typed fixture blocks and Compose-native UI. Keep the original HTML and audit index unchanged.

The existing fixture reader already exposes `readAppendices`, `readScenarios`, and `readInternalReferences`, and the model has `AcademyAppendix`; however, the checked-in fixture currently contains **0 appendices, 0 scenarios, and 0 internal references**. The current `AppendixScreen` still renders a placeholder from `SeedData`. Therefore these reader/model types are groundwork, not evidence that appendix content is already migrated.

## Appendix inventory and migration plan

| ID | Source title | Audited structure | Native behavior to preserve | Proposed implementation / verification |
|---|---|---|---|---|
| apA | واژه‌نامه جامع اصطلاحات CCTV و شبکه | 1,759 chars; 0 tables; 1 text input; 7 buttons; no scripts or links | Search input and category/filter buttons | Typed glossary entries plus Compose search and category selection. Test query matching, category changes, empty state, and RTL text. |
| apB | جدول پورت‌های IANA و پرکاربرد در CCTV | 4,901 chars; 3 tables; search input, category select; 2 links | Search, category filter, three source tables, internal topic link and external IANA reference | **First migration sample.** Convert all three tables to typed port records; implement Compose search and category selection; retain the internal topic reference as app navigation and render the IANA citation as a clearly external reference (no network dependency for core content). Test full row counts/content, combined filters, reset/empty state, table rendering, and internal navigation. |
| apC | فرم‌ها و چک‌لیست‌های قابل چاپ | 37,093 chars; 21 form cards; 18 tables; 70 checkbox inputs; 5 print buttons; no scripts | Checkable checklist items and print actions | Generic `ChecklistBlock` model/parser/Compose checkbox renderer exist, and `AppendixScreen` already maps `apC` to `appendix-c-native`; however that asset is absent, so the app still displays the not-migrated placeholder. The current renderer does not yet style form-card containers. The source's five print buttons invoke `window.print()`; Native currently has one appendix-wide share/print chooser, not per-card printing. Initial checkbox state is unchecked and no source persistence semantics exist. Package and validate the source asset, style the 21 cards, test all 70 items and 18 tables, and explicitly decide a native per-card print handoff.
| apD | کیف پول جیبی تکنسین — مرجع سریع میدانی | 13,480 chars; 6 tables; 4 print buttons; 2 external links | Compact reference tables and print actions | Read-only quick-reference sections with native table layout; later add Android print/share. Test table completeness, horizontal overflow, and RTL/LTR technical values. |
| apE | چالش‌های اجرایی و عملیاتی پروژه‌های آنالوگ و IP | 92,730 chars; 141 `details` scenario disclosures; 20 controls (4 numeric inputs, 1 search input, 15 category/type buttons); 2 scripts; 3 links | 141 expandable cases, category/type filters, text search, and a voltage-drop calculator | Keep its 141 scenarios distinct from apG's 18 design scenarios. Convert scenario bodies to typed blocks; implement expandable cards and filters. Reimplement the calculator as a pure Kotlin calculation only after validating units, formula, and edge cases against source. Never execute the two source scripts. Test all 141 IDs, filter combinations, expansion, search, and calculator cases. |
| apF | مقایسه برندهای رایج CCTV و شبکه | 13,555 chars; 6 tables; no controls, scripts, or links | Six comparison tables | Static native tables. Test all six tables, row/cell fidelity, and narrow-screen horizontal scrolling. |
| apG | ۱۸ سناریوی متنوع — تمرین طراحی پروژه | 28,450 chars; 2 tables; 34 links; no controls or scripts | Eighteen design scenarios, comparison tables, internal topic references | Separate scenario collection/type from apE operational cases. Native scenario cards and safe internal navigation. Test exactly 18 scenarios, 2 tables, and all resolvable internal references. |
| apH | سؤال‌های مصاحبه با پاسخ‌های کوتاه | 1,112 chars; 1 text input; 1 internal link | Search/filter questions and navigation to apI | Structured Q&A items with Compose search. Test matching, no-result state, and apI navigation. |
| apI | قالب پاسخ مصاحبه: جمله‌های آماده و الگوی ۹مرحله‌ای عیب‌یابی | 7,821 chars; 1 table; 2 internal links | Nine-step troubleshooting template, reference table, navigation to apH and a topic | Native structured steps and table; safe internal navigation. Test all nine steps, table fidelity, and both links. |

Counts above come from parsing each appendix's actual `content_html` in the audited source index. Button counts include filter and print buttons as applicable. For apC, the 75 interactive controls are 70 checkbox inputs plus 5 print buttons (not 75 checkboxes). These are source structure counts, not counts of native widgets already implemented.

## Special source behavior

### apE scripts

The first script reads four numeric inputs (`vi`, `vl`, `vs`, `vv`) and computes a voltage-drop estimate and resulting camera voltage. The source expression is:

`d = I * 0.0175 * 2 * L / S`

It displays the estimated drop in volts and as a percentage of the entered supply voltage. It exits without calculating when `S` or `V` is zero. This expression is recorded for later native reimplementation and unit/edge-case verification; the JavaScript itself must not be included or evaluated.

The second script filters the `.ch` case cards by selected category, selected type (including `all`), and substring search over card text. Native filtering should preserve the same combined-filter behavior and source order.

### Scenario separation

- apE: 141 operational challenge disclosures, currently associated with the apE source appendix.
- apG: 18 design-project scenarios in a separate appendix.
- Do not merge these into one list or renumber either collection.

## Current Native baseline

- `AcademyAppendix`, `ContentFixtureReader.readAppendix/readAppendices` and `PackagedAppendixLoader` exist. The loader tries `<base>.json` then `<base>.json.gz` and gunzips on the gzip magic bytes, so it works whether the asset pipeline ships the `.gz` file or a decompressed copy.
- `content-samples-v1.json` still contains **0 appendices** (14 topics, 23 quizzes, 13 practices, 8 labs). Appendices are packaged as independent assets:
  - `appendix-b-native.json.gz` — Appendix B: 3 source tables, 33 port records, 5 categories, 2 references.
  - `appendix-a-native.json.gz` — Appendix A: 221 glossary terms, 6 categories, 4 static source blocks.
- `AppendixScreen` loads independently packaged assets through `PackagedAppendixLoader`; its map includes `apA`, `apB`, and `apC`, and `appendix-c-native.json.gz` is now present. Appendix C therefore loads as native content; `apD`–`apI` remain placeholders.
- `NativeContentBlocks` is reused for static appendix blocks; no parallel renderer was created. `ContainerBlock(kind="form-card")` now receives a Material 3 card surface, and `TableBlock` accepts the compact JSON `rows` representation alongside the existing sanitized HTML representation.
- CI validates the sanitized fixture, Appendix A (`tools/validate_appendix_a.py`), Appendix C (`tools/validate_appendix_c.py`) and that no external image loading was introduced. Instrumentation tests are not run in CI (no emulator).
- Re-audit against the supplied `index.html` and `source-index.json` confirmed both reference hashes exactly match this document. Appendix C `content_html` SHA-256 is `f75276c810da4b6a9275303bf4b97590268ebc5f2887faef0cb01b398c52adac`. The 21 source card titles, in order, are: چک‌لیست ایمنی قبل از شروع کار؛ جدول آدرس‌دهی IP پروژه؛ تست پذیرش ۹ بخشی؛ افزونه آزمون پذیرش اتصال سلولی؛ Hardening NVR؛ فرم Chain of Custody؛ چک‌لیست نصب و تحویل دوربین آنالوگ؛ فرم بازدید و شناسنامه دوربین آنالوگ؛ چک‌لیست کابل‌کشی کواکسیال؛ چک‌لیست راه‌اندازی DVR/XVR؛ چک‌لیست ذخیره‌سازی و آرشیو؛ فرم ثبت عیب؛ فرم استخراج و تحویل شواهد DVR/XVR؛ فرم بازدید و طراحی دوربین سیم‌کارتی؛ چک‌لیست راه‌اندازی سلولی؛ فرم عیب‌یابی و ثبت تغییر؛ ارزیابی و تحویل سامانه سلولی؛ فرم محاسبه مصرف داده ۳۰ روزه؛ فرم محاسبه انرژی و باتری؛ فرم انتقال مالکیت حساب؛ برگه نگهداری دوره‌ای دوربین سیم‌کارتی. The 70 checkboxes are all unchecked in source markup. All 18 tables are static; two contain mixed header/data cells. The five print controls are the only buttons in the appendix. No source scripts, SVGs or images occur in `apC`.

## Appendix A migration record

**Source finding.** `#apA`'s HTML holds only the explanatory text, the search box, the seven filter buttons, a counter and an empty `#gl-list`. The 221 terms live in the JavaScript array `var GLOSSARY` in `index.html` (lines 14764–14996) and are rendered by `renderGlossary()`. Exporting only `content_html` would have lost all terms.

**What was exported** (`tools/build_appendix_a.py`, deterministic, refuses to run if the source SHA-256 or term count differs):

- All 221 `GLOSSARY` records (`en`, `fa`, `def`, `cat`) verbatim, in source order. Records are parsed from `index.html` itself; no source JavaScript is shipped or evaluated.
- Filter categories and Persian labels from the source buttons: network/شبکه 64, camera/دوربین 67, security/امنیت 32, storage/ذخیره‌سازی 19, power/برق 14, physical/فیزیکی 25.
- Static blocks (label, title, usage note, and the "واژه‌های افزوده حوزه نهم" note) via the existing block converter. The source search box, filter bar, counter and list mount are **not** exported as blocks; Compose renders them natively. `glossary_insert_index` records where the glossary sits between the blocks.
- A canonical digest of the glossary (`8e1af5ab5a58f791d8d51809b87fd8a086a1afdc4dfb0d901f1b6172d18d36ae`) is recorded for tests and CI.

**Native behavior** (`GlossarySection`, `filterAcademyGlossary`): free-text search over `en + fa + def` (trimmed, case-insensitive, substring), category filter combined with the query, counter "N اصطلاح", empty-state message "نتیجه‌ای پیدا نشد.", source order preserved. As in the source, selecting the already-selected category keeps it selected; "همه" clears it. Search text and category survive configuration changes.

**Verification performed.**

- Extracted data compared with an independent evaluation of the source array in Node: 221 vs 221 records, 0 field differences, digest equal.
- Reference filter results (for example `ip` → 18; `ip` in camera → 5; `poe` in power → 2; `  DHCP  ` → 1) were computed with the source filter logic and pinned in `AppendixGlossaryTest`.
- Local partial check only: the pure-Kotlin `content` package and its unit tests (49 tests, including the pre-existing reader tests) were compiled with Gradle's bundled Kotlin compiler and run with JUnit against a minimal `org.json` stand-in. This does **not** replace Gradle/AGP, Compose compilation, Lint or an APK build.
- Not verified locally: Compose UI compilation, Android Lint, APK build, on-device rendering/RTL/tablet layout. These depend on CI and on a device check by the user.

**Known limits.** English terms are shown in the app's global RTL layout without a dedicated bidi treatment (to be judged on a device). The page title comes from `AppendixScreen`; the source heading block (role `topic_title`) is skipped by the renderer, as for apB.

## Phased implementation

1. **Audit (this document):** inventory all nine appendices and record native behavior and tests. — done.
2. **apB sample conversion and native interaction:** done in the repository (asset, reader, search/filter UI, tests); on-device confirmation by the user is still pending.
3. **apA glossary:** done in the repository (see "Appendix A migration record"); CI and on-device confirmation pending.
4. **Appendix C source audit and renderer groundwork:** revalidated on 2026-12-21; 21 cards, 70 checkbox controls, 18 tables and five print buttons are confirmed from the exact HTML source. Structured table JSON parsing, form-card Compose styling, and a source-shaped parser test are implemented. The compressed asset is now committed and the loader mapping is active. The structural asset validator and real-asset JVM reader test are included. The CI run for these additions is pending. Per-card printing remains unimplemented; the existing appendix-wide share/print chooser is not equivalent to the five source print buttons.
5. **Appendix C package/validation step:** done. The source-derived asset is packaged, validated in CI, and read by a JVM test with source counts (21 cards, 70 checklists, 18 tables). Checkbox defaults remain unchecked; the HTML does not define persistence. Per-card printing was implemented afterwards (see item 5a); it is not yet verified by CI or on a device.
5a. **Appendix C per-card print (implemented, CI pending):** re-reading `index.html` (SHA-256 matches) showed that only 5 of the 21 cards carry a literal `.print-btn` (`window.print()`), but the page script `#fix2js` (i) intercepts every `.appendix-topic .print-btn` click so only that card is printed, hiding all other nodes with `pr-hide`, and (ii) appends a `.print-btn` to every `.appendix-topic .form-card` that lacks one. Effective source behavior is therefore: **all 21 cards (and every form-card of apD) have an individual print action that prints the card with checkboxes in their current state**. Native equivalent: `NativeContentBlocks` shows a `🖨 چاپ` action on every `form-card` when the screen provides `LocalFormCardPrinter`; `AppendixScreen` provides it with the checklist states (`LocalChecklistStates`); `FormCardPrintHtml` (pure Kotlin, JVM-tested against the real asset) builds a static RTL HTML page for that one card; `FormCardPrinter` sends it to the Android system print service through an off-screen WebView used only as print renderer (JavaScript, file/content access and network loads disabled). If printing cannot start, that card's text is shared instead. Not verified: system print dialog, Persian shaping/RTL in the printed PDF, A4 page breaks on a real device.
5b. **Appendix F (implemented, CI pending):** source `#apF` is static (6 tables = 40/30/14/24/45/12 cells, 7 `h3` + title, 1 ordered list and 1 info-box list = 12 items, 3 info callouts, 2 form-card wrappers around a table/list; no script, link, image or SVG). `tools/build_appendix_static.py` (generic for static appendices; verifies the `index.html` SHA-256 and reads `content_html` from the audited index) produced `appendix-f-native.json.gz` (content_html SHA-256 `d2f4d4d32ff385fcdfbac276595659048fbaf19745f2cc5022e0c6e23ad1f516`). Independent check against the source HTML: all 6 tables equal cell-by-cell, all 12 list items equal, every source word is present in the asset. Table cell text digest `83a0d16384efccdfd86e7104bbcf947a723a08c74e06f9788c48c7013d2c981b` is enforced by `tools/validate_appendix_f.py` (CI) and `AppendixFAssetTest` (JVM). `AppendixScreen` maps `apF` to the asset. Note: the Appendix C asset was not produced by this builder (its cell/checklist shape differs); the builder was not used to regenerate it. Not verified on device: wide-table scrolling, RTL, label/value layout.
6. **Remaining appendices:** apE and apG — not started. No appendix is silently omitted. Remember that some appendices may keep data in JavaScript (as apA and apB do); check the scripts, not only `content_html`.

## Acceptance rules

- Every migrated block retains a stable source reference and source-fragment hash where available.
- Source text and table values are not rewritten.
- No source JavaScript is shipped.
- No image/SVG/diagram or descriptive substitute is shipped.
- No remote image dependency is introduced.
- Search/filter results are deterministic and preserve source order.
- Internal links navigate only when the target exists; unresolved links remain visibly unavailable rather than guessed.
- Existing Room progress and quiz-answer data remain untouched.


## Appendix D source audit — 2026-12-21 (source SHA verified)

**Source identity:** `index.html` SHA-256 `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039` (3,817,112 bytes), matching `SOURCE_FILES_GUIDE.md`. The source-index entry `apD` has 13,480 characters and content SHA-256 `870cba365bb1205d47160454f78e7065c39a42980ed5d19910d53371693e0880`.

### Actual structure and content

- Appendix root: `section#apD`; title: «کیف پول جیبی تکنسین — مرجع سریع میدانی».
- 8 `.form-card` cards in source order, not 4:
  1. «صفحه ۱ — ۵ قدم اول هر پروژه» (field survey, IP allocation, PoE calculation, equipment selection, BoQ).
  2. «صفحه ۲ — ۱۲ مقدار مرجع که باید بشناسی» (one table).
  3. «صفحه ۳ — ۵ تشخیص سریع در محل» (one troubleshooting table).
  4. «صفحه ۴ — ۵ جمله‌ای که باید به مشتری بگویی».
  5. «صفحه تکمیلی — پارامترهای سریع دوربین آنالوگ» (one table and two external references).
  6. «مرجع جیبی آنالوگ — تشخیص سریع عیب» (one table).
  7. «کیف ابزار اختصاصی نصب و عیب‌یابی آنالوگ» (one table).
  8. «صفحه مرجع — ابزارهای نصب و عیب‌یابی دوربین سلولی» (one table).
- Total: 6 tables, 54 rows, 143 cells; 2 external links; 0 checkbox inputs, 0 forms, 0 images, 0 SVG, and 0 scripts inside the appendix fragment.
- Four print buttons are explicitly present in source HTML. The global source script adds a print button to each of the other four cards and binds each button to print only its own `.form-card`; effective behavior is **8 per-card print actions**, not printing the whole appendix. The script must not be shipped or executed in Android.
- The two external references are IEC 61938 PDF and Canare 75-ohm coaxial cable technical information. They should remain clearly external references, not be fetched automatically or treated as offline content.
- Source text contains an inconsistency: its introductory note says «۵ صفحه» and «همه ۴ صفحه فعال», while the actual section has 8 form cards and the global script activates per-card printing for all 8. Preserve source text as-is unless the user asks for an editorial correction; do not use that stale note to set migration counts.

### Native baseline and migration plan

- At the current baseline, `AppendixScreen` loads packaged appendices via `PackagedAppendixLoader`; its map includes `apA`, `apB`, `apC`, and `apF`. `apD` is not mapped and therefore still displays the not-migrated placeholder.
- Reuse the existing typed `ContentBlock` model, `tools/build_appendix_static.py`, `NativeContentBlocks`, and per-card `LocalFormCardPrinter` flow. Do not introduce a second renderer or copy source JavaScript.
- Preserve all 8 cards and their order, all 6 tables cell-for-cell, the two external links as typed references, and the original Persian/technical LTR text. Use stable source refs and content hashes.
- The generic print action already supports a `form-card` container and current checkbox state (there are no checkboxes in apD). Confirm the converter retains all eight container boundaries and links before wiring `apD` to the asset.
- Verification should assert: 8 form-card containers, table shapes `[(13,26),(6,12),(9,27),(7,21),(10,30),(9,27)]` in source order, exact normalized cell-text digest, 2 external references, no script/image/SVG, and all 8 print affordances in Compose. Also test wide-table horizontal scrolling and mixed Persian/Latin values.
- **Audit complete; implementation not started in this commit.** Next implementation step is to generate and validate `appendix-d-native.json.gz`, add a dedicated Python validator and JVM asset test, map `apD` in `AppendixScreen`, and update the guide. Do not start apE until D passes CI and a device-level table/print check is considered.


## بررسی قابلیت افزایش ردیف/تعداد تجهیزات در فرم‌های چاپی — 2026-12-21

### دامنه ممیزی منبع
- فایل مرجع `index.html` مستقیماً بررسی شد. در کل منبع ۴۹ بلوک `.form-card` دیده می‌شود: ۲۱ مورد در `apC`، ۸ مورد در `apD`، ۲ کارت مرجع در `apF` و ۱۸ سناریو در `apG`.
- تصویر ارسالی کاربر مربوط به فرم «۲. جدول آدرس‌دهی IP پروژه» در `apC` است. جدول فعلی ۴ ردیف دوربین و ۳ ردیف ثابت برای سوئیچ، NVR و اپراتور دارد؛ بنابراین تعداد دوربین در نسخه منبع هم واقعاً به چهار ردیف محدود شده است.
- فرم «۶. فرم بازدید و شناسنامه هر دوربین آنالوگ» دو جدول موازی دارد که هر کدام ۸ ردیف CAM-1 تا CAM-8 دارند؛ تعداد دوربین در هر دو جدول باید یکسان و قابل افزایش/کاهش باشد.
- فرم «۱۰. فرم ثبت عیب و آزمون جداسازی مسیر» پنج ردیف خالی برای ثبت رخداد/عیب دارد؛ این ظرفیت به تعداد تجهیزات وابسته نیست، اما تعداد ردیف‌های ثبت باید برای چاپ قابل تنظیم باشد.
- فرم Chain of Custody یک جدول اطلاعات ثابت و یک جدول گردش/تحویل با ۳ ردیف خالی دارد؛ تعداد رخدادهای تحویل می‌تواند مستقل از تعداد دوربین قابل تنظیم باشد.
- سایر جدول‌های فرم‌های apC عمدتاً برگه مشخصات یک سامانه/یک دستگاه، پارامترهای اندازه‌گیری یا چک‌لیست ثابت‌اند؛ افزایش خودکار ردیف تجهیزات در آن‌ها بدون تغییر معنای فرم صحیح نیست. در صورت نیاز عملی، برای فرم‌های تک‌دستگاهی باید «تعداد نسخه/فرم جداگانه برای هر دستگاه» در نظر گرفته شود، نه تکثیر ستون‌های مشخصات.
- دو کارت apF محتوای مرجع/راهنمایی‌اند و جدول یا ردیف تجهیز ندارند. کارت‌های apD نیز جدول‌های مرجع و راهنمای ثابت‌اند؛ جدول‌هایشان فهرست مشخصات و عیب‌یابی‌اند و نباید با شمارنده دوربین تغییر کنند.
- در apG یک جدول BoQ برای سناریوی نمونه «فروشگاه کوچک (۴ دوربین)» و سناریوهای ثابت ۱۶/۲۴/۳۲ دوربین وجود دارد. این مقادیر بخشی از مثال‌های آموزشی و محاسبات همان سناریو هستند؛ نباید با شمارنده فرم پروژه تغییر کنند، چون تغییر یک عدد بدون بازحساب ظرفیت NVR، PoE، ذخیره‌سازی و پهنای‌باند، مثال را نادرست می‌کند.

### طبقه‌بندی برای قابلیت چاپ پویا
1. **تعداد دوربین — لازم:** فرم IP (پیش‌فرض ۴ ردیف دوربین) و هر دو جدول فرم بازدید آنالوگ (پیش‌فرض ۸ ردیف). یک مقدار تعداد دوربین باید هر دو جدول آنالوگ را هم‌زمان تنظیم کند. مقادیر پایه نمونه IP و هشدار آموزشی موجود حفظ شوند؛ ردیف‌های اضافه فقط الگوی خالی/قابل تکمیل باشند.
2. **تعداد ردیف ثبت — مفید:** جدول گردش/تحویل Chain of Custody و جدول ثبت عیب؛ شمارنده مستقل «تعداد ردیف ثبت» داشته باشند و با تعداد دوربین اشتباه نشوند.
3. **تعداد نسخه فرم — قابل پیش‌بینی برای فرم تک‌دستگاهی:** در صورت انتخاب کاربر، چاپ چند نسخه مستقل از برگه بازدید/تحویل تک‌دوربین یا فرم تک‌دستگاهی سلولی، با شناسه/شماره نسخه مجزا؛ بدون دست‌کاری داده‌های ثابت فرم.
4. **ثابت بمانند:** چک‌لیست‌های پذیرش و Hardening، فرم‌های محاسبه انرژی/داده، جداول پارامتری، فهرست‌های مرجع apD، و سناریوهای آموزشی apG.

### طرح پیاده‌سازی پیشنهادی
- در دکمه چاپ هر فرم، فقط در فرم‌هایی که واقعاً تکرارپذیرند، پنجره تنظیم چاپ نمایش داده شود: «تعداد دوربین» یا «تعداد ردیف ثبت» و در فرم تک‌دستگاهی «تعداد نسخه». برای فرم‌های ثابت، چاپ مستقیم فعلی حفظ شود.
- تولید ردیف‌ها فقط در HTML چاپ انجام شود؛ محتوای اصلی Asset و متن منبع دست‌نخورده بماند. ردیف‌های افزوده‌شده خالی و با شناسه ترتیبی باشند؛ از حدس IP، Gateway، VLAN، مدل یا مشخصات واقعی خودداری شود.
- برای جدول IP، شمارنده فقط ردیف‌های دوربین را تنظیم کند و ردیف‌های سوئیچ/NVR/اپراتور را حفظ کند. برای فرم آنالوگ، همان تعداد ردیف در هر دو جدول تولید شود.
- محدودیت عددی امن، مقدار پیش‌فرض برابر منبع، دکمه بازنشانی، پیش‌نمایش تعداد ردیف/صفحه و آزمون مرزهای حداقل/حداکثر در نظر گرفته شود. مقدار انتخاب‌شده فقط برای همان عملیات چاپ است و در اطلاعات آموزشی/پیشرفت کاربر ذخیره نمی‌شود.
- تست‌ها باید خروجی چاپ ۴، ۸ و تعداد بزرگ‌تر را کنترل کنند، برابری تعداد ردیف دو جدول آنالوگ، حفظ ردیف‌های ثابت IP، عدم تغییر سایر فرم‌ها، و نبود اسکریپت/منبع خارجی را پوشش دهند.
### اجرای فاز اول چاپ پویا — 2026-12-21

- بالای کارت‌های دارای ظرفیت متغیر، فیلد تعداد در خود کارت Native نمایش داده می‌شود؛ مقدار فقط برای همان عملیات چاپ استفاده می‌شود و در Asset یا پیشرفت کاربر ذخیره نمی‌شود.
- جدول IP: شمارنده دوربین با مقدار پیش‌فرض ۴؛ فقط ردیف‌های دوربین تکثیر/کم می‌شوند و ردیف‌های ثابت سوئیچ، NVR و اپراتور حفظ می‌شوند.
- فرم بازدید آنالوگ: شمارنده مشترک با مقدار پیش‌فرض ۸، هر دو جدول CAM را با یک تعداد هماهنگ می‌کند.
- ثبت عیب/آزمون: شمارنده مستقل ردیف‌های ثبت با پیش‌فرض ۶ (تعداد ردیف‌های فعلی منبع).
- Chain of Custody: شمارنده مستقل ردیف‌های گردش/تحویل با پیش‌فرض ۳.
- دامنه ورودی UI از ۱ تا ۱۰۰ است؛ ارقام فارسی و لاتین پذیرفته می‌شوند. فرم‌های فاقد تکرار معنایی همان چاپ مستقیم قبلی را حفظ می‌کنند.
- تولید ردیف‌ها فقط در HTML ایستای خروجی چاپ انجام می‌شود؛ JavaScript و منابع خارجی اضافه نشده‌اند. مقدارهای شبکه نمونه فقط در ردیف‌های موجود باقی می‌مانند و ردیف‌های اضافه‌شده برای تکمیل خالی‌اند.
- تست‌های JVM برای تبدیل IP به ۱۰ دوربین با حفظ تجهیزات ثابت، افزایش دو جدول آنالوگ به ۱۲ ردیف، و شمارنده مستقل عیب/تحویل اضافه شده‌اند؛ تست تطبیق با Asset واقعی apC نیز افزوده شده است.
- **وضعیت:** کد و تست در شاخه ثبت شده‌اند؛ اجرای CI و بررسی نهایی کامپایل هنوز لازم است. چاپ واقعی Save as PDF روی گوشی هنوز آزمایش نشده است.


## Appendix D Native implementation — 2026-12-21

- Packaged source-derived asset: `app/src/main/assets/appendix-d-native.json.gz`; source HTML SHA-256 remains `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`, and the audited `apD.content_html` SHA-256 is `870cba365bb1205d47160454f78e7065c39a42980ed5d19910d53371693e0880`.
- The Native asset preserves all 8 `form-card` boundaries and the six source tables, with shapes `(13,26), (6,12), (9,27), (7,21), (10,30), (9,27)` (rows, cells), in source order.
- Both source external references are retained as typed external references; remote URLs are removed from embedded block HTML. Source print buttons are not shipped; the existing Compose `LocalFormCardPrinter` action is attached to each `form-card`, so each card is printed independently.
- Added deterministic builder `tools/build_appendix_d.py`, structural validator `tools/validate_appendix_d.py`, and JVM asset-reader tests. The builder checks the authoritative source HTML hash and uses only the audited `apD` fragment.
- Python asset validation passed locally: 8 cards, 6 tables, exact audited shapes, and 2 external references. Gradle/CI and on-device print/RTL verification are pending.


## Appendix ط / apI source audit — 2026-12-21

### منبع و هویت
- مرجع، فایل واقعی `index.html` است؛ SHA-256 کل فایل: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`.
- fragment با شناسه DOM برابر `apI` است، اما عنوان نمایشی آن «پیوست ط» است: «قالب پاسخ مصاحبه: جمله‌های آماده و الگوی ۹مرحله‌ای عیب‌یابی». نام‌گذاری مهاجرت باید این تفاوت بین شناسه فنی و برچسب فارسی را حفظ کند.
- اندازه fragment استخراج‌شده حدود 12.2 کیلوبایت HTML است. محتوای متنی استخراج‌شده شامل سه بخش اصلی و بدون فرم تعاملی است.

### ساختار واقعی استخراج‌شده
1. «الف) ساختار هر پاسخ: سه قدم»: قالب «چیست؟ ← به چه کار می‌آید؟ ← اگر اشتباه تنظیم شود چه می‌شود؟»، مثال VLAN، راهنمای ندانستن پاسخ، تجربه واقعی، جمله امنیتی و پرهیز از ادعای مطلق.
2. «ب) ۱۲ جملهٔ آمادهٔ مصاحبه»: دوازده موضوع شامل CIA، هویت و دسترسی، ریسک، رمزنگاری، RAID و Backup، عیب‌یابی لایه‌ای، VLAN، انتخاب نوع دوربین، هدف/محل/لنز، کیفیت تصویر، دسترسی از راه دور و شواهد ویدئویی. هر مورد متن پاسخ و توضیح «یعنی/دام/دلیل» متناسب با منبع دارد.
3. «ج) الگوی ۹مرحله‌ای عیب‌یابی»: جمله آماده ۳۰ ثانیه‌ای، جدول ۹ گام، مثال قطع هم‌زمان ۲۰ دوربین و نقد الگو (انعطاف ترتیب، بررسی زودهنگام Log، فرضیه‌سازی و مجوز/ایمنی).

### اجزای DOM و پیوندها
- ۳ عنوان سطح h3 زیر عنوان h2 اصلی؛ یک جدول HTML با ۱۰ ردیف (سربرگ + ۹ گام) و ۳ ستون.
- ۲ پیوند داخلی: «موضوع ۳۰۳» با مقصد `#t294` و «پیوست ح» با مقصد `#apH`.
- هیچ `form-card`، تصویر، SVG، Canvas، script، دکمه، input، select یا textarea در fragment وجود ندارد.
- fragment شامل هیچ ابزار تعاملی/شبیه‌ساز نیست؛ ماهیت آن محتوای متنی آموزشی و یک جدول مرجع است.

### طرح مهاجرت Native پیشنهادی
- محتوا به‌صورت asset مستقل و source-derived بسته‌بندی شود و در loader/map محتوای Native با کلید مستقل متصل گردد؛ ساختار سه بخش و ترتیب ۱۲ جمله عیناً حفظ شود.
- جدول ۹مرحله‌ای به‌صورت جدول/بلوک ساختاری قابل خواندن در موبایل نمایش داده شود؛ در نمایشگر باریک، ردیف‌ها می‌توانند به کارت‌های مرحله‌ای تبدیل شوند، اما سه فیلد «گام»، «چه می‌کنم»، «چرا/نکته» و ترتیب اصلی نباید حذف شوند.
- دو پیوند داخلی به مقصدهای Native متناظر resolve شوند؛ اگر مقصد در ناوبری موجود نبود، لینک نباید به مقصد حدسی تبدیل شود و باید وضعیت آن در ممیزی مقصدها مشخص شود.
- چون fragment فاقد `form-card` است، دکمه چاپ مجزای فرم به آن اضافه نشود مگر الگوی چاپ عمومی محتوای آموزشی در معماری موجود پشتیبانی کند.
- تست‌های پیشنهادی: صحت هویت/عنوان، شمارش و ترتیب سه بخش و ۱۲ جمله، وجود همهٔ ۹ گام و ۳ ستون جدول، حفظ مثال ۲۰ دوربین و نکات نقد، حفظ دو مقصد لینک و نبود script/منبع خارجی ناخواسته.

### وضعیت
- ممیزی منبع کامل شد؛ در این گام asset، loader mapping، renderer اختصاصی یا تست پیوست ط ساخته نشده است. پیش از پیاده‌سازی باید نحوه نمایش جدول عریض و رفتار پیوندهای داخلی در مقصدهای Native تعیین شود.


## Appendix ط / apI — Native implementation — 2026-12-21

- Source HTML SHA-256 verified against the uploaded reference: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`.
- The exact `source-index.json` fragment for `apI` has SHA-256 `9be6b7c49688c7710c652af792b41c25c0af51e4f45227d63a547aa648e3d83f`; this is the digest stored in the Native asset. The earlier audit's approximate fragment-size note is not used as a digest.
- Added independent compressed asset `app/src/main/assets/appendix-i-native.json.gz`, preserving the three section headings, all twelve interview-answer cards, the ten-row/three-column nine-step table, the 20-camera example, and both internal reference targets (`#t294`, `#apH`).
- No interactive form, image, SVG, Canvas, script or external URL is present in the source fragment. No form-print action was added.
- `apI` is mapped in `packagedAppendixAssets`. Existing reference UI is retained: internal links are only navigable when their Native target exists; otherwise the screen reports that the destination has not yet been migrated. The HTML source targets are retained without inventing a Native destination.
- Added `tools/validate_appendix_i.py` and JVM test `AppendixIAssetTest.kt`; CI runs the validator before Android compilation.
- Local source extraction produced 26 top-level blocks and one table (10 rows × 3 cells). CI/build and UI/device verification remain pending.


## Appendix H source migration — 2026-12-21

- Source identity was checked against the exact HTML SHA-256 recorded above. The source `INTERVIEW` JavaScript array was extracted without executing source JavaScript; the packaged asset preserves 408 Q&A records, 26 chapters and 375 unique topic IDs in source order.
- The gzip asset is `app/src/main/assets/appendix-h-interview-native.json.gz`. Its deterministic SHA-256 is `d2328c8e2d07b9e4be96c527dc1f28bf19c617cecee1fb6b645f2ffba34d2c88`.
- `InterviewQuestions.kt` provides the data model, asset loader and source-field search. `InterviewQuestionsScreen.kt` provides the Compose screen, result count, chapter headings, question/answer cards and conditional topic navigation. The existing `SeedData.appendices` entry already exposes apH in the home list; the `appendix/apH` route now dispatches to this dedicated screen rather than the generic block renderer.
- `AppendixHAssetTest.kt` checks counts, order, stable endpoints, non-empty data and search behavior. `tools/validate_appendix_h.py` checks source hashes, identity, record counts, required fields and ordering; GitHub Actions now runs this validator before Android build.
- The original upload folder is retained as a staging copy; the stray `Upload dasti/123` file is not used or deleted.
- Validation and Android build for this commit are pending. No device UI, RTL, topic-link or offline behavior has been tested on a physical device.
