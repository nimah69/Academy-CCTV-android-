#!/usr/bin/env python3
"""Build chapter bundles from the audited source; never execute source JS."""
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("chapter_engine", ROOT / "tools/content-migration/migrate.py")
if spec is None or spec.loader is None:
    raise RuntimeError("Cannot load migration engine")
engine = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = engine
spec.loader.exec_module(engine)

def main():
    index = engine.load_json(ROOT / "source/source-index.json")
    bundle = engine.convert(index, ROOT / "source/index.html", "2", None)
    report = engine.validate(index, bundle)
    if report["errors"]:
        raise RuntimeError(json.dumps(report, ensure_ascii=False))
    expected = index["chapters"][1]["topic_ids"]
    if [t["native_id"] for t in bundle["topics"]] != expected:
        raise RuntimeError("Chapter 2 topic order mismatch")
    # Appendices and scenarios have separate migration paths.
    bundle["appendices"] = []
    bundle["scenarios"] = []
    target = ROOT / "app/src/main/assets/chapter-02-native.json"
    target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(json.dumps({"chapter": 2, "topics": len(expected), "validation": report}, ensure_ascii=False))

if __name__ == "__main__":
    main()
