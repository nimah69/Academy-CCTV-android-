"""Audited inputs shared by the appendix builders. The retired index.html is not needed."""
from __future__ import annotations

import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
# SHA-256 of the retired source HTML; kept as provenance in every generated asset.
SOURCE_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
# Arrays that the source built with JavaScript and source-index.json does not hold.
# They were extracted verbatim from that HTML (see Git history, commit bf19e89^).
DATA_SHA = {
    "glossary.json": "c70aeb0ada02d2d7836f5d0d1e4c43a1cfc9583c0238767df18213202228b804",
    "interview.json": "e1c8433f085dee0d1a59065f5fd596627e070336eb878d059956066067bfb17d",
}


def load_index(path) -> dict:
    index = json.loads(Path(path).read_text(encoding="utf-8"))
    if index.get("source", {}).get("sha256") != SOURCE_HTML_SHA:
        raise SystemExit("source-index.json source SHA mismatch")
    return index


def load_data(name: str) -> list:
    raw = (ROOT / "source/data" / name).read_bytes()
    actual = hashlib.sha256(raw).hexdigest()
    if actual != DATA_SHA[name]:
        raise SystemExit(f"{name} SHA-256 mismatch: {actual}")
    return json.loads(raw)
