#!/usr/bin/env python3
"""Validate the source-derived, compressed Native Appendix F asset (structure and table fidelity)."""
import argparse
import gzip
import hashlib
import json
import re
import sys

EXPECTED_SOURCE_HTML_SHA256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
EXPECTED_CONTENT_HTML_SHA256 = "d2f4d4d32ff385fcdfbac276595659048fbaf19745f2cc5022e0c6e23ad1f516"
EXPECTED_TABLE_SHAPES = [(8, 40), (6, 30), (7, 14), (6, 24), (9, 45), (4, 12)]  # (rows, cells) in source order
EXPECTED_TABLES_DIGEST = "83a0d16384efccdfd86e7104bbcf947a723a08c74e06f9788c48c7013d2c981b"
EXPECTED_HEADINGS = 8  # page title + seven h3
EXPECTED_LIST_ITEMS = 12  # 6 in the ordered list, 6 in the info-box list


def walk(blocks):
    for block in blocks:
        yield block
        yield from walk(block.get("children") or [])


def norm(text):
    return re.sub(r"\s+", " ", text).strip()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--asset", required=True)
    args = parser.parse_args()
    errors = []
    try:
        with gzip.open(args.asset, "rt", encoding="utf-8") as stream:
            data = json.load(stream)
    except Exception as exc:
        print(f"Appendix F validation FAILED: cannot read gzip JSON: {exc}")
        return 1

    if data.get("native_id") != "appendix:apF" or data.get("source_html_id") != "apF" or data.get("source_ref") != "#apF":
        errors.append("identity mismatch")
    if data.get("source_html_sha256") != EXPECTED_SOURCE_HTML_SHA256:
        errors.append("source HTML SHA-256 mismatch")
    if data.get("source_content_html_sha256") != EXPECTED_CONTENT_HTML_SHA256:
        errors.append("source content_html SHA-256 mismatch")

    blocks = list(walk(data.get("blocks", [])))
    tables = [b for b in blocks if b.get("type") == "table"]
    shapes = [(len(t.get("rows", [])), sum(len(r) for r in t.get("rows", []))) for t in tables]
    if shapes != EXPECTED_TABLE_SHAPES:
        errors.append(f"table shapes {shapes} != {EXPECTED_TABLE_SHAPES}")
    cells = [[[norm(c.get("text", "")) for c in row] for row in t.get("rows", [])] for t in tables]
    digest = hashlib.sha256("\x1e".join("\n".join("\x1f".join(r) for r in t) for t in cells).encode("utf-8")).hexdigest()
    if digest != EXPECTED_TABLES_DIGEST:
        errors.append("table cell text digest mismatch (source text changed or lost)")
    headings = [b for b in blocks if b.get("type") == "heading"]
    if len(headings) != EXPECTED_HEADINGS:
        errors.append(f"headings {len(headings)} != {EXPECTED_HEADINGS}")
    items = sum(len(re.findall(r"<li\b", b.get("safe_raw_html", ""), flags=re.I)) for b in blocks if b.get("type") == "list")
    if items != EXPECTED_LIST_ITEMS:
        errors.append(f"list items {items} != {EXPECTED_LIST_ITEMS}")
    if any(b.get("type") in {"diagram", "image_placeholder"} for b in blocks):
        errors.append("unexpected visual block (source has none)")
    if any("<script" in b.get("safe_raw_html", "").lower() for b in blocks):
        errors.append("script found in packaged HTML")
    if any(not b.get("id") for b in blocks):
        errors.append("a block is missing its stable id")

    if errors:
        print("Appendix F validation FAILED:")
        for error in errors:
            print(" -", error)
        return 1
    print(f"Appendix F validation OK: {len(tables)} tables, {len(headings)} headings, {items} list items, blocks={len(blocks)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
