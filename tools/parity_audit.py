#!/usr/bin/env python3
"""Offline parity audit: source HTML  <->  source-index.json  <->  native content fixture.

Read-only. Standard library only. Usage:
  python3 tools/parity_audit.py --html source/index.html --index source/source-index.json \
      --fixture app/src/main/assets/content-samples-v1.json [--json report.json]

Exit code 0 = no hard failure, 1 = at least one FAIL.
Layer A checks that source-index.json faithfully describes index.html.
Layer B checks that every item present in the fixture matches source-index.json.
Words that belong to deliberately removed motion/animation titles are reported as
"policy" differences, never as silent matches.
"""
import argparse, hashlib, html as htmllib, json, re, sys, unicodedata
from collections import Counter

FAILS, WARNS, INFO = [], [], []


def fail(msg): FAILS.append(msg)
def warn(msg): WARNS.append(msg)
def info(msg): INFO.append(msg)


def norm(text):
    text = htmllib.unescape(text or "")
    text = unicodedata.normalize("NFC", text).replace("\u00a0", " ")
    return re.sub(r"\s+", " ", text).strip()


def tokens(text):
    return re.findall(r"[\w\u0600-\u06FF]+", norm(text).replace("\u200c", ""))


def strip_tags(markup):
    markup = re.sub(r"<script\b[\s\S]*?</script>", " ", markup, flags=re.I)
    markup = re.sub(r"<style\b[\s\S]*?</style>", " ", markup, flags=re.I)
    return norm(re.sub(r"<[^>]+>", " ", markup))


def without_scripts(markup):
    return re.sub(r"<script\b[\s\S]*?</script>", " ", markup, flags=re.I)


def section_html(src, tag_id):
    m = re.search(r'<section\b[^>]*\bid="%s"[^>]*>' % re.escape(tag_id), src)
    if not m:
        return None
    depth, start = 0, m.start()
    for mm in re.finditer(r"</?section\b[^>]*>", src[start:], flags=re.I):
        depth += -1 if mm.group(0).startswith("</") else 1
        if depth == 0:
            return src[start:start + mm.end()]
    return None


def collect_strings(obj, out, skip=("safe_raw_html", "source_ref", "native_id", "source_html_id",
                                    "raw_html_sha256", "source_content_html_sha256", "source_path")):
    if isinstance(obj, str):
        out.append(obj)
    elif isinstance(obj, dict):
        for key, value in obj.items():
            if key not in skip:
                collect_strings(value, out, skip)
    elif isinstance(obj, list):
        for value in obj:
            collect_strings(value, out, skip)


def layer_a(src, idx, raw_html_bytes):
    sha = hashlib.sha256(raw_html_bytes).hexdigest()
    if sha != idx["source"]["sha256"]:
        fail(f"A1 html sha256 {sha[:12]} != source-index {idx['source']['sha256'][:12]}")
    else:
        info(f"A1 html sha256 matches source-index ({sha[:12]}...)")

    body = without_scripts(src)
    ids = re.findall(r'\bid="([^"]+)"', body)
    dup = [k for k, c in Counter(ids).items() if c > 1]
    if dup:
        fail(f"A2 duplicate ids in html: {dup[:5]}")
    topic_ids = [m.group(1) for m in re.finditer(r'<section\b[^>]*class="topic[^"]*"[^>]*\bid="([^"]+)"', body)]
    topic_ids += [m.group(1) for m in re.finditer(r'<section\b[^>]*\bid="([^"]+)"[^>]*class="topic[^"]*"', body)]
    expected = [t["html_id"] for t in idx["topics"]] + [a["html_id"] for a in idx["appendices"]]
    if set(topic_ids) != set(expected):
        fail(f"A3 topic/appendix id sets differ: only-html={sorted(set(topic_ids)-set(expected))[:5]} "
             f"only-index={sorted(set(expected)-set(topic_ids))[:5]}")
    else:
        info(f"A3 {len(topic_ids)} topic+appendix sections match index ids")

    q_html = len(re.findall(r'<div class="q">', body))
    lab_html = len(re.findall(r'class="lab"', body))
    for name, got, want in (("quizzes", q_html, len(idx["quizzes"])), ("labs", lab_html, len(idx["labs"]))):
        (info if got == want else fail)(f"A4 {name}: html={got} index={want}")

    links = re.findall(r'href="#([^"]+)"', body)
    idset = set(ids)
    broken = [l for l in links if l not in idset]
    (info if not broken else fail)(f"A5 internal links: html={len(links)} index={len(idx['internal_links'])} broken={len(broken)}")

    bad_quiz = [q["source_ref"] for q in idx["quizzes"]
                if len(q["options"]) != 4 or len(q["correct_option_indexes"]) != 1]
    (info if not bad_quiz else fail)(f"A6 every quiz has 4 options and 1 correct answer ({len(bad_quiz)} violations)")

    pid = [p["id"] for p in idx["practices"]]
    types = Counter(p["y"] for p in idx["practices"])
    (info if len(pid) == len(set(pid)) == idx["counts"]["practice_items"] else fail)(
        f"A7 practices: {len(pid)} unique={len(set(pid))} types={dict(types)}")

    drift = 0
    for entry in idx["topics"] + idx["appendices"]:
        sec = section_html(src, entry["html_id"])
        if sec is None:
            fail(f"A8 {entry['html_id']}: section not found")
            continue
        a, b = Counter(tokens(strip_tags(sec))), Counter(tokens(strip_tags(entry["content_html"])))
        if sum((a - b).values()) or sum((b - a).values()):
            drift += 1
            if drift <= 5:
                warn(f"A8 {entry['html_id']}: index content_html differs from html section "
                     f"(html-only={sum((a-b).values())}, index-only={sum((b-a).values())})")
    (info if drift == 0 else warn)(f"A8 content_html faithfulness: {drift} of {len(idx['topics'])+len(idx['appendices'])} sections drift")


