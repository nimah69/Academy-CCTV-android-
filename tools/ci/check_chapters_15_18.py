#!/usr/bin/env python3
"""Check native checklist structure and chapter bundle availability after HTML retirement."""
import hashlib
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[2]
engine = (root / "app/src/main/java/ir/cctvacademy/nativeapp/domain/GeneratedLabEngines.kt").read_text(encoding="utf-8")
registry = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/NativeContentRegistry.kt").read_text(encoding="utf-8")
registered = re.findall(r"^\s+Chapter(\d{2})(\w+)Pack,$", registry, re.M)


def registered_topics(chapter):
    return [t[0].lower() + t[1:] for c, t in registered if int(c) == chapter]

renderer = (root / "app/src/main/java/ir/cctvacademy/nativeapp/content/ContentBlockRenderer.kt").read_text(encoding="utf-8")
index = json.loads((root / "source/source-index.json").read_text(encoding="utf-8"))

# source-index.json does not hold the JavaScript-created checklist arrays. Their
# exact text is pinned here as SHA-256 of the arrays RACK_ITEMS and FINAL_ITEMS in
# the retired source/index.html (see Git history, commit bf19e89^).
for topic, container_id, threshold, expected_sha in [
    ("t214", "rack-list", 60, "40d4ce9c608a4bb0c82a42981e8801de48da76efd61d8176587a1c39615e8c23"),
    ("t239", "final-list", 70, "fea88bd913be299f4b8ccdd228baf5a6dc9416e0fd9497a0f222a21cb2c8b02d"),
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
    actual_sha = hashlib.sha256(json.dumps(values, ensure_ascii=False).encode()).hexdigest()
    assert actual_sha == expected_sha, (topic, "checklist text differs from the audited source", values)
    assert f"warningThreshold = {threshold}" in spec, topic

assert "LabCategory.JAVASCRIPT_GENERATED -> ir.cctvacademy.nativeapp.ui.GeneratedLabBlock(lab)" in renderer
for n in range(15, 19):
    name = f"chapter-{n:02d}-native.json"
    bundle = json.loads((root / "app/src/main/assets" / name).read_text(encoding="utf-8"))
    expected = index["chapters"][n - 1]["topic_ids"]
    assert [t["native_id"] for t in bundle["topics"]] == expected, n
    assert expected, n
    assert registered_topics(n) == expected, n

print("Checklist text, thresholds, routing and chapter 15–18 topic order verified.")
