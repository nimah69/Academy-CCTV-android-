#!/usr/bin/env python3
"""Audit the Android runtime boundary for content-file dependencies.

Default mode records the deliberately temporary migration baseline. --strict is the
acceptance gate for the final native-only runtime: no JSON/HTML content loaders and
no packaged JSON/HTML educational content.
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "app/src/main/java"
ASSET_ROOTS = (ROOT / "app/src/main/assets", ROOT / "Pics")

# Verified migration seams. Any new JSON-backed runtime path is a regression.
BASELINE_LOADERS = {
    "ir/cctvacademy/nativeapp/content/ContentFixtureReader.kt",
    "ir/cctvacademy/nativeapp/content/NativeContentRepository.kt",
    "ir/cctvacademy/nativeapp/content/PackagedAppendixLoader.kt",
    "ir/cctvacademy/nativeapp/domain/AcademySearch.kt",
    "ir/cctvacademy/nativeapp/ui/TopicPictureCatalog.kt",
    "ir/cctvacademy/nativeapp/pictures/UserPictureStore.kt",
    "ir/cctvacademy/nativeapp/content/InterviewQuestions.kt",
    "ir/cctvacademy/nativeapp/content/AppendixEContent.kt",
}
CONTENT_SUFFIXES = {".json", ".json.gz", ".html", ".htm"}
LOADER_PATTERNS = (
    re.compile(r"org\.json\.(?:JSONObject|JSONArray)"),
    re.compile(r"ContentFixtureReader"),
    re.compile(r"PackagedAppendixLoader"),
    re.compile(r"NativeContentRepository"),
    re.compile(r"\.json(?:\.gz)?[\"']"),
)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--strict", action="store_true",
                        help="require a native-only runtime with no JSON/HTML content files")
    args = parser.parse_args()

    loaders: set[str] = set()
    for path in JAVA_ROOT.rglob("*.kt"):
        text = path.read_text(encoding="utf-8")
        if any(pattern.search(text) for pattern in LOADER_PATTERNS):
            loaders.add(path.relative_to(JAVA_ROOT).as_posix())

    packaged = sorted(
        f"{root.name}/{p.relative_to(root).as_posix()}"
        for root in ASSET_ROOTS
        for p in root.rglob("*")
        if root.exists() and p.is_file()
        and any(p.name.endswith(suffix) for suffix in CONTENT_SUFFIXES)
    )

    unexpected = sorted(loaders - BASELINE_LOADERS)
    missing = sorted(BASELINE_LOADERS - loaders)
    print(f"Android Kotlin runtime loader files: {len(loaders)}")
    for item in sorted(loaders):
        print(f"  loader: {item}")
    print(f"Packaged JSON/HTML content files: {len(packaged)}")
    for item in packaged:
        print(f"  asset: {item}")

    if unexpected:
        print("ERROR: new runtime loader(s) appeared: " + ", ".join(unexpected), file=sys.stderr)
        return 1
    if missing and not args.strict:
        print("ERROR: migration baseline changed; review and update this audit deliberately: "
              + ", ".join(missing), file=sys.stderr)
        return 1
    if args.strict and (loaders or packaged):
        print("ERROR: strict native-only runtime still contains content-file dependencies.",
              file=sys.stderr)
        return 1
    if args.strict:
        print("PASS: no JSON/HTML content loaders or packaged content files.")
    else:
        print("BASELINE: only the documented migration seams remain.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