def layer_b(src, idx, fx):
    by_topic = {t["html_id"]: t for t in idx["topics"] + idx["appendices"]}
    quiz_by_ref = {q["source_ref"]: q for q in idx["quizzes"]}
    prac_by_id = {p["id"]: p for p in idx["practices"]}
    lab_by_ref = {l["source_ref"]: l for l in idx["labs"]}

    for ft in fx["topics"]:
        tid = ft["source_html_id"]
        st = by_topic.get(tid)
        if not st:
            fail(f"B1 {tid}: not in source-index")
            continue
        for fkey, skey in (("title", "title"), ("display_label", "display_label")):
            if norm(ft[fkey]) != norm(st[skey]):
                fail(f"B1 {tid}: {fkey} differs: app='{ft[fkey][:40]}' src='{st[skey][:40]}'")
        app_text = []
        collect_strings(ft["blocks"], app_text)
        for q in fx["quizzes"]:
            if q["topic_html_id"] == tid:
                collect_strings(q, app_text)
        for p in fx["practices"]:
            if p["source_topic_html_id"] == tid:
                collect_strings(p, app_text)
        for l in fx["labs"]:
            if l["topic_html_id"] == tid:
                collect_strings(l, app_text)
        source_words = Counter(tokens(strip_tags(st["content_html"])))
        missing = source_words - Counter(tokens(" ".join(app_text)))
        total = sum(source_words.values())
        policy = {w: c for w, c in missing.items() if w in {"موشن", "ویدئو", "انیمیشن"}}
        real = sum(missing.values()) - sum(policy.values())
        line = (f"B2 {tid}: source words={total} missing={sum(missing.values())} "
                f"(policy/motion={sum(policy.values())}, other={real})")
        if real == 0:
            info(line)
        else:
            warn(line + " -> " + " ".join(f"{w}x{c}" for w, c in missing.most_common(10)))

    for fq in fx["quizzes"]:
        sq = quiz_by_ref.get(fq["source_ref"])
        if not sq:
            fail(f"B3 quiz {fq['source_ref']}: not in source-index")
            continue
        same = (norm(fq["question"]) == norm(sq["question"])
                and [norm(o) for o in fq["options"]] == [norm(o) for o in sq["options"]]
                and fq["correct_option_indexes"] == sq["correct_option_indexes"]
                and norm(fq["explanation"]) == norm(sq["explanation"]))
        (info if same else fail)(f"B3 quiz {fq['source_ref']}: {'identical' if same else 'DIFFERS'}")

    for fp in fx["practices"]:
        sp = prac_by_id.get(fp["source_practice_id"])
        if not sp:
            fail(f"B4 practice {fp['source_practice_id']}: not in source-index")
            continue
        same = (norm(fp["prompt"]) == norm(sp["q"]) and norm(fp["explanation"]) == norm(sp["w"])
                and norm(fp["title"]) == norm(sp["h"]))
        (info if same else fail)(f"B4 practice {fp['source_practice_id']}: {'identical' if same else 'DIFFERS'} (type {fp['type']})")

    for fl in fx["labs"]:
        sl = lab_by_ref.get(fl["source_ref"])
        if not sl:
            fail(f"B5 lab {fl['source_ref']}: not in source-index")
            continue
        same = (norm(fl["title"]) == norm(sl["title"]) and fl["category"] == sl["category"]
                and list(fl["control_ids"]) == list(sl["control_ids"]))
        (info if same else fail)(f"B5 lab {fl['source_ref']}: {'identical' if same else 'DIFFERS'} ({fl['category']})")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--html", required=True)
    ap.add_argument("--index", required=True)
    ap.add_argument("--fixture", required=True)
    ap.add_argument("--json")
    args = ap.parse_args()
    raw = open(args.html, "rb").read()
    src = raw.decode("utf-8")
    idx = json.load(open(args.index, encoding="utf-8"))
    fx = json.load(open(args.fixture, encoding="utf-8"))
    layer_a(src, idx, raw)
    layer_b(src, idx, fx)
    for label, bucket in (("PASS/INFO", INFO), ("WARN", WARNS), ("FAIL", FAILS)):
        print(f"\n== {label} ({len(bucket)})")
        for line in bucket:
            print("  -", line)
    if args.json:
        json.dump({"info": INFO, "warn": WARNS, "fail": FAILS}, open(args.json, "w", encoding="utf-8"),
                  ensure_ascii=False, indent=2)
    sys.exit(1 if FAILS else 0)


if __name__ == "__main__":
    main()
