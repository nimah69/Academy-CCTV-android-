#!/usr/bin/env python3
"""Generate a Kotlin NativeContentPack for one chapter from source-index.json.

Usage:
  python tools/generate_native_chapter_pack.py --chapter 1 \
      --index source/source-index.json \
      --out app/src/main/java/ir/cctvacademy/nativeapp/content/ChapterOneNativePack.kt

Offline migration tool only. Generated Kotlin is runtime source of truth for those topic IDs.
Does not execute source JavaScript.
"""
from __future__ import annotations

import argparse
import importlib.util
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def load_engine():
    path = ROOT / "tools/content-migration/migrate.py"
    spec = importlib.util.spec_from_file_location("chapter_engine", path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Cannot load {path}")
    mod = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = mod
    spec.loader.exec_module(mod)
    return mod


def esc(s: object) -> str:
    if s is None:
        return ""
    return (
        str(s)
        .replace("\\", "\\\\")
        .replace('"', '\\"')
        .replace("\n", "\\n")
        .replace("\r", "")
        .replace("\t", "\\t")
    )


def callout_style(style, classes) -> str:
    s = (style or "").lower()
    mapping = {
        "trap": "TRAP",
        "tip": "TIP",
        "alert": "ALERT",
        "example": "EXAMPLE",
        "note": "NOTE",
        "section": "SECTION",
        "disclosure": "DISCLOSURE",
    }
    if s in mapping:
        return f"CalloutStyle.{mapping[s]}"
    classes = classes or []
    if "trap" in classes:
        return "CalloutStyle.TRAP"
    if "section" in classes:
        return "CalloutStyle.SECTION"
    return "CalloutStyle.GENERIC"


def st(block: dict) -> str:
    ref = block.get("source_ref") or ""
    sha = block.get("raw_sha256")
    sha_lit = f'"{sha}"' if sha else "null"
    return (
        f'SourceTrace(sourceRef = "{esc(ref)}", sourceHtmlId = null, '
        f"rawHtmlSha256 = {sha_lit}, safeRawHtml = null)"
    )


def emit_block(bl: dict, ind: int = 20) -> str:
    sp = " " * ind
    t = bl["type"]
    bid = bl["id"]
    order = bl.get("order", 0)
    path = str(bl.get("source_path", order))
    src = st(bl)
    if t == "text_fragment":
        return f'{sp}TextFragmentBlock("{bid}", {order}, "{path}", {src}, "{esc(bl.get("text", ""))}"),'
    if t == "heading":
        level = bl.get("level", 2)
        role = bl.get("role") or "section_heading"
        return (
            f'{sp}HeadingBlock("{bid}", {order}, "{path}", {src}, {level}, '
            f'"{esc(bl.get("text", ""))}", "{role}"),'
        )
    if t in ("motion_omitted", "omitted", "figure"):
        reason = bl.get("reason") or "visual_asset_requires_native_asset_pipeline"
        return f'{sp}OmittedBlock("{bid}", {order}, "{path}", {src}, "{esc(reason)}"),'
    if t == "callout":
        style = callout_style(bl.get("style"), bl.get("classes"))
        label = bl.get("label")
        label_lit = f'"{esc(label)}"' if label else "null"
        text = bl.get("text") or ""
        if label and text.startswith(label):
            text = text[len(label) :].lstrip()
        return (
            f'{sp}CalloutBlock("{bid}", {order}, "{path}", {src}, {style}, {label_lit}, '
            f'"{esc(text)}", emptyList()),'
        )
    if t == "quiz_ref":
        return f'{sp}QuizBlock("{bid}", {order}, "{path}", {src}, "{esc(bl.get("native_ref_id", ""))}"),'
    if t == "practice_ref":
        return f'{sp}PracticeBlock("{bid}", {order}, "{path}", {src}, "{esc(bl.get("native_ref_id", ""))}"),'
    if t == "lab_ref":
        return f'{sp}LabBlock("{bid}", {order}, "{path}", {src}, "{esc(bl.get("native_ref_id", ""))}"),'
    if t in ("paragraph", "source_text"):
        return f'{sp}ParagraphBlock("{bid}", {order}, "{path}", {src}, "{esc(bl.get("text", ""))}"),'
    if t == "list":
        items = ", ".join(f'"{esc(i)}"' for i in (bl.get("items") or []))
        ordered = "true" if bl.get("ordered") else "false"
        return f'{sp}ListBlock("{bid}", {order}, "{path}", {src}, {ordered}, listOf({items})),'
    if t == "table":
        rows = bl.get("rows") or []
        if rows and len(rows) <= 12:
            lines = []
            for row in rows:
                cells = row if isinstance(row, list) else row.get("cells", [])
                texts = []
                for c in cells:
                    texts.append(c.get("text", "") if isinstance(c, dict) else str(c))
                lines.append(" | ".join(texts))
            body = "\\n".join(lines)
            return (
                f'{sp}CalloutBlock("{bid}", {order}, "{path}", {src}, CalloutStyle.GENERIC, '
                f'"جدول", "{esc(body)}", emptyList()),'
            )
        return f'{sp}OmittedBlock("{bid}", {order}, "{path}", {src}, "table_pending_full_native_encoding"),'
    return f'{sp}OmittedBlock("{bid}", {order}, "{path}", {src}, "unsupported_block_type:{t}"),'


def generate(chapter: int, index_path: Path, out_path: Path, class_name: str, pack_id: str) -> dict:
    engine = load_engine()
    if hasattr(engine, "load_json"):
        index = engine.load_json(index_path)
    else:
        index = json.loads(index_path.read_text(encoding="utf-8"))
    bundle = engine.convert(index, None, str(chapter), None)
    src = bundle.get("source")
    if isinstance(src, dict):
        sha = src.get("sha256") or ""
    else:
        sha = (index.get("source") or {}).get("sha256") or ""
    if not sha:
        sha = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"

    title = (
        index["chapters"][chapter - 1]["title"]
        if chapter - 1 < len(index.get("chapters", []))
        else f"Chapter {chapter}"
    )
    topic_ids = []
    topics_code = []
    quizzes_code = []

    for topic in bundle["topics"]:
        tid = topic["native_id"]
        topic_ids.append(tid)
        qs = [q for q in bundle["quizzes"] if q.get("topic_html_id") == tid]
        qblocks = [bl for bl in topic["blocks"] if bl["type"] == "quiz_ref"]
        for i, bl in enumerate(qblocks):
            if i < len(qs):
                bl["native_ref_id"] = qs[i]["native_id"]
        ln = topic.get("learning_number")
        pracs = [
            p
            for p in bundle.get("practices", [])
            if p.get("source_topic_learning_number") == ln
        ]
        for bl in topic["blocks"]:
            if bl["type"] == "practice_ref" and pracs:
                bl["native_ref_id"] = pracs[0]["native_id"]
        labs = [lab for lab in bundle.get("labs", []) if lab.get("topic_html_id") == tid]
        for bl in topic["blocks"]:
            if bl["type"] == "lab_ref" and labs:
                bl["native_ref_id"] = labs[0].get("native_id") or ""

        blocks_code = "\n".join(emit_block(bl) for bl in topic["blocks"])
        tsha = topic.get("source_content_html_sha256")
        sha_lit = f'"{tsha}"' if tsha else "null"
        ln_lit = str(ln) if ln is not None else "null"
        topics_code.append(
            f"""            AcademyTopic(
                id = "{tid}",
                sourceHtmlId = "{tid}",
                source = SourceTrace(sourceRef = "#{tid}", sourceHtmlId = "{tid}", rawHtmlSha256 = {sha_lit}, safeRawHtml = null),
                chapterGroupId = "group:nav-{chapter:02d}",
                displayLabel = "{esc(topic.get("display_label", ""))}",
                learningNumber = {ln_lit},
                title = "{esc(topic.get("title", ""))}",
                displayOrder = {topic.get("display_order_in_chapter") or 0},
                blocks = listOf(
{blocks_code}
                )
            )"""
        )
        for q in qs:
            opts = ", ".join(f'"{esc(o)}"' for o in q["options"])
            idxs = ", ".join(str(i) for i in q["correct_option_indexes"])
            quizzes_code.append(
                f"""            AcademyQuiz(
                id = "{q["native_id"]}",
                source = SourceTrace(sourceRef = "{esc(q.get("source_ref", ""))}", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "{tid}",
                ordinalInTopic = {q.get("ordinal_in_topic", 1)},
                question = "{esc(q["question"])}",
                options = listOf({opts}),
                correctOptionIndexes = listOf({idxs}),
                explanation = "{esc(q.get("explanation", ""))}"
            )"""
            )

    topic_ids_lit = ", ".join(f'"{t}"' for t in topic_ids)
    kotlin = f"""package ir.cctvacademy.nativeapp.content

/**
 * Bulk native pack for chapter {chapter}.
 * Generated by tools/generate_native_chapter_pack.py — re-run after source audit changes.
 */
object {class_name} : NativeContentPack {{
    override val id: String = "{pack_id}"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "{sha}",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-{chapter:02d}",
                title = "{esc(title)}",
                displayOrder = {chapter},
                kind = GroupKind.CHAPTER,
                topicIds = listOf({topic_ids_lit}),
                source = SourceTrace(sourceRef = "source-index:chapters[{chapter}]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
{",".join(chr(10) + t for t in topics_code)}
        ),
        appendices = emptyList(),
        quizzes = listOf(
{",".join(chr(10) + q for q in quizzes_code)}
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}}
"""
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(kotlin, encoding="utf-8")
    return {
        "chapter": chapter,
        "topics": len(topic_ids),
        "quizzes": len(quizzes_code),
        "out": str(out_path),
        "bytes": out_path.stat().st_size,
    }


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--chapter", type=int, required=True)
    ap.add_argument("--index", type=Path, default=ROOT / "source/source-index.json")
    ap.add_argument("--out", type=Path, required=True)
    ap.add_argument("--class-name", default=None)
    ap.add_argument("--pack-id", default=None)
    args = ap.parse_args()
    class_name = args.class_name or f"Chapter{args.chapter:02d}NativePack"
    pack_id = args.pack_id or f"chapter-{args.chapter:02d}-all"
    report = generate(args.chapter, args.index, args.out, class_name, pack_id)
    print(json.dumps(report, ensure_ascii=False))


if __name__ == "__main__":
    main()
