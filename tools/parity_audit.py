#!/usr/bin/env python3
"""Offline parity audit: source HTML  <->  source-index.json  <->  native content fixture.

Read-only. Standard library only. Usage:
  python3 tools/parity_audit.py --html source/index.html --index source/source-index.json \
      --fixture app/src/main/assets/content-samples-v1.json [--json report.json]

Exit code 0 = no hard failure, 1 = at least one FAIL.
Layer A checks that source-index.json faithfully describes index.html.
Layer B checks that every item present in the fixture matches source-index.json.
Layer C (only for chapters listed in fixture_scope.chapters) checks structure per topic:
topic order, tables / static diagrams / motion / images / quiz refs / lab refs / internal links
against the source DOM, table cell text, diagram label text, preserved motion captions, and
completeness of the chapter's quizzes, labs and practice-bank items.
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
        # Policy words = text that lives only in the removed animation (title + SVG labels), i.e. the
        # text of each .motion element minus its <p> captions, which are preserved natively (see C5).
        motion_words = Counter()
        for m in [n for n in parse_dom(st["content_html"]).walk() if "motion" in n.classes and not n.inside("motion")]:
            motion_words.update(tokens(m.own_text()))
            for c in m.children:
                if isinstance(c, Node) and c.tag == "p":
                    motion_words.subtract(tokens(c.own_text()))
        motion_words = +motion_words
        policy = dict((missing & motion_words).items())
        # Button captions of labs are native-UI strings (hard-coded in the lab renderer), not fixture data.
        btn_words = Counter()
        for n_ in parse_dom(st["content_html"]).walk():
            if n_.tag == "button" and n_.inside("lab"):
                btn_words.update(tokens(n_.own_text()))
        for w_, c_ in ((missing - Counter(policy)) & btn_words).items():
            policy[w_] = policy.get(w_, 0) + c_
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
                and norm(fp["title"]) == norm(sp["h"])
                and [norm(x) for x in (fp["options"] or [])] == [norm(x) for x in (sp["o"] or [])]
                and fp["answer"] == sp["a"]
                and norm(fp["common_error"]) == norm(sp["x"]) and norm(fp["safety_note"]) == norm(sp["s"])
                and fp["level"] == sp["l"] and fp["type"] == sp["y"])
        (info if same else fail)(f"B4 practice {fp['source_practice_id']}: {'identical' if same else 'DIFFERS'} (type {fp['type']})")

    for fl in fx["labs"]:
        sl = lab_by_ref.get(fl["source_ref"])
        if not sl:
            fail(f"B5 lab {fl['source_ref']}: not in source-index")
            continue
        same = (norm(fl["title"]) == norm(sl["title"]) and fl["category"] == sl["category"]
                and list(fl["control_ids"]) == list(sl["control_ids"]))
        (info if same else fail)(f"B5 lab {fl['source_ref']}: {'identical' if same else 'DIFFERS'} ({fl['category']})")


def practice_shapes(idx):
    """A9: every one of the source practices has the shape the native practice engine supports."""
    bad, kinds = [], Counter()
    for p in idx["practices"]:
        y, o, a = p["y"], p.get("o") or [], p["a"]
        kinds[y] += 1
        if y == "single":
            ok = isinstance(a, int) and 0 <= a < len(o) >= 2
        elif y == "multi":
            ok = isinstance(a, list) and a and all(isinstance(i, int) and 0 <= i < len(o) for i in a) and len(set(a)) == len(a)
        elif y == "order":
            ok = isinstance(a, list) and sorted(a) == list(range(len(o))) and len(o) >= 2
        elif y == "numeric":
            ok = isinstance(a, (int, float)) and isinstance(p["e"], list) and len(p["e"]) == 2 and isinstance(p["e"][0], (int, float)) and p["e"][0] >= 0
        elif y == "spot":
            keys = re.findall(r'data-k="([^"]+)"', p.get("g") or "")
            ok = bool(keys) and a in keys
        else:
            ok = False
        if not ok:
            bad.append(p["id"])
    (fail if bad else info)(f"A9 practice shapes supported by native engine: {dict(kinds)} unsupported={bad[:8]}")


# ---------------------------------------------------------------- Layer C
from html.parser import HTMLParser

VOID = {"br", "img", "hr", "input", "meta", "link", "col", "source", "wbr", "area", "base", "embed", "track", "param"}


class Node:
    def __init__(self, tag, attrs, parent):
        self.tag, self.attrs, self.parent, self.children, self.text = tag, dict(attrs), parent, [], []

    @property
    def classes(self):
        return (self.attrs.get("class") or "").split()

    def walk(self):
        yield self
        for c in self.children:
            if isinstance(c, Node):
                yield from c.walk()

    def inside(self, cls_or_tag):
        n = self.parent
        while n is not None:
            if cls_or_tag in n.classes or n.tag == cls_or_tag:
                return True
            n = n.parent
        return False

    def own_text(self):
        out = []
        for c in self.children:
            out.append(c.own_text() if isinstance(c, Node) else c)
        return " ".join(out)


class _Tree(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.root = Node("root", [], None)
        self.cur = self.root

    def handle_starttag(self, tag, attrs):
        n = Node(tag, attrs, self.cur)
        self.cur.children.append(n)
        if tag not in VOID:
            self.cur = n

    def handle_startendtag(self, tag, attrs):
        self.cur.children.append(Node(tag, attrs, self.cur))

    def handle_endtag(self, tag):
        n = self.cur
        while n is not None and n.tag != tag:
            n = n.parent
        if n is not None and n.parent is not None:
            self.cur = n.parent

    def handle_data(self, data):
        if self.cur.tag not in ("script", "style"):
            self.cur.children.append(data)


def parse_dom(markup):
    t = _Tree()
    t.feed(markup)
    return t.root


def walk_blocks(blocks):
    for b in blocks:
        yield b
        yield from walk_blocks(b.get("children", []))


def cell_rows(table_node):
    rows = []
    for tr in [n for n in table_node.walk() if n.tag == "tr"]:
        rows.append([norm(c.own_text()) for c in tr.children if isinstance(c, Node) and c.tag in ("td", "th")])
    return rows


def layer_c(idx, fx):
    scope = fx.get("fixture_scope", {})
    topics_fx = {t["native_id"]: t for t in fx["topics"]}
    topics_src = {t["html_id"]: t for t in idx["topics"]}
    for ch in scope.get("chapters", []):
        n, ids = ch["chapter"], ch["topic_ids"]
        want = idx["chapters"][n - 1]["topic_ids"]
        (info if ids == want else fail)(f"C1 chapter {n}: topic order == source chapter order ({len(ids)} topics)")
        fx_order = [t["native_id"] for t in fx["topics"] if t["native_id"] in ids]
        (info if fx_order == ids else fail)(f"C1 chapter {n}: fixture topic order {fx_order == ids}")
        tot = Counter()
        for tid in ids:
            ft, st = topics_fx.get(tid), topics_src[tid]
            if ft is None:
                fail(f"C2 {tid}: missing from fixture")
                continue
            root = parse_dom(st["content_html"])
            nodes = list(root.walk())
            src = {
                "table": [n for n in nodes if n.tag == "table" and not n.inside("motion")],
                "diagram": [n for n in nodes if n.tag == "svg" and not n.inside("motion") and not n.inside("lab") and not n.inside("exercise")],
                "motion": [n for n in nodes if "motion" in n.classes],
                "image": [n for n in nodes if n.tag == "img"],
                "quiz": [n for n in nodes if "exercise" in n.classes],
                "lab": [n for n in nodes if "lab" in n.classes],
            }
            blocks = list(walk_blocks(ft["blocks"]))
            got = {
                "table": [b for b in blocks if b["type"] == "table"],
                "diagram": [b for b in blocks if b["type"] == "diagram"],
                "motion": [b for b in blocks if b["type"] == "motion_omitted"],
                "image": [b for b in blocks if b["type"] == "image_placeholder"],
                "quiz": [b for b in blocks if b["type"] == "quiz_ref"],
                "lab": [b for b in blocks if b["type"] == "lab_ref"],
            }
            diffs = {k: (len(src[k]), len(got[k])) for k in src if len(src[k]) != len(got[k])}
            for k in src:
                tot[k] += len(src[k])
            (fail if diffs else info)(f"C2 {tid}: structure src/fixture " + (f"MISMATCH {diffs}" if diffs else
                " ".join(f"{k}={len(src[k])}" for k in src)))
            # C3 tables: cell text identical and in order
            for i, (sn, fb) in enumerate(zip(src["table"], got["table"]), 1):
                frows = [[norm(c["text"]) for c in r] for r in fb["rows"]]
                same = cell_rows(sn) == frows
                (info if same else fail)(f"C3 {tid} table[{i}]: cell text {'identical' if same else 'DIFFERS'} ({len(frows)} rows)")
            # C4 diagrams: label text identical
            for i, (sn, fb) in enumerate(zip(src["diagram"], got["diagram"]), 1):
                fsvg = parse_dom(fb.get("svg_markup") or "")
                same = tokens(sn.own_text()) == tokens(fsvg.own_text())
                (info if same else fail)(f"C4 {tid} diagram[{i}]: svg label text {'identical' if same else 'DIFFERS'}; "
                                         f"animated={fb.get('is_animated')}")
                if re.search(r"<(script|animate|set|foreignObject)\b|animation\s*:", fb.get("svg_markup") or "", re.I):
                    fail(f"C4 {tid} diagram[{i}]: contains animation/script")
            # C5 motion captions preserved
            fx_text = [norm(strip_tags(b.get("safe_raw_html", ""))) for b in blocks if b["type"] == "paragraph"]
            for m in src["motion"]:
                for c in m.children:
                    if isinstance(c, Node) and c.tag == "p" and norm(c.own_text()):
                        ok = norm(c.own_text()) in fx_text
                        (info if ok else fail)(f"C5 {tid}: motion caption {'preserved' if ok else 'MISSING'}: {norm(c.own_text())[:40]}")
            # C6 internal links outside motion
            src_links = sorted(n.attrs.get("href") for n in nodes if n.tag == "a" and (n.attrs.get("href") or "").startswith("#") and not n.inside("motion"))
            top = [b for b in ft["blocks"] if b["type"] != "motion_omitted"]
            fx_links = sorted(re.findall(r'<a\b[^>]*\bhref="(#[^"]*)"', " ".join(b.get("safe_raw_html", "") for b in top)))
            (info if src_links == fx_links else fail)(f"C6 {tid}: internal links src={len(src_links)} fixture={len(fx_links)}")
        info(f"C2 chapter {n} totals (source): " + " ".join(f"{k}={v}" for k, v in tot.items()))
        # C7 completeness of the chapter's satellites
        nums = {topics_src[t]["learning_number"] for t in ids}
        for kind, src_set, fx_set in (
            ("quizzes", {q["source_ref"] for q in idx["quizzes"] if q["topic_html_id"] in ids}, {q["source_ref"] for q in fx["quizzes"]}),
            ("labs", {l["source_ref"] for l in idx["labs"] if l["topic_html_id"] in ids}, {l["source_ref"] for l in fx["labs"]}),
            ("practices", {p["id"] for p in idx["practices"] if p["t"] in nums}, {p["source_practice_id"] for p in fx["practices"]}),
        ):
            miss = sorted(src_set - fx_set)
            (info if not miss else fail)(f"C7 chapter {n} {kind}: source={len(src_set)} missing={len(miss)} {miss[:5]}")


# ---------------------------------------------------------------- Layer D/E
def layer_d(src, idx, nav_path, kt_engines_path):
    """D: navigation index == source ids/titles; every source link classified; cards of t16/t23 == source JS."""
    if nav_path:
        nav = json.load(open(nav_path, encoding="utf-8"))
        want_t = [(t["html_id"], t["title"], t["learning_number"]) for t in idx["topics"]]
        got_t = [(t["id"], t["title"], t["learning_number"]) for t in nav["topics"]]
        (info if want_t == got_t else fail)(f"D1 navigation index topics == source ({len(got_t)})")
        want_a = [(t["html_id"], t["title"]) for t in idx["appendices"]]
        got_a = [(t["id"], t["title"]) for t in nav["appendices"]]
        (info if want_a == got_a else fail)(f"D1 navigation index appendices == source ({len(got_a)})")
        ids = {t[0] for t in got_t} | {t[0] for t in got_a}
        kinds = Counter()
        for link in idx["internal_links"]:
            tid = link.get("target_id")
            kinds["topic" if tid in {t[0] for t in got_t} else "appendix" if tid in {t[0] for t in got_a} else "page-anchor" if link.get("target_exists") else "BROKEN"] += 1
        (fail if kinds["BROKEN"] else info)(f"D2 source internal links by target kind (all {sum(kinds.values())}): {dict(kinds)}")
    if kt_engines_path:
        kt = open(kt_engines_path, encoding="utf-8").read()
        for name, cid in (("osiCards", "osi-list"), ("tcpUdpCards", "tcpudp-list")):
            m = re.search(r"val " + name + r" = listOf\(([\s\S]*?)\n    \)", kt)
            kcards = re.findall(r'LabCard\("([^"]*)",\s*"([^"]*)"\)', m.group(1)) if m else []
            i = src.index("cards('%s'" % cid)
            j = src.index("]);", i)
            jcards = re.findall(r"\{label:'((?:[^'\\]|\\.)*)',answer:'((?:[^'\\]|\\.)*)'\}", src[i:j])
            (info if kcards == jcards and kcards else fail)(f"D3 {name}: app cards == source JS cards ({len(jcards)})")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--html", required=True)
    ap.add_argument("--index", required=True)
    ap.add_argument("--fixture", required=True)
    ap.add_argument("--json")
    ap.add_argument("--nav-index")
    ap.add_argument("--app-engines")
    args = ap.parse_args()
    raw = open(args.html, "rb").read()
    src = raw.decode("utf-8")
    idx = json.load(open(args.index, encoding="utf-8"))
    fx = json.load(open(args.fixture, encoding="utf-8"))
    layer_a(src, idx, raw)
    practice_shapes(idx)
    layer_b(src, idx, fx)
    layer_c(idx, fx)
    layer_d(src, idx, args.nav_index, args.app_engines)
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
