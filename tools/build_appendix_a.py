#!/usr/bin/env python3
"""Build the Native Appendix A (glossary) asset from the authoritative source files.

Inputs (never modified):
  --source-index     audited source-index.json (static appendix HTML for apA)
  source/data/glossary.json   the GLOSSARY records, verbatim
Output:
  app/src/main/assets/appendix-a-native.json.gz  (deterministic gzip, mtime 0)

The glossary is data-driven in the source: #gl-list is filled by JavaScript from `var GLOSSARY`.
The interactive scaffolding of the source (search box, filter bar, counter, empty list mount) is
NOT exported as blocks; the Native UI renders these controls itself. Source JavaScript is not shipped.
"""
from __future__ import annotations
import argparse, gzip, hashlib, json, sys
from pathlib import Path
from bs4 import BeautifulSoup

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_content_samples import make_blocks, sha  # noqa: E402
from source_inputs import SOURCE_HTML_SHA, load_data, load_index  # noqa: E402

EXPECTED_TERMS = 221
EXPECTED_GLOSSARY_SHA = "8e1af5ab5a58f791d8d51809b87fd8a086a1afdc4dfb0d901f1b6172d18d36ae"
FIELDS = {"en", "fa", "def", "cat"}


def glossary_sha(entries: list[dict]) -> str:
    """Canonical digest, mirrored by the Kotlin unit test (US-separated fields, LF-terminated rows)."""
    text = "".join(f"{e['en']}\u001f{e['fa']}\u001f{e['def']}\u001f{e['cat']}\n" for e in entries)
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--source-index", required=True)
    ap.add_argument("--output", required=True)
    args = ap.parse_args()

    d = load_index(args.source_index)
    glossary = load_data("glossary.json")
    if len(glossary) != EXPECTED_TERMS or any(set(e) != FIELDS for e in glossary):
        raise SystemExit("Unexpected glossary records")
    if glossary_sha(glossary) != EXPECTED_GLOSSARY_SHA:
        raise SystemExit("Glossary digest mismatch")

    appendix = next(x for x in d["appendices"] if x["html_id"] == "apA")
    soup = BeautifulSoup(appendix["content_html"], "html.parser")

    # Source category buttons define the filter order and Persian labels ("all" is implicit).
    categories = {}
    for btn in soup.select("#gl-cats button[data-cat]"):
        if btn["data-cat"] != "all":
            categories[btn["data-cat"]] = btn.get_text(strip=True)
    unknown = {e["cat"] for e in glossary} - set(categories)
    if unknown:
        raise SystemExit(f"Glossary categories without a filter button: {sorted(unknown)}")

    scaffold_ids = {"gl-cats", "gl-count", "gl-list"}

    def is_scaffold(node) -> bool:
        if not getattr(node, "name", None):
            return False
        classes = set(node.get("class", []))
        return node.get("id") in scaffold_ids or "search-box" in classes

    blocks, insert_index, seen_scaffold = [], None, False
    ordinals = {"exercise": 0, "lab": 0}
    for idx, child in enumerate(soup.contents, 1):
        if is_scaffold(child):
            if not seen_scaffold:
                insert_index, seen_scaffold = len(blocks), True
            continue
        blocks.extend(make_blocks(child, "apA", str(idx), appendix["title"], {}, {}, ordinals))
    if insert_index is None:
        raise SystemExit("Source scaffolding not found in apA content_html")

    out = {
        "native_id": "appendix:apA", "source_html_id": "apA", "source_ref": "#apA",
        "display_label": appendix["display_label"], "title": appendix["title"],
        "display_order": next(i for i, x in enumerate(d["appendices"], 1) if x["html_id"] == "apA"),
        "source_content_html_sha256": sha(appendix["content_html"]),
        "source_html_sha256": SOURCE_HTML_SHA,
        "blocks": blocks,
        "glossary_insert_index": insert_index,
        "glossary_categories": categories,
        "glossary_sha256": glossary_sha(glossary),
        "glossary": glossary,
        "references": [],
    }
    payload = json.dumps(out, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    dest = Path(args.output)
    dest.parent.mkdir(parents=True, exist_ok=True)
    with open(dest, "wb") as raw_out, gzip.GzipFile(filename="", mode="wb", fileobj=raw_out, mtime=0, compresslevel=9) as gz:
        gz.write(payload)
    per_cat = {k: sum(1 for e in glossary if e["cat"] == k) for k in categories}
    print(json.dumps({"output": str(dest), "terms": len(glossary), "per_category": per_cat,
                      "blocks": len(blocks), "glossary_insert_index": insert_index,
                      "glossary_sha256": out["glossary_sha256"], "bytes": dest.stat().st_size},
                     ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
