#!/usr/bin/env python3
"""Single orchestrator for source-index-driven migration of the complete CCTV Academy."""
from __future__ import annotations

import argparse
import gzip
import hashlib
import importlib.util
import json
import subprocess
import sys
import shutil
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "tools"
ENGINE_PATH = TOOLS / "content-migration" / "migrate.py"
SPEC = importlib.util.spec_from_file_location("cctv_migration_engine", ENGINE_PATH)
if SPEC is None or SPEC.loader is None:
    raise RuntimeError(f"Cannot load migration engine: {ENGINE_PATH}")
ENGINE = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = ENGINE
SPEC.loader.exec_module(ENGINE)

# Specialized adapters are retained where the source stores interactive data in JS.
# Every other appendix uses the common static-content adapter.
SPECIAL_APPENDIX_BUILDERS = {
    "apA": ("build_appendix_a.py", "glossary"),
    "apB": ("existing-packaged-asset", "packaged"),
    "apC": ("existing-packaged-asset", "packaged"),
    "apD": ("build_appendix_d.py", "static"),
    "apE": ("build_appendix_e.py", "positional"),
    "apG": ("existing-packaged-asset", "packaged"),
    "apH": ("build_appendix_h.py", "interview"),
    "apI": ("existing-packaged-asset", "packaged"),
}
APPENDIX_VALIDATORS = {
    "apA": ("validate_appendix_a.py", "asset"),
    "apC": ("validate_appendix_c.py", "asset"),
    "apD": ("validate_appendix_d.py", "asset"),
    "apE": ("validate_appendix_e.py", "asset"),
    "apF": ("validate_appendix_f.py", "asset"),
    "apG": ("validate_appendix_g.py", "asset"),
    "apH": ("validate_appendix_h.py", "positional"),
    "apI": ("validate_appendix_i.py", "asset"),
}


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def inventory(index: dict[str, Any]) -> dict[str, Any]:
    topics = {str(t.get("html_id") or t.get("id")): t for t in index.get("topics", [])}
    chapters = []
    for order, chapter in enumerate(index.get("chapters", []), 1):
        ids = [str(x) for x in chapter.get("topic_ids", []) or []]
        chapter_set = set(ids)
        chapter_topics = [topics[x] for x in ids if x in topics]
        learning_numbers = {t.get("learning_number") for t in chapter_topics}
        quizzes = [q for q in index.get("quizzes", []) if str(q.get("topic_html_id", "")) in chapter_set]
        labs = [lab for lab in index.get("labs", []) if str(lab.get("topic_html_id", "")) in chapter_set]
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
            "counts": {"topics": len(ids), "quizzes": len(quizzes),
                       "practices": len(practices), "labs": len(labs)},
        })
    return {
        "chapters": chapters,
        "appendices": [
            {"order": i, "source_id": str(a.get("html_id", "")), "title": str(a.get("title", "")),
             "builder": SPECIAL_APPENDIX_BUILDERS.get(str(a.get("html_id")), ("build_appendix_static.py", "static"))[0],
             "validator": APPENDIX_VALIDATORS.get(str(a.get("html_id")), (None, None))[0] or "generic-gzip-json"}
            for i, a in enumerate(index.get("appendices", []), 1)
        ],
        "totals": {
            "chapters": len(chapters), "topics": len(index.get("topics", [])),
            "quizzes": len(index.get("quizzes", [])),
            "practice_banks": len(index.get("practice_banks", [])),
            "practices": sum(len(x.get("items", [])) for x in index.get("practice_banks", [])),
            "labs": len(index.get("labs", [])), "appendices": len(index.get("appendices", [])),
            "scenarios": len(index.get("case_scenarios", [])),
            "internal_links": len(index.get("internal_links", [])),
        },
    }


def expected_topic_order(index: dict[str, Any]) -> list[str]:
    return [str(topic_id) for chapter in index.get("chapters", [])
            for topic_id in (chapter.get("topic_ids", []) or [])]


def appendix_asset_name(html_id: str) -> str:
    suffix = "-interview" if html_id == "apH" else ""
    return f"appendix-{html_id[-1].lower()}{suffix}-native.json.gz"


def appendix_builder_command(html_id: str, source_index: Path, output: Path) -> list[str]:
    py = sys.executable
    script, mode = SPECIAL_APPENDIX_BUILDERS.get(html_id, ("build_appendix_static.py", "static"))
    target = TOOLS / script
    if mode == "positional":
        return [py, str(target), str(source_index), str(output)]
    if mode == "interview":
        return [py, str(target), "--output", str(output)]
    command = [py, str(target)]
    if script == "build_appendix_static.py":
        command += ["--appendix", html_id]
    return command + ["--source-index", str(source_index), "--output", str(output)]


def appendix_validator_command(html_id: str, asset: Path) -> list[str] | None:
    spec = APPENDIX_VALIDATORS.get(html_id)
    if not spec:
        return None
    script, mode = spec
    if mode == "positional":
        return [sys.executable, str(TOOLS / script), str(asset)]
    return [sys.executable, str(TOOLS / script), "--asset", str(asset)]


