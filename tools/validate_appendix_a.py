#!/usr/bin/env python3
"""Structural validation of the packaged Native Appendix A asset (no source HTML required).

Checks counts, category totals, the canonical glossary digest recorded from the audited source,
and that no interactive scaffolding or script/handler markup was shipped.
"""
import argparse, gzip, hashlib, json, re, sys

EXPECTED_TERMS = 221
EXPECTED_PER_CATEGORY = {"network": 64, "camera": 67, "security": 32, "storage": 19, "power": 14, "physical": 25}
EXPECTED_DIGEST = "8e1af5ab5a58f791d8d51809b87fd8a086a1afdc4dfb0d901f1b6172d18d36ae"


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--asset", required=True)
    args = ap.parse_args()
    raw = gzip.open(args.asset).read().decode("utf-8")
    d = json.loads(raw)
    errors = []
    g = d.get("glossary", [])
    if len(g) != EXPECTED_TERMS:
        errors.append(f"terms {len(g)} != {EXPECTED_TERMS}")
    counts = {}
    for e in g:
        if set(e) != {"en", "fa", "def", "cat"} or not all(e.values()):
            errors.append(f"bad record: {e.get('en')}")
        counts[e.get("cat")] = counts.get(e.get("cat"), 0) + 1
    if counts != EXPECTED_PER_CATEGORY:
        errors.append(f"category counts {counts}")
    if list(d.get("glossary_categories", {})) != list(EXPECTED_PER_CATEGORY):
        errors.append("category order/keys differ from source filter buttons")
    text = "".join(f"{e['en']}\u001f{e['fa']}\u001f{e['def']}\u001f{e['cat']}\n" for e in g)
    digest = hashlib.sha256(text.encode("utf-8")).hexdigest()
    if digest != EXPECTED_DIGEST or d.get("glossary_sha256") != EXPECTED_DIGEST:
        errors.append(f"glossary digest mismatch: {digest}")
    if not 0 <= d.get("glossary_insert_index", -1) <= len(d.get("blocks", [])):
        errors.append("glossary_insert_index out of range")
    if re.search(r"<script|<input|\bon[a-z]+\s*=|gl-list", json.dumps(d["blocks"], ensure_ascii=False), re.I):
        errors.append("script/handler/scaffolding markup found in blocks")
    if errors:
        print("Appendix A validation FAILED:\n  " + "\n  ".join(errors))
        return 1
    print(f"Appendix A OK: {len(g)} terms, categories {counts}, digest {digest[:12]}…")
    return 0


if __name__ == "__main__":
    sys.exit(main())
