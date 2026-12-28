#!/usr/bin/env python3
"""Check chapter order and native lab routing for chapters 19–22."""
import json
import re
from pathlib import Path
root = Path(__file__).resolve().parents[2]
index = json.loads((root / "source/source-index.json").read_text(encoding="utf-8"))
base = root / "app/src/main/java/ir/cctvacademy/nativeapp"
registry = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/NativeContentRegistry.kt").read_text(encoding="utf-8")
registered = re.findall(r"^\s+Chapter(\d{2})(\w+)Pack,$", registry, re.M)


def registered_topics(chapter):
    return [t[0].lower() + t[1:] for c, t in registered if int(c) == chapter]

html = (base / "ui/NativeHtmlLabBlock.kt").read_text(encoding="utf-8")
generated = (base / "ui/GeneratedLabBlock.kt").read_text(encoding="utf-8")
engines = (base / "domain/GeneratedLabEngines.kt").read_text(encoding="utf-8")
renderer = (base / "content/ContentBlockRenderer.kt").read_text(encoding="utf-8")
assert "LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)" in renderer
assert "LabCategory.HTML_CONTROLS -> ir.cctvacademy.nativeapp.ui.NativeHtmlLabBlock(lab)" in renderer
for n in range(19, 23):
    name = f"chapter-{n:02d}-native.json"
    bundle = json.loads((root / "app/src/main/assets" / name).read_text(encoding="utf-8"))
    ids = index["chapters"][n-1]["topic_ids"]
    assert [t["native_id"] for t in bundle["topics"]] == ids
    assert registered_topics(n) == ids, n
    for lab in index["labs"]:
        if lab["topic_html_id"] not in ids: continue
        ref = lab["source_ref"]
        if lab["category"] == "html_controls":
            assert f'"{ref}"' in html, ref
        elif lab["category"] == "javascript_generated":
            assert f'"{ref}"' in generated or f'"{ref}"' in engines, ref
        else: raise AssertionError((ref, lab["category"]))
print("Chapter order and lab routing verified for 19–22.")
