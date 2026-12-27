#!/usr/bin/env python3
"""Guard the migration boundary for JSON/HTML content loaded by Android runtime.

Baseline mode permits only the explicitly inventoried migration seams. Removing a
known seam is progress; adding a new one is a regression. --strict is the final
acceptance gate and requires no content-file loader or packaged JSON/HTML asset.
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "app/src/main/java"
ASSET_ROOTS = (ROOT / "app/src/main/assets", ROOT / "Pics")

# Existing runtime seams and their current callers. This is an allow-list, not a
# statement that these files are desirable; each is removed as its data migrates.
BASELINE_LOADERS = {
    "ir/cctvacademy/nativeapp/content/ContentFixtureReader.kt",
    "ir/cctvacademy/nativeapp/content/NativeContentRepository.kt",
    "ir/cctvacademy/nativeapp/content/PackagedAppendixLoader.kt",
    "ir/cctvacademy/nativeapp/domain/AcademySearch.kt",
    "ir/cctvacademy/nativeapp/ui/TopicPictureCatalog.kt",
    "ir/cctvacademy/nativeapp/pictures/UserPictureStore.kt",
    "ir/cctvacademy/nativeapp/content/InterviewQuestions.kt",
    "ir/cctvacademy/nativeapp/content/AppendixEContent.kt",
    "ir/cctvacademy/nativeapp/ui/AcademyApp.kt",
    "ir/cctvacademy/nativeapp/ui/ChapterCatalog.kt",
    "ir/cctvacademy/nativeapp/ui/LessonNavigationBar.kt",
    "ir/cctvacademy/nativeapp/ui/QuizScreen.kt",
    "ir/cctvacademy/nativeapp/ui/InterviewQuestionsScreen.kt",
    "ir/cctvacademy/nativeapp/ui/AppendixEScreen.kt",
}
CONTENT_FILE_PATTERNS = (
    re.compile(r"ContentFixtureReader"),
    re.compile(r"NativeContentRepository"),
    re.compile(r"PackagedAppendixLoader"),
    re.compile(r"\.json(?:\.gz)?[\"']"),
    re.compile(r"assets\.open\("),
)
CONTENT_SUFFIXES = (".json", ".json.gz", ".html", ".htm")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--strict", action="store_true",
                        help="require zero JSON/HTML content loaders and packaged assets")
    args = parser.parse_args()

    loaders: set[str] = set()
    for path in JAVA_ROOT.rglob("*.kt"):
        source = path.read_text(encoding="utf-8")
        if any(pattern.search(source) for pattern in CONTENT_FILE_PATTERNS):
            loaders.add(path.relative_to(JAVA_ROOT).as_posix())

    packaged = sorted(
        f"{root.name}/{path.relative_to(root).as_posix()}"
        for root in ASSET_ROOTS
        if root.exists()
        for path in root.rglob("*")
        if path.is_file() and path.name.endswith(CONTENT_SUFFIXES)
    )

    unexpected = sorted(loaders - BASELINE_LOADERS)
    print(f"Known Android content-loader files: {len(loaders)}")
    for item in sorted(loaders):
        print(f"  loader: {item}")
    print(f"Packaged JSON/HTML files: {len(packaged)}")
    for item in packaged:
        print(f"  asset: {item}")

    if unexpected:
        print("ERROR: unreviewed content-file dependency: " + ", ".join(unexpected),
              file=sys.stderr)
        return 1
    if args.strict and (loaders or packaged):
        print("ERROR: strict native-only acceptance failed; content files/loaders remain.",
              file=sys.stderr)
        return 1
    if args.strict:
        print("PASS: Android runtime and package are free of JSON/HTML content files.")
    else:
        print("BASELINE: only inventoried migration seams remain; strict mode is not yet met.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
