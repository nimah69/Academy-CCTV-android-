#!/usr/bin/env python3
"""Generate NativeContentRegistry.kt using only the committed Kotlin lesson packs.

The Kotlin pack files are the source of truth. No HTML, source-index.json, or
legacy chapter fixture is read by this tool.
"""
import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "app/src/main/java/ir/cctvacademy/nativeapp/content"
REGISTRY = CONTENT / "NativeContentRegistry.kt"


def pack_name(chapter: int, topic_id: str) -> str:
    """Kotlin object name of a topic's pack, e.g. (1, "t1") -> Chapter01T1Pack."""
    return f"Chapter{chapter:02d}T{topic_id[1:]}Pack"


def kotlin_string(value: str) -> str:
    return json.loads('"' + value + '"')


def discover_packs() -> list[tuple[int, int, str]]:
    """Return (chapter number, in-chapter display order, Kotlin object name)."""
    entries = []
    seen_ids = set()
    for chapter in range(1, 29):
        directory = CONTENT / f"chapter{chapter:02d}"
        if not directory.is_dir():
            raise FileNotFoundError(f"Missing native chapter directory: {directory}")

        files = sorted(directory.glob(f"Chapter{chapter:02d}T*Pack.kt"))
        if not files:
            raise FileNotFoundError(f"No Kotlin lesson packs found for chapter {chapter}")

        chapter_group = None
        chapter_title = None
        display_orders = set()
        for path in files:
            source = path.read_text(encoding="utf-8")
            object_match = re.search(
                r"^object (Chapter\d{2}T\d+Pack) : NativeContentPack",
                source,
                re.M,
            )
            group_match = re.search(
                r'ChapterGroup\(\s*"([^"]+)"\s*,\s*"((?:\\.|[^"\\])*)"'
                r"\s*,\s*(\d+)\s*,\s*GroupKind\.([A-Z_]+)",
                source,
                re.S,
            )
            topic_match = re.search(
                r'AcademyTopic\(\s*id = "([^"]+)"[\s\S]*?displayOrder = (\d+)',
                source,
            )
            if not object_match or not group_match:
                raise ValueError(f"Cannot read pack metadata from {path.relative_to(ROOT)}")

            object_name = object_match.group(1)
            group_id, escaped_title, group_order, group_kind = group_match.groups()
            title = kotlin_string(escaped_title)

            if group_kind != "CHAPTER" or int(group_order) != chapter:
                raise ValueError(f"Unexpected chapter group metadata in {path.name}")

            # Chapter 28 intentionally keeps its navigation group while being rebuilt.
            if chapter == 28 and object_name == "Chapter28T0Pack":
                if topic_match:
                    raise ValueError("Chapter28T0Pack must not contain a lesson")
                if chapter_group is None:
                    chapter_group, chapter_title = group_id, title
                elif (group_id, title) != (chapter_group, chapter_title):
                    raise ValueError(f"Inconsistent chapter group metadata in chapter {chapter}")
                entries.append((chapter, 0, object_name))
                continue

            if not topic_match:
                raise ValueError(f"Missing topic metadata in {path.name}")
            topic_id, display_order_text = topic_match.groups()
            display_order = int(display_order_text)
            if not re.fullmatch(r"t\d+", topic_id):
                raise ValueError(f"Invalid native topic id {topic_id!r} in {path.name}")
            if object_name != pack_name(chapter, topic_id):
                raise ValueError(f"Pack name/topic id mismatch in {path.name}")
            if topic_id in seen_ids:
                raise ValueError(f"Duplicate native topic id: {topic_id}")
            if display_order < 1 or display_order in display_orders:
                raise ValueError(f"Invalid or duplicate displayOrder in chapter {chapter}: {display_order}")
            if chapter_group is None:
                chapter_group, chapter_title = group_id, title
            elif (group_id, title) != (chapter_group, chapter_title):
                raise ValueError(f"Inconsistent chapter group metadata in chapter {chapter}")

            seen_ids.add(topic_id)
            display_orders.add(display_order)
            entries.append((chapter, display_order, object_name))

    return sorted(entries, key=lambda item: (item[0], item[1], item[2]))


def render_registry(template: str) -> tuple[str, int]:
    entries = discover_packs()
    pattern = re.compile(
        r"(private val packs: List<NativeContentPack> = listOf\()([\s\S]*?)(\n    \))"
    )
    match = pattern.search(template)
    if not match:
        raise ValueError("Cannot locate NativeContentRegistry.packs declaration")
    body = "\n" + "".join(f"        {name},\n" for _, _, name in entries).rstrip("\n")
    rendered = template[:match.start(2)] + body + template[match.end(2):]
    return rendered, len(entries)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    template = REGISTRY.read_text(encoding="utf-8")
    rendered, count = render_registry(template)
    if args.check:
        if rendered != template:
            raise SystemExit("NativeContentRegistry.kt is stale; regenerate it from Kotlin packs.")
        print(f"PASS: NativeContentRegistry matches {count} Kotlin lesson packs")
        return
    if args.output is None:
        parser.error("--output is required unless --check is used")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(rendered, encoding="utf-8")
    print(f"Generated {args.output} from {count} Kotlin lesson packs")


if __name__ == "__main__":
    main()
