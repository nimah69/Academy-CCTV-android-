#!/usr/bin/env python3
"""Audit Android runtime dependencies on JSON/HTML content files.

Default mode locks the reviewed migration baseline. --strict is the final acceptance
gate: no JSON/HTML content-file readers and no packaged JSON/HTML educational assets.
JSON used for network protocols is deliberately outside this file-dependency audit.
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "app/src/main/java"
ASSET_ROOTS = (ROOT / "app/src/main/assets", ROOT / "Pics")

BASELINE_LOADERS = {
    "ir/cctvacademy/nativeapp/content/ContentFixtureReader.kt",
    "ir/cctvacademy/nativeapp/content/NativeContentRepository.kt",
    "ir/cctvacademy/nativeapp/content/PackagedAppendixLoader.kt",
    "ir/cctvacademy/nativeapp/domain/AcademySearch.kt",
    "ir/cctvacademy/nativeapp/ui/TopicPictureCatalog.kt",
    "ir/cctvacademy/nativeapp/pictures/UserPictureStore.kt",
    "ir/cctvacademy/nativeapp/content/InterviewQuestions.kt",
    "ir/cctvacademy/nativeapp/content/AppendixEContent.kt",
    "ir/cctvacademy/nativeapp/pictures/GitHubPictureUploader.kt",
}
CONTENT_SUFFIXES = (".json", ".json.gz", ".html", ".htm")
LOADER_PATTERNS = (
    re.compile(r"""["'][^"']+\.json(?:\.gz)?["']"""),
    re.compile(r"object\s+ContentFixtureReader\b"),
    re.compile(r"object\s+PackagedAppendixLoader\b"),
    re.compile(r"fun\s+jsonSearchText\b"),
    re.compile(r"object\s+PackagedInterviewQuestions\b"),
    re.compile(r"object\s+AppendixEReader\b"),
)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--strict", action="store_true",
                        help="require a native-only runtime with no JSON/HTML content files")
    args = parser.parse_args()

    loaders: set[str] = set()
    for path in JAVA_ROOT.rglob("*.kt"):
        source = path.read_text(encoding="utf-8")
        if any(pattern.search(source) for pattern in LOADER_PATTERNS):
            loaders.add(path.relative_to(JAVA_ROOT).as_posix())

    packaged = sorted(
        f"{root.name}/{path.relative_to(root).as_posix()}"
        for root in ASSET_ROOTS
        if root.exists()
        for path in root.rglob("*")
        if path.is_file() and any(path.name.endswith(suffix) for suffix in CONTENT_SUFFIXES)
    )

    unexpected = sorted(loaders - BASELINE_LOADERS)
    missing = sorted(BASELINE_LOADERS - loaders)
    print(f"Android Kotlin content-file readers: {len(loaders)}")
    for item in sorted(loaders):
        print(f"  reader: {item}")
    print(f"Packaged JSON/HTML content files: {len(packaged)}")
    for item in packaged:
        print(f"  asset: {item}")

    if unexpected:
        print("ERROR: new content-file reader(s) appeared: " + ", ".join(unexpected), file=sys.stderr)
        return 1
    if missing and not args.strict:
        print("ERROR: migration baseline changed; review deliberately: "
              + ", ".join(missing), file=sys.stderr)
        return 1
    if args.strict and (loaders or packaged):
        print("ERROR: strict native-only runtime still contains content-file dependencies.",
              file=sys.stderr)
        return 1
    print("PASS: native-only runtime boundary." if args.strict
          else "BASELINE: only the reviewed migration readers remain.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