def run_checked(command: list[str], label: str) -> str:
    result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True)
    if result.returncode:
        raise RuntimeError(
            f"{label} failed (exit {result.returncode})\n"
            f"COMMAND: {' '.join(command)}\nSTDOUT:\n{result.stdout}\nSTDERR:\n{result.stderr}"
        )
    return result.stdout.strip()


def validate_generic_appendix(asset: Path, html_id: str,
                              index: dict[str, Any] | None = None) -> dict[str, Any]:
    with gzip.open(asset, "rt", encoding="utf-8") as stream:
        data = json.load(stream)
    expected = f"appendix:{html_id}"
    if data.get("native_id") != expected or data.get("source_html_id") != html_id:
        raise ValueError(f"{asset.name}: appendix identity mismatch")
    actual_hash = data.get("source_content_html_sha256") or data.get("source_html_sha256")
    if not actual_hash:
        raise ValueError(f"{asset.name}: source HTML/content hash missing")
    if index is not None:
        source_item = next((item for item in index.get("appendices", [])
                            if item.get("html_id") == html_id), None)
        if source_item is None:
            raise ValueError(f"{asset.name}: appendix missing from source-index")
        expected_content_hash = ENGINE.sha(str(source_item.get("content_html", "")))
        if data.get("source_content_html_sha256") and data["source_content_html_sha256"] != expected_content_hash:
            raise ValueError(f"{asset.name}: source content hash mismatch")
    return {"status": "PASS", "native_id": data["native_id"], "source_hash": actual_hash}


def build_appendices(index: dict[str, Any], source_index: Path,
                     output_dir: Path) -> list[dict[str, Any]]:
    appendix_dir = output_dir / "appendices"
    appendix_dir.mkdir(parents=True, exist_ok=True)
    results = []
    for item in index.get("appendices", []):
        html_id = str(item.get("html_id", ""))
        if not html_id:
            raise ValueError("Appendix without stable html_id in source-index")
        asset = appendix_dir / appendix_asset_name(html_id)
        script, mode = SPECIAL_APPENDIX_BUILDERS.get(
            html_id, ("build_appendix_static.py", "static")
        )
        if mode == "packaged":
            packaged = ROOT / "app/src/main/assets" / appendix_asset_name(html_id)
            if not packaged.is_file():
                raise FileNotFoundError(f"Missing existing validated appendix asset: {packaged}")
            shutil.copyfile(packaged, asset)
            builder_output = f"Reused existing packaged asset: {packaged.relative_to(ROOT)}"
            builder_name = "existing-packaged-asset"
        else:
            command = appendix_builder_command(html_id, source_index, asset)
            builder_output = run_checked(command, f"build {html_id}")
            builder_name = Path(command[1]).name
        validator = appendix_validator_command(html_id, asset)
        if validator:
            validation_output = run_checked(validator, f"validate {html_id}")
            validation = {"status": "PASS", "output": validation_output[-1200:]}
        else:
            validation = validate_generic_appendix(asset, html_id, index)
        results.append({
            "html_id": html_id, "title": str(item.get("title", "")),
            "asset": str(asset.relative_to(output_dir)), "sha256": digest(asset),
            "bytes": asset.stat().st_size, "builder": builder_name,
            "validator": Path(validator[1]).name if validator else "generic-gzip-json",
            "status": "PASS", "build_output": builder_output[-600:], "validation": validation,
        })
    return results


def build_manifest(index: dict[str, Any], bundle: dict[str, Any] | None = None,
                   appendix_results: list[dict[str, Any]] | None = None,
                   source_index: Path | None = None) -> dict[str, Any]:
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
    appendix_results = appendix_results or []
    passed_appendices = {x["html_id"] for x in appendix_results if x["status"] == "PASS"}
    for appendix in data["appendices"]:
        appendix["migration_status"] = "CONVERTED" if appendix["source_id"] in passed_appendices else "PENDING"
    return {
        "manifest_version": 2,
        "source": {"index_file": "source-index.json",
                   "index_sha256": digest(source_index) if source_index else None,
                   "index_html_sha256": index.get("source", {}).get("sha256")
                       or index.get("counts", {}).get("html_sha256")},
        "policy": {
            "ordering": "source-index chapters[].topic_ids and appendices[]; no manual chapter/topic map",
            "identity": "stable source HTML ids and source references",
            "unsupported_content": "preserve as review records; never silently discard",
            "status_meaning": "CONVERTED means extracted and validated as an intermediate/native data asset; renderer parity is tracked separately",
        },
        "inventory": data,
        "migration": {
            "status": "NEEDS_REVIEW" if review_items else "CONVERTED",
            "converted_topics": len(converted_ids),
            "expected_topics": len(expected_topic_order(index)),
            "review_items": len(review_items),
            "converted_appendices": len(passed_appendices),
            "expected_appendices": len(index.get("appendices", [])),
            "appendices": appendix_results,
            "bundle_sha256": None,
        },
    }


