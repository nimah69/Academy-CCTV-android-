#!/usr/bin/env python3
"""Generate the compact course index from committed Kotlin content packs.

This index is navigation metadata only. Lesson text and behavior remain owned by
NativeContentRegistry and the Kotlin pack files.
"""
import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "app/src/main/java/ir/cctvacademy/nativeapp/content"
REGISTRY = CONTENT / "NativeContentRegistry.kt"
APPENDIX_REGISTRY = CONTENT / "appendices/NativeAppendixRegistry.kt"
OUTPUT = ROOT / "source/source-index.native.json"


def kotlin_string(value: str) -> str:
    return json.loads('"' + value + '"')


def build_index() -> dict:
    registry = REGISTRY.read_text(encoding="utf-8")
    appendix_registry = APPENDIX_REGISTRY.read_text(encoding="utf-8")
    packs = re.findall(r"^\s+(Chapter(\d{2})T(\d+)Pack),$", registry, re.M)
    if not packs:
        raise ValueError("NativeContentRegistry contains no chapter packs")

    chapters = {}
    topics = []
    seen = set()
    for pack_name, chapter_text, topic_number in packs:
        chapter = int(chapter_text)
        if pack_name == "Chapter28T0Pack":
            continue
        topic_id = "t" + topic_number
        if topic_id in seen:
            raise ValueError(f"Duplicate native topic id: {topic_id}")
        seen.add(topic_id)
        pack_file = CONTENT / f"chapter{chapter:02d}" / f"{pack_name}.kt"
        if not pack_file.is_file():
            raise FileNotFoundError(pack_file)
        source = pack_file.read_text(encoding="utf-8")
        topic_match = re.search(r'AcademyTopic\(\s*id = "([^"]+)"', source)
        if not topic_match or topic_match.group(1) != topic_id:
            raise ValueError(f"{pack_name} does not own expected topic {topic_id}")
        group = re.search(
            r'ChapterGroup\(\s*"([^"]+)"\s*,\s*"((?:\\.|[^"\\])*)"'
            r'\s*,\s*(\d+)\s*,\s*GroupKind\.([A-Z_]+)',
            source,
            re.S,
        )
        if not group:
            raise ValueError(f"{pack_name} has no ChapterGroup")
        group_id, raw_title, display_order, kind = group.groups()
        title = kotlin_string(raw_title)
        if kind != "CHAPTER" or int(display_order) != chapter:
            raise ValueError(f"Unexpected chapter group metadata in {pack_name}")
        current = chapters.setdefault(chapter, {
            "id": group_id, "number": chapter, "title": title, "topic_ids": []
        })
        if current["id"] != group_id or current["title"] != title:
            raise ValueError(f"Inconsistent chapter group in chapter {chapter}")
        current["topic_ids"].append(topic_id)
        topics.append({"pack": pack_name, "chapter": chapter, "id": topic_id})

    if sorted(chapters) != list(range(1, 29)):
        raise ValueError("Expected exactly 28 native chapter groups")
    appendix_ids = sorted(set(re.findall(r'"(ap[A-I])" ->', appendix_registry)) | {"apE", "apH"})
    if appendix_ids != [f"ap{letter}" for letter in "ABCDEFGHI"]:
        raise ValueError("Native appendix registry must cover A-I")

    return {
        "schema_version": 1,
        "generated_from": {
            "kind": "native-kotlin",
            "content_registry": "app/src/main/java/ir/cctvacademy/nativeapp/content/NativeContentRegistry.kt",
            "appendix_registry": "app/src/main/java/ir/cctvacademy/nativeapp/content/appendices/NativeAppendixRegistry.kt",
        },
        "counts": {
            "chapter_groups": len(chapters),
            "topics": len(topics),
            "appendices": len(appendix_ids),
        },
        "chapters": [chapters[n] for n in sorted(chapters)],
        "topics": topics,
        "appendices": appendix_ids,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=OUTPUT)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    rendered = json.dumps(build_index(), ensure_ascii=False, indent=2) + "\n"
    if args.check:
        if not args.output.is_file() or args.output.read_text(encoding="utf-8") != rendered:
            raise SystemExit("Native source index is stale; regenerate and commit it.")
        print(f"PASS: {args.output} matches Kotlin registries")
    else:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(rendered, encoding="utf-8")
        print(f"Generated {args.output}")


if __name__ == "__main__":
    main()
