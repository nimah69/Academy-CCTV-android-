#!/usr/bin/env python3
"""Build a Native packaged asset for a STATIC appendix (no data-driven scaffolding) from the authoritative sources.

Inputs (never modified):
  --index-html    original index.html (only its SHA-256 is verified)
  --source-index  audited source-index.json (the appendix's content_html)
Output:
  app/src/main/assets/<native-name>.json.gz  (deterministic gzip, mtime 0)

Uses the same block extraction as the other packaged assets (tools/build_content_samples.make_blocks).
Images/SVG/diagrams are excluded by that extractor; source JavaScript is never shipped.
"""
from __future__ import annotations
import argparse, gzip, hashlib, json, sys
from pathlib import Path
from bs4 import BeautifulSoup

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_content_samples import make_blocks, sha  # noqa: E402

EXPECTED_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--appendix", required=True, help="source html id, e.g. apF")
    ap.add_argument("--index-html", required=True)
    ap.add_argument("--source-index", required=True)
    ap.add_argument("--output", required=True)
    args = ap.parse_args()

    raw = Path(args.index_html).read_bytes()
    html_sha = hashlib.sha256(raw).hexdigest()
    if html_sha != EXPECTED_HTML_SHA:
        raise SystemExit(f"index.html SHA-256 mismatch: {html_sha}")
    d = json.loads(Path(args.source_index).read_text(encoding="utf-8"))
    appendix = next(x for x in d["appendices"] if x["html_id"] == args.appendix)
    soup = BeautifulSoup(appendix["content_html"], "html.parser")
    blocks, ordinals = [], {"exercise": 0, "lab": 0}
    for idx, child in enumerate(soup.contents, 1):
        blocks.extend(make_blocks(child, args.appendix, str(idx), appendix["title"], {}, {}, ordinals))
    out = {
        "native_id": f"appendix:{args.appendix}", "source_html_id": args.appendix, "source_ref": f"#{args.appendix}",
        "display_label": appendix["display_label"], "title": appendix["title"],
        "display_order": next(i for i, x in enumerate(d["appendices"], 1) if x["html_id"] == args.appendix),
        "source_content_html_sha256": sha(appendix["content_html"]),
        "source_html_sha256": html_sha,
        "blocks": blocks,
        "references": [],
    }
    payload = json.dumps(out, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    dest = Path(args.output)
    dest.parent.mkdir(parents=True, exist_ok=True)
    with open(dest, "wb") as raw_out, gzip.GzipFile(filename="", mode="wb", fileobj=raw_out, mtime=0, compresslevel=9) as gz:
        gz.write(payload)
    print(json.dumps({"output": str(dest), "blocks": len(blocks), "content_sha256": out["source_content_html_sha256"],
                      "bytes": dest.stat().st_size}, ensure_ascii=False))


if __name__ == "__main__":
    main()
