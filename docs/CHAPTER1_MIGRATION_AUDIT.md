# Chapter 1 source migration audit

Source of truth: the uploaded `index.html` and `source-index.json` used for this migration.

## Integrity
- HTML size: 3,817,112 bytes.
- HTML SHA-256: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`.
- The locally supplied HTML hash matches the hash declared by the source index.
- The source index reports zero duplicate HTML IDs and zero broken internal links.

## Chapter 1 inventory
- 19 lessons, in source navigation order.
- 30 quizzes.
- 14 practice items, across practice banks 1, 7 and 8.
- 7 labs: 6 HTML-control labs and 1 JavaScript-generated lab.
- 5 source tables and 17 topic SVG diagrams across the 19 lessons.
- Several lessons include source internal links; the interactive JavaScript-generated lab in t15 needs a native Kotlin implementation, not JavaScript execution.

Lesson IDs in source order: `t1`, `t2`, `t3`, `t10`, `t5`, `t6`, `t7`, `t381`, `t8`, `t382`, `t9`, `t11`, `t12`, `t137`, `t138`, `t13`, `t14`, `t15`, `t4`.

## Recommended vertical-slice lesson
Note: `t1`, `t14` and `t382` are already in the app fixture on the development branch.

`t382` is selected as the first migration validation lesson because its source inventory includes a real table, quizzes, practice references, an HTML-controls lab, code-like network content and internal links. The source has no SVG diagram in this topic, so the first renderer validation can focus on content structure and interactive reference resolution without conflating the initial test with diagram conversion.

## Migration gates
1. Convert the complete source topic fragment and preserve source order and hashes.
2. Resolve every quiz/practice/lab reference to its native record.
3. Render all supported content blocks in Compose; unsupported visual elements must remain explicit review/placeholder blocks, never disappear silently.
4. Rebuild t382's HTML-controls lab in Kotlin and test its input/output behavior against the source-defined rules.
5. Compare the Native lesson's text, tables, quiz count, lab behavior and source order against the original HTML before widening the import to all 19 lessons.

## Known boundaries
- Source JavaScript is never executed in the Android app.
- SVG and external images require a dedicated local asset/native rendering stage; current converter reports them for review.
- The source index is an operator-supplied migration input and is not committed as a large repository data file.

Counts above are extracted from the source index; they are inventory facts, not a claim that the chapter has already been migrated.

## Converter fidelity
`validate` fails when visible source text is missing from the converted blocks. Figure captions and motion titles/captions are excluded by the owner's decision (2026-12-23).
