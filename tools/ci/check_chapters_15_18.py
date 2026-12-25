#!/usr/bin/env python3
"""Check physical checklist text and chapter bundle availability after generation."""
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
src = (root / "source/index.html").read_text(encoding="utf-8")
engine = (root / "app/src/main/java/ir/cctvacademy/nativeapp/domain/GeneratedLabEngines.kt").read_text(encoding="utf-8")
loader = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/NativeContentRepository.kt").read_text(encoding="utf-8")
renderer = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/ContentBlockRenderer.kt").read_text(encoding="utf-8")
index = json.loads((root / "source/source-index.json").read_text(encoding="utf-8"))
for topic, js, threshold in [("t214", "RACK_ITEMS", 60), ("t239", "FINAL_ITEMS", 70)]:
    original = re.search(r"var " + js + r" = (\[.*?\]);", src, re.S)
    assert original, js
    items = json.loads(original.group(1))
    start = engine.index('ChecklistSpec("#' + topic + ' .lab[1]"')
    end = engine.index('ChecklistSpec(', start + 1)
    spec = engine[start:end]
    native = re.search(r"listOf\((.*?)\),\s*warningThreshold", spec, re.S)
    assert native, topic
    values = json.loads("[" + native.group(1) + "]")
    assert values == items, (topic, values, items)
    assert f"warningThreshold = {threshold}" in spec, topic
    assert any(l["source_ref"] == f"#{topic} .lab[1]" and l["category"] == "javascript_generated" for l in index["labs"])
assert "LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)" in renderer
for n in range(15, 19):
    name = f"chapter-{n:02d}-native.json"
    assert name in loader, name
    bundle = json.loads((root / "app/src/main/assets" / name).read_text(encoding="utf-8"))
    expected = index["chapters"][n - 1]["topic_ids"]
    assert [t["native_id"] for t in bundle["topics"]] == expected, n
    assert expected, n
print("Physical checklist text, routing and chapter bundle topic order verified.")
