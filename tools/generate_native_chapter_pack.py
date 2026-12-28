#!/usr/bin/env python3
"""Generate Kotlin content packs for one chapter (migration tool, not part of the app build).

Needs a JDK, a Gradle installation (for its bundled Kotlin compiler; GRADLE_HOME) and an
org.json jar (ORG_JSON_JAR). The chapter JSON must already exist in app/src/main/assets
(run the matching tools/build_chapter*.py first).
"""
import json
import os
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONTENT = ROOT / "app/src/main/java/ir/cctvacademy/nativeapp/content"
ASSETS = ROOT / "app/src/main/assets"


def without_nulls(value):
    """Android's org.json reads an explicit null as the text "null"; an absent key reads as empty."""
    if isinstance(value, dict):
        return {k: without_nulls(v) for k, v in value.items() if v is not None}
    if isinstance(value, list):
        return [without_nulls(v) for v in value]
    return value


def main() -> None:
    chapter = int(sys.argv[1])
    gradle_lib = Path(os.environ.get("GRADLE_HOME", "/opt/gradle")) / "lib"
    org_json = os.environ["ORG_JSON_JAR"]
    jars = [str(p) for pattern in ("kotlin-*.jar", "trove4j-*.jar", "annotations-*.jar", "kotlinx-coroutines-*.jar")
            for p in gradle_lib.glob(pattern)]
    stdlib = str(next(gradle_lib.glob("kotlin-stdlib-2*.jar")))
    # Same order as NativeContentRepository: earlier fixtures win on duplicate IDs.
    fixtures = [ASSETS / "content-samples-v1.json", ASSETS / "chapter1-t2-native.json",
                ASSETS / f"chapter-{chapter:02d}-native.json"]
    fixtures = [str(f) for f in dict.fromkeys(fixtures) if f.exists()]
    out = CONTENT / f"chapter{chapter:02d}"
    with tempfile.TemporaryDirectory() as tmp:
        classes = os.path.join(tmp, "classes")
        clean = []
        for fixture in fixtures:
            target = Path(tmp) / Path(fixture).name
            data = json.loads(Path(fixture).read_text(encoding="utf-8"))
            target.write_text(json.dumps(without_nulls(data), ensure_ascii=False), encoding="utf-8")
            clean.append(str(target))
        # Some org.json builds expose a raw key iterator; compile a temporary copy that accepts both.
        reader = Path(tmp) / "ContentFixtureReader.kt"
        reader.write_text((CONTENT / "ContentFixtureReader.kt").read_text(encoding="utf-8")
                          .replace("keys.next()", "keys.next().toString()"), encoding="utf-8")
        sources = [CONTENT / "ContentModel.kt", reader, CONTENT / "ContentBundleMerger.kt",
                   CONTENT / "WorkshopContentParser.kt"]
        sources.append(ROOT / "tools/native-gen/EmitNativeChapter.kt")
        subprocess.run(
            ["java", "-cp", os.pathsep.join(jars), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
             "-no-stdlib", "-no-reflect", "-classpath", os.pathsep.join([stdlib, org_json]),
             "-d", classes, *map(str, sources)], check=True)
        subprocess.run(
            ["java", "-cp", os.pathsep.join([classes, stdlib, org_json]),
             "ir.cctvacademy.nativeapp.content.EmitNativeChapterKt", str(chapter), str(out), *clean], check=True)


if __name__ == "__main__":
    main()
