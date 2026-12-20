#!/usr/bin/env python3
"""Build the small offline navigation index (all source topic/appendix ids) from source-index.json.

Used by the native app to tell a *valid but not yet migrated* internal link target apart from an
*invalid* one. Contains only ids, labels and titles (no course text). Stdlib only, deterministic.
  python3 -I tools/build_source_topic_index.py --source-index source/source-index.json \
      --output app/src/main/assets/source-topic-index-v1.json
"""
import argparse, json
from pathlib import Path

EXPECTED_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--source-index", required=True)
    ap.add_argument("--output", required=True)
    a = ap.parse_args()
    d = json.loads(Path(a.source_index).read_text(encoding="utf-8"))
    assert d["source"]["sha256"] == EXPECTED_HTML_SHA, "Source HTML hash mismatch"
    chapter_of = {}
    for i, c in enumerate(d["chapters"], 1):
        for t in c["topic_ids"]:
            chapter_of.setdefault(t, i)
    topics = [{"id": t["html_id"], "chapter": chapter_of.get(t["html_id"]), "learning_number": t["learning_number"],
               "display_label": t["display_label"], "title": t["title"]} for t in d["topics"]]
    appendices = [{"id": t["html_id"], "title": t["title"], "display_label": t["display_label"]} for t in d["appendices"]]
    out = {"schema_version": 1, "source_sha256": d["source"]["sha256"], "topics": topics, "appendices": appendices}
    Path(a.output).write_text(json.dumps(out, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(json.dumps({"topics": len(topics), "appendices": len(appendices), "output": a.output}))


if __name__ == "__main__":
    main()
