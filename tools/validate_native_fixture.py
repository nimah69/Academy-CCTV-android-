#!/usr/bin/env python3
"""Mandatory, source-independent validation for the sanitized Native sample fixture."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from jsonschema import Draft202012Validator


FORBIDDEN_VISUAL_KEYS = {
    "caption",
    "alt_text",
    "accessibility_label",
    "svg_markup",
    "placeholder_state",
    "visual_description",
    "image_description",
    "diagram_description",
}


def walk(value, location="$"):
    if isinstance(value, dict):
        for key, child in value.items():
            current = f"{location}.{key}"
            if key in FORBIDDEN_VISUAL_KEYS and child not in (None, "", [], {}):
                raise ValueError(f"visual description/media field is not allowed: {current}")
            yield from walk(child, current)
    elif isinstance(value, list):
        for index, child in enumerate(value):
            yield from walk(child, f"{location}[{index}]")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--fixture", required=True)
    parser.add_argument("--schema", required=True)
    args = parser.parse_args()

    fixture = json.loads(Path(args.fixture).read_text(encoding="utf-8"))
    schema = json.loads(Path(args.schema).read_text(encoding="utf-8"))

    Draft202012Validator.check_schema(schema)
    errors = sorted(
        Draft202012Validator(schema).iter_errors(fixture),
        key=lambda error: list(error.absolute_path),
    )
    if errors:
        details = "\\n".join(
            f"{list(error.absolute_path)}: {error.message}" for error in errors
        )
        raise SystemExit("JSON Schema validation failed:\\n" + details)

    policy = fixture.get("omission_policy", {})
    for key in ("motion", "images", "visual_media"):
        if not policy.get(key):
            raise SystemExit(f"missing explicit visual omission policy: {key}")

    list(walk(fixture))
    print("PASS JSON Schema Draft 2020-12 validation")
    print("PASS no image/diagram/SVG descriptions, captions, alt text or placeholders")
    print(
        "SUMMARY "
        + json.dumps(
            {
                "topics": len(fixture.get("topics", [])),
                "quizzes": len(fixture.get("quizzes", [])),
                "practices": len(fixture.get("practices", [])),
                "labs": len(fixture.get("labs", [])),
            },
            ensure_ascii=False,
        )
    )


if __name__ == "__main__":
    main()
