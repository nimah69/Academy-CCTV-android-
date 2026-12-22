# Appendix E — Native migration audit

Date: 2026-12-22
Source of truth: project `index.html`, section `#apE`.
Source file SHA-256: `bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039`.

## Source inventory

- Title: `چالش‌های اجرایی و عملیاتی پروژه‌های آنالوگ و IP`.
- 141 expandable challenge cards, source IDs `ch1` through `ch141`, in source order.
- Every card has a title/summary, technology key, category key, a probable-cause paragraph, a step-by-step ordered list, and a beginner tip paragraph.
- Across the cards: 282 paragraphs, 141 ordered lists, and 439 list items. No source tables occur inside this appendix.
- Three internal links are present: `#t349`, `#t351`, and `#t350`; labels and hrefs must be retained.
- The top of the appendix also contains an introduction, a four-input DC voltage-drop calculator, and six common-mistake/correct-action list entries.

## Interactive behavior in the source

### Technology filter

- `all`: all technologies.
- `an`: analog (40 explicitly tagged cards).
- `ip`: IP (41 explicitly tagged cards).
- 60 cards have technology key `all` and remain visible under either specific technology filter, matching the source predicate.

### Category filter

The source has 11 category keys and labels:
- `s`: بازدید و طراحی (10)
- `c`: کابل‌کشی و اجرا (21)
- `p`: برق و PoE (12)
- `n`: شبکه و IP (22)
- `i`: تصویر (14)
- `r`: ضبط (15)
- `z`: PTZ و آنالیتیک (10)
- `k`: ذخیره‌سازی و امنیت (8)
- `a`: دسترسی راه دور (11)
- `e`: نصب و محیط (11)
- `h`: تحویل و راه‌اندازی (7)

The source predicate combines technology and category filters and performs a trimmed, case-sensitive substring search over each card's text. Native search may normalize case, but must retain substring semantics, independent filters, and source order.

### DC voltage-drop calculator

Source defaults:
- Current: 0.5 A
- One-way length: 50 m
- Conductor cross-section: 0.5 mm²
- Supply voltage: 12 V

Source calculation:
`drop = I × 0.0175 × 2 × L ÷ S`
where 0.0175 is copper resistivity in Ω·mm²/m and the factor 2 represents the round-trip conductor path. The source displays voltage drop in volts, percentage of supply voltage, and estimated camera voltage. Its note warns that CCA has higher resistance and that the acceptable voltage must come from the camera datasheet and be measured at the camera with IR enabled.

## Native implementation requirements

1. Keep all 141 cards, their order, IDs, title, cause, ordered steps, beginner tip, category, and technology key.
2. Keep the 3 source links and their exact href/labels. Do not invent missing destination topics.
3. Implement technology and category filters as independent, combinable controls; preserve the source rule that `all` technology cards remain visible under `an` and `ip`.
4. Implement text search over the complete card content and retain the original card order.
5. Implement the voltage calculator with validation for zero/negative inputs and display the same three derived values.
6. Keep the six common-mistake entries and source introduction.
7. Do not execute or embed the source JavaScript. Reimplement its user-visible behavior in Kotlin/Compose.
8. Keep the source HTML SHA-256 in test/audit provenance and add regression tests for card counts, filter intersections, links, defaults, and calculator results.

## Important counting clarification

The three technology-filter choices are `all`, `an`, and `ip`. The eleven choices are the challenge categories, not technology stages. Earlier shorthand describing the eleven as “stages” was inaccurate; this audit uses the source's actual category keys.
