#!/usr/bin/env python3
"""Build the native bundles of chapters 7 and later from the audited source; never execute source JS."""
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CHAPTERS = (7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27)

spec = importlib.util.spec_from_file_location("chapter_engine", ROOT / "tools/content-migration/migrate.py")
if spec is None or spec.loader is None:
    raise RuntimeError("Cannot load migration engine")
engine = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = engine
spec.loader.exec_module(engine)


# Chapter 27 topics are the hosts of practice banks 1-7. t371 (bank 8) is the picture-based
# exercise page and is excluded together with all visual content.
BANK_TOPICS = {f"t{363 + bank}": bank for bank in range(1, 8)}
EXCLUDED_TOPICS = {"t371"}
WIDGET_CLASSES = {"pq-sum", "pq-bar"}  # JavaScript counters and filters, not lesson text


def attach_practice_banks(index, bundle):
    bundle["topics"] = [t for t in bundle["topics"] if t["native_id"] not in EXCLUDED_TOPICS]
    bundle["chapter_groups"][0]["topic_ids"] = [t["native_id"] for t in bundle["topics"]]
    bundle["fixture_scope"]["topic_ids"] = [t["native_id"] for t in bundle["topics"]]
    records = engine.convert_practices(index, [{"topic": t} for t in index["topics"]])
    bundle["practices"] = [p for p in records if p["bank_number"] in BANK_TOPICS.values()]
    for topic in bundle["topics"]:
        tid = topic["native_id"]
        blocks = [b for b in topic["blocks"] if not WIDGET_CLASSES & set(b.get("classes", []))]
        order = max((b["order"] for b in blocks), default=0)
        for record in bundle["practices"]:
            if record["bank_number"] == BANK_TOPICS[tid]:
                order += 1
                blocks.append(engine.make_reference_block(tid, "practice_ref", record, order))
        topic["blocks"] = blocks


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
        if number == 27:
            attach_practice_banks(index, bundle)
            expected = [t for t in expected if t not in EXCLUDED_TOPICS]
            if [t["native_id"] for t in bundle["topics"]] != expected:
                raise RuntimeError("Chapter 27 topic order mismatch")
        # Appendices and scenarios have separate migration paths.
        bundle["appendices"] = []
        bundle["scenarios"] = []
        target = ROOT / f"app/src/main/assets/chapter-{number:02d}-native.json"
        target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
        counts = {k: len(bundle[k]) for k in ("topics", "quizzes", "practices", "labs")}
        print(json.dumps({"chapter": number, **counts, "validation": report}, ensure_ascii=False))


if __name__ == "__main__":
    main()
