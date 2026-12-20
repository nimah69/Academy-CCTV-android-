# Phase 1 Final Audit — 2026-12-20

## Scope and safety

- Audited branch: `prototype/native-compose-phase1`
- Audited HEAD: `fb6545d6ab9700c2d24658cdebcbee5eb5a5f041`
- `main` was read only; no changes were made to it.
- The source HTML remains the reference and is not modified.
- No course-wide import was performed.
- The successful Android CI run is #50630367500. The user also confirmed installation and basic operation on a physical Android device.

## Verified current fixture

The checked-in `content-samples-v1.json` is a sample fixture, not a full course import:

| Record | Total in fixture | Chapter 3 |
|---|---:|---:|
| Topics | 14 | 10 / 10 |
| Quizzes | 23 | 16 |
| Labs | 8 | 3 |
| Practice-bank items | 13 | 11 |
| Tables | — | 2 |
| Omitted motion blocks | — | 6 |

Chapter 3 topics are `t16` through `t24`, plus `t33`, in source order. The JVM tests assert the ten topic IDs, learning numbers 31–40, source paths, 16 quiz references, three lab references, two tables, and exclusion of visual media. The fixture therefore already contains the Chapter 3 text/content-block migration; repeating that extraction is unnecessary.

## Confirmed technical state

- Kotlin model types cover topics, chapter groups, blocks, quizzes, practices, labs, scenarios and internal references.
- `ContentFixtureReader` currently reads chapter groups, topics, quizzes and labs.
- The Compose block renderer handles common text, table, callout, quiz and lab blocks. A practice reference still renders as a pending placeholder.
- The app navigation still uses a manually maintained `SeedData` list. The practice screen displays its five seeded items, not the 13 practice records in the fixture.
- Appendix navigation is present, but appendix content is not loaded from the fixture.
- CI runs Kotlin compilation, JVM unit tests, Android Lint and a complete Gradle build. It explicitly does not provision an emulator, so instrumentation tests are not run.
- The Python source-index validator exists, but the Android workflow does not invoke it. The validator also treats the `jsonschema` package as optional, so schema validation can be skipped if that dependency is absent.

## Gaps to close before declaring Phase 1 complete

1. Complete reader functions and tests for practice records (all five answer types), appendices, case scenarios and internal references.
2. Resolve the contradictory visual-omission metadata in the current fixture. The build policy removes image/SVG nodes and their captions/alt/accessibility descriptions, but one legacy `omission_policy.images` entry says captions and alt text are retained. The metadata must match the user's explicit policy: none of those descriptions are shipped.
3. Make schema validation mandatory and add a reproducible CI validation path for the fixture. Do not put the full source index or the HTML source into the APK.
4. Connect the migrated practice records to the Native practice experience only after the reader and answer mapping are tested.
5. Add emulator instrumentation coverage when a suitable emulator runner is available. The current successful CI is not evidence that instrumentation tests ran.

## Next bounded step

Close the contract/reader/validation gaps above without importing additional chapters. Keep the existing 14-topic fixture and its source hashes stable except for intentional, tested corrections. After that, verify the Chapter 3 practice/lab experience end-to-end on device. No merge to `main` is authorized.

## Update after merging Package 2 (decisions recorded)

- Static SVG diagrams, captions and accessibility labels are **kept** (the visual-media removal described above is superseded);
  only motion/animation and external image loading stay excluded. `tools/validate_native_fixture.py` now rejects external URLs
  and animated SVG instead of rejecting all visual fields.
- Quiz persistence follows the HTML source: only the per-topic aggregate `{correct,total}` is stored (Room schema version 2,
  no per-question table); per-question answered state lives in the process session, as in the source page session.
- There is one practice data path: fixture `practices` -> `PracticeEntry` (source identity/category) wrapping the domain
  `PracticeItem` (execution logic); per-practice progress is kept in `PracticeProgress(practiceId, answered, correct)`.
- Appendix B ports are extracted from the source `PORTS` array (33 rows, equal to the source JavaScript).
