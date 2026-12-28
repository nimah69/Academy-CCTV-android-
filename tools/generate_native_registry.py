#!/usr/bin/env python3
"""Generate a review-only NativeContentRegistry.kt from source order and emitted pack files."""
import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "app/src/main/java/ir/cctvacademy/nativeapp/content"
REGISTRY = CONTENT / "NativeContentRegistry.kt"


def pack_name(chapter: int, topic_id: str) -> str:
    return f"Chapter{chapter:02d}{topic_id[:1].upper() + topic_id[1:]}Pack"


def expected_packs(source_index: Path, chapter28_fixture: Path) -> list[tuple[int, str]]:
    index = json.loads(source_index.read_text(encoding="utf-8"))
    packs = []
    for chapter_number, chapter in enumerate(index.get("chapters", []), 1):
        if chapter_number == 28:
            continue  # Source-index chapter 28 is appendix navigation; AFTA is separate.
        for topic_id in chapter.get("topic_ids", []):
            packs.append((chapter_number, str(topic_id)))

    afta = json.loads(chapter28_fixture.read_text(encoding="utf-8"))
    for topic in afta.get("topics", []):
        packs.append((28, str(topic["native_id"])))
    return packs


def generate(output: Path, source_index: Path, chapter28_fixture: Path) -> dict:
    entries = expected_packs(source_index, chapter28_fixture)
    names = [pack_name(chapter, topic_id) for chapter, topic_id in entries]
    if len(names) != len(set(names)):
        raise ValueError("Duplicate Kotlin pack object names in source inventory")

    missing = [
        f"chapter{chapter:02d}/{name}.kt"
        for (chapter, _), name in zip(entries, names)
        if not (CONTENT / f"chapter{chapter:02d}" / f"{name}.kt").is_file()
    ]
    if missing:
        raise FileNotFoundError("Missing generated Native packs: " + ", ".join(missing[:20]))

    template = REGISTRY.read_text(encoding="utf-8")
    pattern = re.compile(
        r"(private val packs: List<NativeContentPack> = listOf\()([\s\S]*?)(\n    \))"
    )
    match = pattern.search(template)
    if not match:
        raise ValueError("Cannot locate NativeContentRegistry.packs declaration")
    body = "\n" + "".join(f"        {name},\n" for name in names).rstrip("\n")
    rendered = template[:match.start(2)] + body + template[match.end(2):]
    rendered = rendered.replace(
        " * Chapters 1-6 are complete; other chapters still come from the legacy JSON fallback.",
        " * Generated from source-index topic order; each lesson has one explicit Kotlin pack owner.",
    )
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(rendered, encoding="utf-8")
    return {
        "status": "PASS",
        "pack_count": len(names),
        "source_topics": sum(1 for chapter, _ in entries if chapter != 28),
        "afta_topics": sum(1 for chapter, _ in entries if chapter == 28),
        "registry_output": str(output),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source-index", type=Path, default=ROOT / "source/source-index.json")
    parser.add_argument("--chapter28-fixture", type=Path,
                        default=ROOT / "app/src/main/assets/chapter-28-native.json")
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    print(json.dumps(generate(args.output, args.source_index, args.chapter28_fixture),
                     ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
