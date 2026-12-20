#!/usr/bin/env python3
"""Mandatory, source-independent validation for the sanitized Native sample fixture."""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator


def walk(value, location="$"):
    """Visual content (static SVG, captions, alt text) is kept by project policy.

    Only external image loading and motion are excluded, so reject network URLs in
    src/href/srcset/poster attributes and animated SVG elements.
    """
    external = re.compile(r"(?i)\b(?:src|href|srcset|poster)\s*=\s*['\"]https?://")
    animated = re.compile(r"(?i)<(?:animate|animateTransform|animateMotion|set|script|foreignObject)\b|@keyframes")
    if isinstance(value, dict):
        for key, child in value.items():
            current = f"{location}.{key}"
            if key in {"safe_raw_html", "svg_markup", "spot_svg"} and isinstance(child, str):
                if external.search(child):
                    raise ValueError(f"external URL attribute is not allowed: {current}")
                if key != "safe_raw_html" and animated.search(child):
                    raise ValueError(f"animated/script SVG content is not allowed: {current}")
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
    for key in ("motion", "images"):
        if not policy.get(key):
            raise SystemExit(f"missing explicit omission policy: {key}")

    list(walk(fixture))
    print("PASS JSON Schema Draft 2020-12 validation")
    print("PASS no external URLs or animated/script content (static diagrams and captions are kept)")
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
