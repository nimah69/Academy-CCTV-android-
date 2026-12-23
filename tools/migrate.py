#!/usr/bin/env python3
"""Single entry point for deterministic, source-index-driven course migration.

The output is an audited intermediate bundle. It is not automatically packaged
into the Android app until native renderers and interaction adapters are verified.
"""
from __future__ import annotations

import argparse
import hashlib
import importlib.util
import json
import sys
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
ENGINE_PATH = ROOT / "tools" / "content-migration" / "migrate.py"
SPEC = importlib.util.spec_from_file_location("cctv_migration_engine", ENGINE_PATH)
if SPEC is None or SPEC.loader is None:
    raise RuntimeError(f"Cannot load migration engine: {ENGINE_PATH}")
ENGINE = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = ENGINE
SPEC.loader.exec_module(ENGINE)


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def inventory(index: dict[str, Any]) -> dict[str, Any]:
    topics = {str(t.get("html_id") or t.get("id")): t for t in index.get("topics", [])}
    chapters = []
    for order, chapter in enumerate(index.get("chapters", []), 1):
        ids = [str(x) for x in chapter.get("topic_ids", []) or []]
        chapter_topics = [topics[x] for x in ids if x in topics]
        learning_numbers = {t.get("learning_number") for t in chapter_topics}
        quizzes = [q for q in index.get("quizzes", []) if str(q.get("topic_html_id", "")) in set(ids)]
        labs = [lab for lab in index.get("labs", []) if str(lab.get("topic_html_id", "")) in set(ids)]
        practices = [
            item for bank in index.get("practice_banks", [])
            for item in bank.get("items", [])
            if item.get("t") in learning_numbers
        ]
        chapters.append({
            "order": order,
            "source_id": chapter.get("id") or chapter.get("html_id") or f"chapter-{order}",
            "title": str(chapter.get("title", "")),
            "topic_ids": ids,
            "counts": {
                "topics": len(ids),
                "quizzes": len(quizzes),
                "practices": len(practices),
                "labs": len(labs),
            },
        })
    return {
        "chapters": chapters,
        "totals": {
            "chapters": len(chapters),
            "topics": len(index.get("topics", [])),
            "quizzes": len(index.get("quizzes", [])),
            "practice_banks": len(index.get("practice_banks", [])),
            "practices": sum(len(x.get("items", [])) for x in index.get("practice_banks", [])),
            "labs": len(index.get("labs", [])),
            "appendices": len(index.get("appendices", [])),
            "scenarios": len(index.get("case_scenarios", [])),
            "internal_links": len(index.get("internal_links", [])),
        },
    }


def expected_topic_order(index: dict[str, Any]) -> list[str]:
    return [
        str(topic_id)
        for chapter in index.get("chapters", [])
        for topic_id in (chapter.get("topic_ids", []) or [])
    ]


def build_manifest(index: dict[str, Any], html_path: Path, bundle: dict[str, Any] | None = None) -> dict[str, Any]:
    source = index.get("source", {})
    data = inventory(index)
    converted_ids = [str(x.get("native_id")) for x in (bundle or {}).get("topics", [])]
    converted = set(converted_ids)
    for chapter in data["chapters"]:
        ids = chapter["topic_ids"]
        count = sum(x in converted for x in ids)
        chapter["migration"] = {
            "status": "CONVERTED" if count == len(ids) else ("PARTIAL" if count else "PENDING"),
            "converted_topics": count,
        }
    review_items = (bundle or {}).get("migration_audit", {}).get("review_items", [])
    return {
        "manifest_version": 1,
        "source": {
            "html_file": html_path.name,
            "html_sha256": digest(html_path),
            "index_file": "source-index.json",
            "index_html_sha256": source.get("sha256"),
        },
        "policy": {
            "ordering": "source-index chapters[].topic_ids; no manual chapter/topic map",
            "identity": "source HTML ids and stable source references",
            "unsupported_content": "preserve as review records; never silently discard",
            "visual_policy": "project-approved omission policy is recorded in the bundle",
            "status_meaning": "CONVERTED means extracted into the intermediate bundle, not yet rendered natively",
        },
        "inventory": data,
        "migration": {
            "status": "NEEDS_REVIEW" if review_items else "CONVERTED",
            "converted_topics": len(converted_ids),
            "expected_topics": len(expected_topic_order(index)),
            "review_items": len(review_items),
            "bundle_sha256": None,
        },
    }


