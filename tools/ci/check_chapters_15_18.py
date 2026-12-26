#!/usr/bin/env python3
"""Check native checklist structure and chapter bundle availability after HTML retirement."""
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[2]
engine = (root / "app/src/main/java/ir/cctvacademy/nativeapp/domain/GeneratedLabEngines.kt").read_text(encoding="utf-8")
loader = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/NativeContentRepository.kt").read_text(encoding="utf-8")
renderer = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/ContentBlockRenderer.kt").read_text(encoding="utf-8")
index = json.loads((root / "source/source-index.json").read_text(encoding="utf-8"))

# source-index.json preserves the generated lab's title/description and topic text,
# but not the JavaScript-created checklist arrays. Therefore this check verifies
# native checklist wiring and invariants; it deliberately does not claim HTML parity.
for topic, container_id, threshold, expected_items in [
    ("t214", "rack-list", 60, 8),
    ("t239", "final-list", 70, 15),
]:
    lab = next((x for x in index["labs"] if x["source_ref"] == f"#{topic} .lab[1]"), None)
    assert lab, topic
    assert lab["category"] == "javascript_generated", topic
    assert f'id="{container_id}"' in lab["content_html"], topic
    topic_record = next(x for x in index["topics"] if x["html_id"] == topic)
    assert lab["title"] in topic_record["full_text"], topic

    start = engine.index('ChecklistSpec("#' + topic + ' .lab[1]"')
    end = engine.index("ChecklistSpec(", start + 1)
    spec = engine[start:end]
    native = re.search(r"listOf\((.*?)\),\s*warningThreshold", spec, re.S)
    assert native, topic
    values = json.loads("[" + native.group(1) + "]")
    assert len(values) == expected_items, (topic, len(values), expected_items)
    assert f"warningThreshold = {threshold}" in spec, topic

assert "LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)" in renderer
for n in range(15, 19):
    name = f"chapter-{n:02d}-native.json"
    assert name in loader, name
    bundle = json.loads((root / "app/src/main/assets" / name).read_text(encoding="utf-8"))
    expected = index["chapters"][n - 1]["topic_ids"]
    assert [t["native_id"] for t in bundle["topics"]] == expected, n
    assert expected, n

print("Native checklist structure, thresholds, routing and chapter 15–18 topic order verified.")
print("NOTE: source-index.json does not contain the original JS-generated checklist arrays; exact source-array parity is not verifiable after HTML retirement.")
