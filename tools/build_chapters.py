#!/usr/bin/env python3
"""Build native bundles for source-index chapters 7-27 without dropping bank-host topics."""
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("chapter_engine", ROOT / "tools/content-migration/migrate.py")
if spec is None or spec.loader is None:
    raise RuntimeError("Cannot load migration engine")
engine = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = engine
spec.loader.exec_module(engine)

# JavaScript-only summary/filter scaffolding; explanatory lesson text is retained.
WIDGET_CLASSES = {"pq-sum", "pq-bar"}


def bank_topic_map(index):
    if len(index.get("chapters", [])) < 27:
        raise RuntimeError("source-index must declare chapter 27")
    topic_ids = [str(x) for x in index["chapters"][26].get("topic_ids", [])]
    banks = index.get("practice_banks", [])
    if len(topic_ids) != len(banks):
        raise RuntimeError(
            f"Chapter 27 has {len(topic_ids)} bank hosts but source has {len(banks)} practice banks"
        )
    result = {}
    for topic_id, bank in zip(topic_ids, banks):
        number = int(bank.get("bank", 0))
        if not topic_id or number <= 0 or number in result.values():
            raise RuntimeError(f"Invalid or duplicate practice bank mapping: {topic_id} -> {number}")
        result[topic_id] = number
    return result


def attach_practice_banks(index, bundle):
    mapping = bank_topic_map(index)
    expected_ids = [str(x) for x in index["chapters"][26].get("topic_ids", [])]
    actual_ids = [t["native_id"] for t in bundle["topics"]]
    if actual_ids != expected_ids:
        raise RuntimeError("Chapter 27 topic order/coverage mismatch before practice-bank attachment")

    records = engine.convert_practices(index, [{"topic": t} for t in index["topics"]])
    bundle["practices"] = [p for p in records if p["bank_number"] in mapping.values()]
    for topic in bundle["topics"]:
        tid = topic["native_id"]
        # These are empty JavaScript UI mounts/counters, not educational text.
        blocks = [b for b in topic["blocks"] if not WIDGET_CLASSES & set(b.get("classes", []))]
        order = max((b["order"] for b in blocks), default=0)
        for record in bundle["practices"]:
            if record["bank_number"] == mapping[tid]:
                order += 1
                blocks.append(engine.make_reference_block(tid, "practice_ref", record, order))
        topic["blocks"] = blocks

    expected_counts = {
        int(bank["bank"]): len(bank.get("items", []))
        for bank in index.get("practice_banks", [])
    }
    actual_counts = {
        number: sum(1 for item in bundle["practices"] if item["bank_number"] == number)
        for number in expected_counts
    }
    if actual_counts != expected_counts:
        raise RuntimeError(f"Practice-bank coverage mismatch: expected={expected_counts}, actual={actual_counts}")


def main():
    index = engine.load_json(ROOT / "source/source-index.json")
    # Chapter 28 is a separately authored AFTA supplement; source-index chapter 28 is
    # appendix navigation and intentionally has no lesson topics.
    chapter_numbers = range(7, min(len(index.get("chapters", [])), 27) + 1)
    for number in chapter_numbers:
        bundle = engine.convert(index, None, str(number), None)
        report = engine.validate(index, bundle)
        if report["errors"]:
            raise RuntimeError(json.dumps(report, ensure_ascii=False))
        expected = index["chapters"][number - 1]["topic_ids"]
        if [t["native_id"] for t in bundle["topics"]] != expected:
            raise RuntimeError(f"Chapter {number} topic order mismatch")
        if number == 27:
            attach_practice_banks(index, bundle)
        target = ROOT / f"app/src/main/assets/chapter-{number:02d}-native.json"
        target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
        counts = {k: len(bundle[k]) for k in ("topics", "quizzes", "practices", "labs")}
        print(json.dumps({"chapter": number, **counts, "validation": report}, ensure_ascii=False))


if __name__ == "__main__":
    main()
