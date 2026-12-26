#!/usr/bin/env python3
"""Validate the source-derived, compressed Native Appendix C asset."""
import argparse
import gzip
import hashlib
import json
import sys

EXPECTED_SOURCE_HTML_SHA256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
EXPECTED_CONTENT_HTML_SHA256 = "f75276c810da4b6a9275303bf4b97590268ebc5f2887faef0cb01b398c52adac"
EXPECTED_CARDS = 21
EXPECTED_CHECKLISTS = 70
EXPECTED_TABLES = 18


def walk(blocks):
    for block in blocks:
        yield block
        yield from walk(block.get("children", []))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--asset", required=True)
    args = parser.parse_args()
    errors = []
    try:
        with gzip.open(args.asset, "rt", encoding="utf-8") as stream:
            data = json.load(stream)
    except Exception as exc:
        print(f"Appendix C validation FAILED: cannot read gzip JSON: {exc}")
        return 1

    if data.get("native_id") != "appendix:apC":
        errors.append("native_id is not appendix:apC")
    if data.get("source_html_id") != "apC" or data.get("source_ref") != "#apC":
        errors.append("source identity mismatch")
    if data.get("source_html_sha256") != EXPECTED_SOURCE_HTML_SHA256:
        errors.append("source HTML SHA-256 mismatch")
    if data.get("source_content_html_sha256") != EXPECTED_CONTENT_HTML_SHA256:
        errors.append("source content_html SHA-256 mismatch")

    blocks = list(walk(data.get("blocks", [])))
    cards = [b for b in blocks if b.get("type") == "container" and b.get("kind") == "form-card"]
    checklists = [b for b in blocks if b.get("type") == "checklist"]
    tables = [b for b in blocks if b.get("type") == "table"]
    if len(cards) != EXPECTED_CARDS:
        errors.append(f"form cards {len(cards)} != {EXPECTED_CARDS}")
    if len(checklists) != EXPECTED_CHECKLISTS:
        errors.append(f"checklists {len(checklists)} != {EXPECTED_CHECKLISTS}")
    if len(tables) != EXPECTED_TABLES:
        errors.append(f"tables {len(tables)} != {EXPECTED_TABLES}")
    if any(item.get("checked", False) for item in checklists):
        errors.append("source checklists must all start unchecked")
    if any(not item.get("id") for item in cards + checklists + tables):
        errors.append("a card/checklist/table is missing its stable id")
    if any(not table.get("rows") for table in tables):
        errors.append("an empty table was found")

    if errors:
        print("Appendix C validation FAILED:\n  " + "\n  ".join(errors))
        return 1
    print(
        f"Appendix C OK: {len(cards)} form cards, {len(checklists)} unchecked checklists, "
        f"{len(tables)} tables; source {EXPECTED_CONTENT_HTML_SHA256[:12]}…"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