def command_plan(args: argparse.Namespace) -> int:
    index = read_json(args.source_index)
    data = inventory(index)
    print(json.dumps(data, ensure_ascii=False, indent=2))
    return 0


def command_migrate(args: argparse.Namespace) -> int:
    index = read_json(args.source_index)
    html_hash = digest(args.html)
    expected_hash = index.get("source", {}).get("sha256") or index.get("counts", {}).get("html_sha256")
    if expected_hash and html_hash != expected_hash:
        raise ValueError(f"Source HTML SHA-256 mismatch: expected {expected_hash}, got {html_hash}")

    bundle = ENGINE.convert(index, args.html, None, None)
    validation = ENGINE.validate(index, bundle)
    if validation["status"] == "FAILED":
        raise ValueError("Bundle validation failed: " + "; ".join(validation["errors"]))

    expected_ids = expected_topic_order(index)
    actual_ids = [str(x.get("native_id")) for x in bundle.get("topics", [])]
    if actual_ids != expected_ids:
        raise ValueError("Topic order/coverage mismatch against source-index chapter order")

    args.output_dir.mkdir(parents=True, exist_ok=True)
    bundle_path = args.output_dir / "course.json"
    manifest_path = args.output_dir / "manifest.json"
    bundle_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    manifest = build_manifest(index, args.html, bundle)
    manifest["migration"]["bundle_sha256"] = digest(bundle_path)
    manifest["migration"]["validation"] = validation
    manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(json.dumps({
        "status": manifest["migration"]["status"],
        "bundle": str(bundle_path),
        "manifest": str(manifest_path),
        "source_sha256": html_hash,
        "bundle_sha256": manifest["migration"]["bundle_sha256"],
        "inventory": manifest["inventory"]["totals"],
        "validation": validation,
    }, ensure_ascii=False, indent=2))
    return 0 if validation["status"] != "FAILED" else 2


def command_validate(args: argparse.Namespace) -> int:
    index = read_json(args.source_index)
    bundle_path = args.output_dir / "course.json"
    manifest_path = args.output_dir / "manifest.json"
    if not bundle_path.is_file() or not manifest_path.is_file():
        raise FileNotFoundError("Expected course.json and manifest.json; run migrate first")
    bundle = read_json(bundle_path)
    manifest = read_json(manifest_path)
    validation = ENGINE.validate(index, bundle)
    actual_hash = digest(bundle_path)
    expected_hash = manifest.get("migration", {}).get("bundle_sha256")
    errors = list(validation["errors"])
    if expected_hash != actual_hash:
        errors.append("Bundle hash does not match manifest")
    if manifest.get("source", {}).get("html_sha256") != digest(args.html):
        errors.append("Source HTML hash does not match manifest")
    expected_ids = expected_topic_order(index)
    actual_ids = [str(x.get("native_id")) for x in bundle.get("topics", [])]
    if actual_ids != expected_ids:
        errors.append("Topic order/coverage mismatch against source-index")
    result = {**validation, "errors": errors, "status": "FAILED" if errors else validation["status"]}
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 2 if errors else (1 if result["status"] == "NEEDS_REVIEW" else 0)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    plan = sub.add_parser("plan", help="show all chapters and source inventory in source order")
    plan.add_argument("--source-index", required=True, type=Path)
    plan.set_defaults(func=command_plan)

    for name, func in (("migrate", command_migrate), ("validate", command_validate)):
        cmd = sub.add_parser(name, help=f"{name} the complete course as one ordered bundle")
        cmd.add_argument("--source-index", required=True, type=Path)
        cmd.add_argument("--html", required=True, type=Path)
        cmd.add_argument("--output-dir", type=Path, default=Path("build/migration"))
        cmd.set_defaults(func=func)

    args = parser.parse_args()
    try:
        return args.func(args)
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
