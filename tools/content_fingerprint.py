#!/usr/bin/env python3
"""Fingerprint of the Kotlin-owned course content, so no lesson changes unnoticed.

After an intended content edit run `python tools/content_fingerprint.py --write`
and commit the manifest: its diff lists exactly which files changed.
"""
import argparse
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "app/src/main/java/ir/cctvacademy/nativeapp/content"
MANIFEST = ROOT / "tools/content-fingerprint.json"


def fingerprint() -> dict[str, str]:
    files = sorted([*CONTENT.glob("chapter[0-9][0-9]/*.kt"), *CONTENT.glob("appendices/*.kt")])
    return {
        path.relative_to(CONTENT).as_posix():
            hashlib.sha256(path.read_bytes().replace(b"\r\n", b"\n")).hexdigest()
        for path in files
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check", action="store_true")
    mode.add_argument("--write", action="store_true")
    args = parser.parse_args()

    current = fingerprint()
    if args.write:
        MANIFEST.write_text(json.dumps(current, indent=1) + "\n", encoding="utf-8")
        print(f"Recorded {len(current)} content files")
        return
    recorded = json.loads(MANIFEST.read_text(encoding="utf-8"))
    changed = sorted(k for k in current.keys() | recorded.keys() if current.get(k) != recorded.get(k))
    if changed:
        raise SystemExit("Content differs from the recorded fingerprint:\n  " + "\n  ".join(changed))
    print(f"PASS: {len(current)} content files match the fingerprint")


if __name__ == "__main__":
    main()
