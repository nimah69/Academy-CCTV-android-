#!/usr/bin/env python3
"""Generate Kotlin-owned packs for one chapter or all chapters 1-28.

Compile the Kotlin emitter once per invocation, then reuse it for every selected chapter.
Requires JDK, Gradle's bundled Kotlin compiler (GRADLE_HOME), and the test org.json jar
(ORG_JSON_JAR). Chapter fixtures must already exist in app/src/main/assets.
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
    """org.json distinguishes absent keys from explicit JSON null."""
    if isinstance(value, dict):
        return {k: without_nulls(v) for k, v in value.items() if v is not None}
    if isinstance(value, list):
        return [without_nulls(v) for v in value]
    return value


def selected_chapters(argument):
    if argument == "all":
        return list(range(1, 29))
    try:
        chapter = int(argument)
    except ValueError as exc:
        raise SystemExit("Usage: generate_native_chapter_pack.py <1..28|all>") from exc
    if chapter < 1 or chapter > 28:
        raise SystemExit("Chapter must be between 1 and 28")
    return [chapter]


def compiler_configuration():
    gradle_home = Path(os.environ.get("GRADLE_HOME", "/opt/gradle"))
    gradle_lib = gradle_home / "lib"
    org_json = Path(os.environ["ORG_JSON_JAR"])
    if not org_json.is_file():
        raise FileNotFoundError(f"ORG_JSON_JAR does not exist: {org_json}")

    compiler = sorted(gradle_lib.glob("kotlin-compiler-embeddable-*.jar"))
    if len(compiler) != 1:
        raise RuntimeError(f"Expected one Kotlin compiler jar in {gradle_lib}, found {compiler}")
    stdlib_matches = sorted(gradle_lib.glob("kotlin-stdlib-2*.jar"))
    if len(stdlib_matches) != 1:
        raise RuntimeError(f"Expected one Kotlin 2.x stdlib jar in {gradle_lib}, found {stdlib_matches}")

    support = []
    for pattern in ("kotlin-*.jar", "trove4j-*.jar", "annotations-*.jar", "kotlinx-coroutines-*.jar"):
        support.extend(gradle_lib.glob(pattern))
    jars = sorted({str(path) for path in support})
    return gradle_lib, str(stdlib_matches[0]), str(org_json), jars


def compile_emitter(classes, stdlib, org_json, compiler_jars):
    reader = CONTENT / "ContentFixtureReader.kt"
    with tempfile.TemporaryDirectory() as tmp:
        # org.json's iterator type differs from Android's; compile a temporary compatible reader.
        patched_reader = Path(tmp) / "ContentFixtureReader.kt"
        patched_reader.write_text(
            reader.read_text(encoding="utf-8").replace("keys.next()", "keys.next().toString()"),
            encoding="utf-8",
        )
        sources = [
            CONTENT / "ContentModel.kt",
            patched_reader,
            CONTENT / "ContentBundleMerger.kt",
            CONTENT / "WorkshopContentParser.kt",
            ROOT / "tools/native-gen/EmitNativeChapter.kt",
        ]
        subprocess.run(
            ["java", "-cp", os.pathsep.join(compiler_jars), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
             "-no-stdlib", "-no-reflect", "-classpath", os.pathsep.join([stdlib, org_json]),
             "-d", str(classes), *map(str, sources)],
            check=True,
        )


def generate_chapter(chapter, classes, stdlib, org_json):
    # Same fixture order as NativeContentRepository; earlier sources win on duplicate IDs.
    fixtures = [
        ASSETS / "content-samples-v1.json",
        ASSETS / "chapter1-t2-native.json",
        # The chapter-27 fixture is the canonical owner of all eight practice banks.
        # Include it while generating lesson packs so bank records are emitted beside
        # their actual lesson topics (including records not present in the lesson slice).
        *([ASSETS / "chapter-27-native.json"] if chapter != 27 else []),
        ASSETS / f"chapter-{chapter:02d}-native.json",
    ]
    fixtures = list(dict.fromkeys(path for path in fixtures if path.exists()))
    if chapter != 27 and not (ASSETS / "chapter-27-native.json").is_file():
        raise FileNotFoundError("Missing canonical chapter-27 practice-bank fixture")
    if not any(path.name == f"chapter-{chapter:02d}-native.json" for path in fixtures):
        raise FileNotFoundError(f"Missing chapter fixture for chapter {chapter}")

    with tempfile.TemporaryDirectory() as tmp:
        clean = []
        for fixture in fixtures:
            target = Path(tmp) / fixture.name
            data = json.loads(fixture.read_text(encoding="utf-8"))
            target.write_text(
                json.dumps(without_nulls(data), ensure_ascii=False, separators=(",", ":")),
                encoding="utf-8",
            )
            clean.append(str(target))

        output = CONTENT / f"chapter{chapter:02d}"
        output.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            ["java", "-cp", os.pathsep.join([str(classes), stdlib, org_json]),
             "ir.cctvacademy.nativeapp.content.EmitNativeChapterKt",
             str(chapter), str(output), *clean],
            check=True,
        )


def generate_appendices(stdlib, org_json, compiler_jars):
    """Turn the packaged appendix assets into compiled Kotlin objects."""
    reflect = [jar for jar in compiler_jars if Path(jar).name.startswith("kotlin-reflect-")]
    with tempfile.TemporaryDirectory() as tmp:
        classes = Path(tmp) / "classes"
        classes.mkdir()
        patched_reader = Path(tmp) / "ContentFixtureReader.kt"
        patched_reader.write_text(
            (CONTENT / "ContentFixtureReader.kt").read_text(encoding="utf-8").replace("keys.next()", "keys.next().toString()"),
            encoding="utf-8",
        )
        sources = [
            CONTENT / "ContentModel.kt",
            patched_reader,
            CONTENT / "ContentBundleMerger.kt",
            CONTENT / "WorkshopContentParser.kt",
            CONTENT / "PackagedAppendixLoader.kt",
            CONTENT / "AppendixEContent.kt",
            CONTENT / "InterviewQuestions.kt",
            CONTENT.parent / "domain/AcademySearch.kt",
            ROOT / "tools/native-gen/EmitAppendices.kt",
        ]
        classpath = os.pathsep.join([stdlib, org_json, *reflect])
        subprocess.run(
            ["java", "-cp", os.pathsep.join(compiler_jars), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
             "-no-stdlib", "-no-reflect", "-classpath", classpath, "-d", str(classes), *map(str, sources)],
            check=True,
        )
        subprocess.run(
            ["java", "-cp", os.pathsep.join([str(classes), classpath]),
             "ir.cctvacademy.nativeapp.content.EmitAppendicesKt", str(ASSETS), str(CONTENT / "appendices")],
            check=True,
        )


def main():
    if len(sys.argv) != 2:
        raise SystemExit("Usage: generate_native_chapter_pack.py <1..28|all>")
    chapters = selected_chapters(sys.argv[1])
    _, stdlib, org_json, compiler_jars = compiler_configuration()
    with tempfile.TemporaryDirectory() as tmp:
        classes = Path(tmp) / "classes"
        classes.mkdir()
        compile_emitter(classes, stdlib, org_json, compiler_jars)
        for chapter in chapters:
            print(f"Generating Kotlin packs for chapter {chapter}", flush=True)
            generate_chapter(chapter, classes, stdlib, org_json)
    if sys.argv[1] == "all":
        generate_appendices(stdlib, org_json, compiler_jars)
    print(f"PASS generated Kotlin packs for {len(chapters)} chapters: {chapters}")


if __name__ == "__main__":
    main()
