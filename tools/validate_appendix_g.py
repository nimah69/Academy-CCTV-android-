#!/usr/bin/env python3
"""Validate the source-derived Native Appendix G asset."""
import argparse, gzip, hashlib, json, sys

SOURCE_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
CONTENT_SHA = "e7ea437ede937d1b9088059f8f65a24b57c7482a29a5b312ef3387b735c65a"

def walk(items):
    for item in items:
        yield item
        yield from walk(item.get("children") or [])

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--asset", required=True)
    args = parser.parse_args()
    try:
        with gzip.open(args.asset, "rt", encoding="utf-8") as stream:
            data = json.load(stream)
    except Exception as error:
        print(f"Appendix G validation FAILED: {error}")
        return 1

    errors = []
    blocks = list(walk(data.get("blocks", [])))
    html_id = data.get("source_html_id") or data.get("native_id", "").removeprefix("appendix:")
    if (data.get("native_id"), html_id, data.get("source_ref")) != ("appendix:apG", "apG", "#apG"):
        errors.append("identity mismatch")
    if data.get("source_html_sha256") != SOURCE_SHA:
        errors.append("source HTML SHA mismatch")
    if data.get("source_content_html_sha256") != CONTENT_SHA:
        errors.append("source fragment SHA mismatch")
    cards = [b for b in blocks if b.get("type") == "container" and b.get("kind") == "form-card"]
    if len(cards) != 18:
        errors.append(f"scenario cards {len(cards)} != 18")
    tables = [b for b in blocks if b.get("type") == "table"]
    shapes = [(len(t.get("rows", [])), sum(len(row) for row in t.get("rows", []))) for t in tables]
    if shapes != [(9, 36), (19, 76)]:
        errors.append(f"table shapes/order mismatch: {shapes}")
    refs = data.get("references", [])
    if len(refs) != 34 or any(r.get("kind") != "internal" or not r.get("href", "").startswith("#") for r in refs):
        errors.append("expected 34 internal references")
    if any(not r.get("target_exists") for r in refs):
        errors.append("source reference target missing from source index")
    if errors:
        print("Appendix G validation FAILED:\n - " + "\n - ".join(errors))
        return 1
    print(f"Appendix G OK: {len(cards)} scenarios, 2 tables, {len(refs)} internal references, {len(blocks)} blocks")
    return 0

if __name__ == "__main__":
    sys.exit(main())
