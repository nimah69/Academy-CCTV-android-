#!/usr/bin/env python3
"""Build the native bundles of chapters 7 and later from the audited source; never execute source JS."""
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CHAPTERS = (7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23)

spec = importlib.util.spec_from_file_location("chapter_engine", ROOT / "tools/content-migration/migrate.py")
if spec is None or spec.loader is None:
    raise RuntimeError("Cannot load migration engine")
engine = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = engine
spec.loader.exec_module(engine)


# Explicit allowlist: only independently reviewed non-cyber topics.
# Remaining topics in these chapters are intentionally not migrated.
PARTIAL = {24: ("t350", "t351", "t355", "t359"),
           25: ("t373",), 26: ("t376", "t379")}


def partial_bundle(index, number, ids):
    pieces = []
    for tid in ids:
        part = engine.convert(index, ROOT / "source/index.html", str(number), tid)
        report = engine.validate(index, part)
        if report["errors"]:
            raise RuntimeError(json.dumps(report, ensure_ascii=False))
        pieces.append(part)
    bundle = pieces[0]
    for key in ("topics", "quizzes", "practices", "labs", "internal_references"):
        bundle[key] = [item for part in pieces for item in part[key]]
    bundle["chapter_groups"][0]["topic_ids"] = list(ids)
    bundle["fixture_scope"]["topic_ids"] = list(ids)
    bundle["fixture_scope"]["topic_filter"] = "explicit-non-cyber-allowlist"
    bundle["appendices"] = []
    bundle["scenarios"] = []
    bundle["migration_audit"]["status"] = "PARTIAL"
    bundle["migration_audit"]["review_items"] = []
    bundle["migration_audit"]["converted_counts"] = {
        key: len(bundle[key]) for key in
        ("topics", "quizzes", "practices", "labs", "appendices", "scenarios", "internal_references")
    }
    return bundle


def main():
    index = engine.load_json(ROOT / "source/source-index.json")
    for number in CHAPTERS:
        bundle = engine.convert(index, ROOT / "source/index.html", str(number), None)
        report = engine.validate(index, bundle)
        if report["errors"]:
            raise RuntimeError(json.dumps(report, ensure_ascii=False))
        expected = index["chapters"][number - 1]["topic_ids"]
        if [t["native_id"] for t in bundle["topics"]] != expected:
            raise RuntimeError(f"Chapter {number} topic order mismatch")
        # Appendices and scenarios have separate migration paths.
        bundle["appendices"] = []
        bundle["scenarios"] = []
        target = ROOT / f"app/src/main/assets/chapter-{number:02d}-native.json"
        target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
        counts = {k: len(bundle[k]) for k in ("topics", "quizzes", "practices", "labs")}
        print(json.dumps({"chapter": number, **counts, "validation": report}, ensure_ascii=False))

    for number, ids in PARTIAL.items():
        bundle = partial_bundle(index, number, ids)
        target = ROOT / f"app/src/main/assets/chapter-{number:02d}-native.json"
        target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\\n", encoding="utf-8")
        print(f"Partial chapter {number}: {len(bundle['topics'])} topics")


if __name__ == "__main__":
    main()
