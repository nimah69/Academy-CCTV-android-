#!/usr/bin/env python3
"""Build the native bundle of chapter 28 (AFTA preparation) from source/afta/chapter28.py."""
import hashlib
import json
import runpy
from pathlib import Path

from source_inputs import SOURCE_HTML_SHA

ROOT = Path(__file__).resolve().parents[1]
CHAPTER = 28
FIRST_TOPIC = 401
TITLE = "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)"
NOTICE = "این درس تألیف هوش مصنوعی برای آمادگی آزمون است و جزو متن منبع اصلی دوره نیست. آن را با منابع رسمی تطبیق دهید."
FA = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")


def block(topic, order, kind, **fields):
    ref = f"source/afta/chapter28.py#{topic}.{order}"
    return {"id": f"block:{topic}:{order}", "order": order, "source_path": str(order), "source_ref": ref,
            "type": kind, **fields}


def build(lessons):
    topics, quizzes = [], []
    for number, (title, body, questions) in enumerate(lessons, 1):
        tid = f"t{FIRST_TOPIC + number - 1}"
        blocks = []

        def add(kind, **fields):
            blocks.append(block(tid, len(blocks) + 1, kind, **fields))

        add("heading", level=2, text=title, role="topic_title")
        add("note", label="متن تکمیلی", text=NOTICE)
        for item in body:
            kind = item[0]
            if kind == "heading":
                add("heading", level=3, text=item[1])
            elif kind == "paragraph":
                add("paragraph", text=item[1])
            elif kind == "list":
                add("list", ordered=False, items=item[1], text="\n".join(item[1]))
            elif kind == "table":
                rows = [[{"text": c, "header": r == 0} for c in row] for r, row in enumerate(item[1])]
                add("table", rows=rows)
            elif kind in ("tip", "trap"):
                add("callout" if kind == "tip" else "trap", label=item[1], text=item[2], classes=[kind])
        for ordinal, (question, answer, wrong, why) in enumerate(questions, 1):
            qid = f"quiz:afta-{number:02d}-{ordinal}"
            # Rotate deterministically so the right answer is not always in the same place.
            position = hashlib.sha256(qid.encode()).digest()[0] % (len(wrong) + 1)
            options = wrong[:position] + [answer] + wrong[position:]
            quizzes.append({"native_id": qid, "source_ref": f"source/afta/chapter28.py#{tid}.quiz{ordinal}",
                            "topic_html_id": tid, "ordinal_in_topic": ordinal, "question": question,
                            "options": options, "correct_option_indexes": [position], "explanation": why})
            add("quiz_ref", native_ref_id=qid)
        topics.append({"native_id": tid, "source_html_id": tid,
                       "display_label": f"فصل ۲۸ · درس {number}".translate(FA),
                       "learning_number": FIRST_TOPIC + number - 1, "title": title,
                       "display_order_in_chapter": number, "blocks": blocks})
    group = {"native_id": f"group:nav-{CHAPTER}", "source_ref": "source/afta/chapter28.py", "title": TITLE,
             "display_order": CHAPTER, "kind": "chapter", "topic_ids": [t["native_id"] for t in topics]}
    # The SHA only marks which course revision this chapter is merged with.
    return {"schema_version": 1, "source": {"filename": "source/afta/chapter28.py", "sha256": SOURCE_HTML_SHA},
            "chapter_groups": [group], "topics": topics, "quizzes": quizzes,
            "practices": [], "labs": [], "scenarios": [], "appendices": [], "internal_references": []}


def main():
    lessons = runpy.run_path(str(ROOT / "source/afta/chapter28.py"))["LESSONS"]
    bundle = build(lessons)
    for quiz in bundle["quizzes"]:
        if len(set(quiz["options"])) != 4:
            raise SystemExit(f"{quiz['native_id']}: options must be four distinct texts")
    target = ROOT / f"app/src/main/assets/chapter-{CHAPTER}-native.json"
    target.write_text(json.dumps(bundle, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(f"chapter {CHAPTER}: topics={len(bundle['topics'])} quizzes={len(bundle['quizzes'])}")


if __name__ == "__main__":
    main()
