# Appendix Migration Audit

**Status:** source audit completed; no appendix content migrated in this commit.  
**Source:** `index.html` / audited `source-index.json`  
**Source HTML SHA-256:** `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`  
**Native branch:** `prototype/native-compose-phase1`  
**Audited branch head:** `4701ab35b1d24a46c3527ed1b95d00ec9ad4e619`

## Scope and policy

All nine source appendices are included in this audit. Preserve Persian text, ordering, tables, links as safe internal references, and non-visual interactions. Do not ship source JavaScript, external image URLs, SVG, diagrams, image captions, alt text, or descriptions of visual media. Do not embed source HTML in a WebView. Convert supported content to typed fixture blocks and Compose-native UI. Keep the original HTML and audit index unchanged.

The existing fixture reader already exposes `readAppendices`, `readScenarios`, and `readInternalReferences`, and the model has `AcademyAppendix`; however, the checked-in fixture currently contains **0 appendices, 0 scenarios, and 0 internal references**. The current `AppendixScreen` still renders a placeholder from `SeedData`. Therefore these reader/model types are groundwork, not evidence that appendix content is already migrated.

## Appendix inventory and migration plan

| ID | Source title | Audited structure | Native behavior to preserve | Proposed implementation / verification |
|---|---|---|---|---|
| apA | واژه‌نامه جامع اصطلاحات CCTV و شبکه | 1,759 chars; 0 tables; 1 text input; 7 buttons; no scripts or links | Search input and category/filter buttons | Typed glossary entries plus Compose search and category selection. Test query matching, category changes, empty state, and RTL text. |
| apB | جدول پورت‌های IANA و پرکاربرد در CCTV | 4,901 chars; 3 tables; search input, category select; 2 links | Search, category filter, three source tables, internal topic link and external IANA reference | **First migration sample.** Convert all three tables to typed port records; implement Compose search and category selection; retain the internal topic reference as app navigation and render the IANA citation as a clearly external reference (no network dependency for core content). Test full row counts/content, combined filters, reset/empty state, table rendering, and internal navigation. |
| apC | فرم‌ها و چک‌لیست‌های قابل چاپ | 37,093 chars; 18 tables; 75 checkbox inputs; 7 print buttons; no scripts | Checkable checklist items and print actions | Structured checklist/form groups with stable item IDs; persist checked state locally only if source semantics and desired persistence are confirmed by the extracted structure. Provide Android share/print output in a later phase. Test all checklist items, independent state, restoration policy, and print/share output. |
| apD | کیف پول جیبی تکنسین — مرجع سریع میدانی | 13,480 chars; 6 tables; 4 print buttons; 2 external links | Compact reference tables and print actions | Read-only quick-reference sections with native table layout; later add Android print/share. Test table completeness, horizontal overflow, and RTL/LTR technical values. |
| apE | چالش‌های اجرایی و عملیاتی پروژه‌های آنالوگ و IP | 92,730 chars; 141 `details` scenario disclosures; 20 controls (4 numeric inputs, 1 search input, 15 category/type buttons); 2 scripts; 3 links | 141 expandable cases, category/type filters, text search, and a voltage-drop calculator | Keep its 141 scenarios distinct from apG's 18 design scenarios. Convert scenario bodies to typed blocks; implement expandable cards and filters. Reimplement the calculator as a pure Kotlin calculation only after validating units, formula, and edge cases against source. Never execute the two source scripts. Test all 141 IDs, filter combinations, expansion, search, and calculator cases. |
| apF | مقایسه برندهای رایج CCTV و شبکه | 13,555 chars; 6 tables; no controls, scripts, or links | Six comparison tables | Static native tables. Test all six tables, row/cell fidelity, and narrow-screen horizontal scrolling. |
| apG | ۱۸ سناریوی متنوع — تمرین طراحی پروژه | 28,450 chars; 2 tables; 34 links; no controls or scripts | Eighteen design scenarios, comparison tables, internal topic references | Separate scenario collection/type from apE operational cases. Native scenario cards and safe internal navigation. Test exactly 18 scenarios, 2 tables, and all resolvable internal references. |
| apH | سؤال‌های مصاحبه با پاسخ‌های کوتاه | 1,112 chars; 1 text input; 1 internal link | Search/filter questions and navigation to apI | Structured Q&A items with Compose search. Test matching, no-result state, and apI navigation. |
| apI | قالب پاسخ مصاحبه: جمله‌های آماده و الگوی ۹مرحله‌ای عیب‌یابی | 7,821 chars; 1 table; 2 internal links | Nine-step troubleshooting template, reference table, navigation to apH and a topic | Native structured steps and table; safe internal navigation. Test all nine steps, table fidelity, and both links. |

Counts above come from parsing each appendix's actual `content_html` in the audited source index. Button counts include filter and print buttons as applicable. They are source structure counts, not counts of native widgets already implemented.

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

- `AcademyAppendix` and `ContentFixtureReader.readAppendices()` exist.
- `ContentBundle` includes appendices, scenarios, and internal references.
- Current fixture: 14 topics, 23 quizzes, 13 practices, 8 labs; **0 appendices, 0 scenarios, 0 internal references**.
- `AppendixScreen` is still a placeholder and does not render fixture appendix blocks.
- `NativeContentBlocks` supports tables, paragraphs, headings, lists, callouts, code, and other existing block types; it can be reused rather than creating a parallel renderer.
- Existing JSON schema already declares appendix/scenario/reference arrays.
- Existing CI validates the sanitized fixture and checks that no external image loading is introduced.

## Phased implementation

1. **Audit (this document):** inventory all nine appendices and record native behavior and tests.
2. **Sample conversion:** extend the source builder/validator for apB only; export its three tables and metadata into typed/sanitized blocks. No raw scripts or remote assets.
3. **Native interaction:** render apB from the shared content bundle; implement search and category filter in Compose; replace only the apB placeholder path.
4. **Verification:** compare every source table row/cell and category against the source index; add reader/UI tests; run CI and build APK.
5. **User device check:** user verifies install, table readability, search, category filtering, and internal navigation.
6. **Remaining appendices:** migrate apF, apD, apI, apH, apA, apC, apG, then apE in appropriately scoped increments. The final order may be adjusted after each source-specific test, but no appendix is silently omitted.

## Acceptance rules

- Every migrated block retains a stable source reference and source-fragment hash where available.
- Source text and table values are not rewritten.
- No source JavaScript is shipped.
- No image/SVG/diagram or descriptive substitute is shipped.
- No remote image dependency is introduced.
- Search/filter results are deterministic and preserve source order.
- Internal links navigate only when the target exists; unresolved links remain visibly unavailable rather than guessed.
- Existing Room progress and quiz-answer data remain untouched.
