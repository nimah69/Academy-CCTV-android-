# CCTV Academy content migration tool

Python 3.10+; standard library only. The tool reads the source index and the exact
HTML file supplied by the operator. It never executes source JavaScript, downloads
remote media, or silently drops unsupported elements.

## Commands

\`\`\`bash
python tools/content-migration/migrate.py audit --source-index /path/source-index.json --html /path/index.html
python tools/content-migration/migrate.py audit --source-index /path/source-index.json --chapter 1
python tools/content-migration/migrate.py convert --source-index /path/source-index.json --html /path/index.html --chapter 1 --output build/chapter-1.json
python tools/content-migration/migrate.py validate --source-index /path/source-index.json --html /path/index.html --output build/chapter-1.json
python -m unittest discover -s tools/content-migration -p 'test_*.py'
\`\`\`

\`--chapter\` accepts its one-based source order, source id, or exact title.
\`--topic\` accepts an HTML topic id (for example \`t14\`). A topic filter may be
combined with a chapter filter.

## Safety and completeness contract

* Source identity is checked with SHA-256 before conversion.
* Chapter/topic ordering comes from \`chapters[].topic_ids\`, not a hard-coded map.
* Every converted block has a stable id, source path, source reference and raw-fragment hash.
* Active scripts/embedded executable content are never evaluated or copied as executable code.
* Unknown elements and visual assets are retained as explicit review records, not silently discarded.
* This initial engine converts conservative structural HTML blocks only. Quiz, practice,
  lab, appendix, scenario and internal-reference adapters are intentionally reported
  as outstanding source inventory and must be implemented/validated before a full-course
  migration can be marked PASS.
* A partial import is always NEEDS_REVIEW; a successful JSON write is not a claim that
  educational content is fully migrated.

## Native contract

The emitted bundle follows the existing schema-v1 top-level structure and block
vocabulary. It is an intermediate migration artifact, not yet a replacement for
\`content-samples-v1.json\`. Do not package it in the Android app until the remaining
adapters and the repository's JSON Schema/privacy validation pass.