def collection_coverage_errors(index: dict[str, Any], bundle: dict[str, Any]) -> list[str]:
    """Fail on missing top-level educational records, even when individual parsers are permissive."""
    expected = {
        "topics": len(index.get("topics", [])),
        "quizzes": len(index.get("quizzes", [])),
        "practices": sum(len(bank.get("items", [])) for bank in index.get("practice_banks", [])),
        "labs": len(index.get("labs", [])),
        "appendices": len(index.get("appendices", [])),
        "scenarios": len(index.get("case_scenarios", [])),
    }
    errors = []
    for key, count in expected.items():
        actual = len(bundle.get(key, []))
        if actual != count:
            errors.append(f"{key} coverage mismatch: expected {count}, got {actual}")

    expected_practice_ids = {
        str(item.get("id", ""))
        for bank in index.get("practice_banks", [])
        for item in bank.get("items", [])
    }
    actual_practice_ids = {str(item.get("source_practice_id", "")) for item in bundle.get("practices", [])}
    if expected_practice_ids != actual_practice_ids:
        missing = sorted(expected_practice_ids - actual_practice_ids)
        extra = sorted(actual_practice_ids - expected_practice_ids)
        errors.append(f"practice ID coverage mismatch: missing={missing[:10]}, extra={extra[:10]}")
    return errors


def command_plan(args: argparse.Namespace) -> int:
    index = read_json(args.source_index)
    print(json.dumps(inventory(index), ensure_ascii=False, indent=2))
    return 0


def command_migrate(args: argparse.Namespace) -> int:
    index = read_json(args.source_index)
    bundle = ENGINE.convert(index, None, None, None)
    validation = ENGINE.validate(index, bundle)
    if validation["status"] == "FAILED":
        raise ValueError("Bundle validation failed: " + "; ".join(validation["errors"]))
    expected_ids = expected_topic_order(index)
    actual_ids = [str(x.get("native_id")) for x in bundle.get("topics", [])]
    if actual_ids != expected_ids:
        raise ValueError("Topic order/coverage mismatch against source-index chapter order")
    coverage_errors = collection_coverage_errors(index, bundle)
    if coverage_errors:
        raise ValueError("Educational record coverage failed: " + "; ".join(coverage_errors))

    args.output_dir.mkdir(parents=True, exist_ok=True)
    bundle_path = args.output_dir / "course.json"
    manifest_path = args.output_dir / "manifest.json"
    bundle_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    appendix_results = build_appendices(index, args.source_index, args.output_dir)
    manifest = build_manifest(index, bundle, appendix_results, args.source_index)
    manifest["migration"]["bundle_sha256"] = digest(bundle_path)
    manifest["migration"]["validation"] = validation
    manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(json.dumps({
        "status": manifest["migration"]["status"],
        "bundle": str(bundle_path), "manifest": str(manifest_path),
        "source_sha256": manifest["source"]["index_html_sha256"], "bundle_sha256": manifest["migration"]["bundle_sha256"],
        "inventory": manifest["inventory"]["totals"],
        "appendices": [{"id": x["html_id"], "status": x["status"], "asset": x["asset"]} for x in appendix_results],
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
    errors = list(validation["errors"])
    errors.extend(collection_coverage_errors(index, bundle))
    if manifest.get("migration", {}).get("bundle_sha256") != digest(bundle_path):
        errors.append("Bundle hash does not match manifest")
    if manifest.get("source", {}).get("index_sha256") != digest(args.source_index):
        errors.append("source-index.json hash does not match manifest")
    expected_ids = expected_topic_order(index)
    actual_ids = [str(x.get("native_id")) for x in bundle.get("topics", [])]
    if actual_ids != expected_ids:
        errors.append("Topic order/coverage mismatch against source-index")
    appendix_results = []
    for item in index.get("appendices", []):
        html_id = str(item.get("html_id", ""))
        asset = args.output_dir / "appendices" / appendix_asset_name(html_id)
        if not asset.is_file():
            errors.append(f"Missing appendix asset: {html_id}")
            continue
        try:
            validator = appendix_validator_command(html_id, asset)
            if validator:
                run_checked(validator, f"validate {html_id}")
            else:
                validate_generic_appendix(asset, html_id, index)
            appendix_results.append({"html_id": html_id, "status": "PASS", "sha256": digest(asset)})
        except Exception as exc:
            errors.append(str(exc))
    result = {**validation, "errors": errors,
              "status": "FAILED" if errors else validation["status"],
              "appendices_validated": len(appendix_results)}
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 2 if errors else (1 if result["status"] == "NEEDS_REVIEW" else 0)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    plan = sub.add_parser("plan", help="show every chapter and appendix in source order")
    plan.add_argument("--source-index", required=True, type=Path)
    plan.set_defaults(func=command_plan)
    for name, func in (("migrate", command_migrate), ("validate", command_validate)):
        cmd = sub.add_parser(name, help=f"{name} the complete course and all appendices")
        cmd.add_argument("--source-index", required=True, type=Path)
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
