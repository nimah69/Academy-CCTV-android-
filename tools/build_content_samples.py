#!/usr/bin/env python3
"""Build small, traceable Native content fixtures from the audited source-index.json.

Requires beautifulsoup4. It intentionally exports only four requested topics, one numeric
practice and one spot practice; it never exports the full course. External href/src values
are removed from snapshots. Original HTML hashes are retained for source verification.
"""
from __future__ import annotations
import argparse, hashlib, json, re
from pathlib import Path
from bs4 import BeautifulSoup, NavigableString, Tag

EXPECTED_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
TOPIC_IDS = ["t1", "t14", "t109", "t382"]
# p3-1 / p5-2 / p12-7 were hand-copied into the app's SeedData in an earlier prototype; they are real source
# items, so they now come from the generated fixture like every other practice (single source of truth).
PRACTICE_IDS = ["p3-1", "p5-2", "p7-3", "p12-7", "p331-702"]
EXTRA_LAB_REFS = {"#t15 .lab[1]", "#t34 .lab[1]"}


def sha(s: str) -> str:
    return hashlib.sha256(s.encode("utf-8")).hexdigest()


def clean_html(tag: Tag) -> str:
    clone = BeautifulSoup(str(tag), "html.parser")
    for node in clone.find_all(True):
        for attr in ("src", "srcset", "poster"):
            if node.has_attr(attr):
                del node[attr]
        if node.has_attr("href") and re.match(r"(?i)^https?://", str(node.get("href", ""))):
            del node["href"]
        # Never ship inline event handlers from source HTML.
        for attr in list(node.attrs):
            if attr.lower().startswith("on"):
                del node[attr]
    return str(clone)


def node_kind(node: Tag) -> str:
    classes = set(node.get("class", []))
    if node.name in {"h1", "h2", "h3", "h4", "h5", "h6"}: return "heading"
    if node.name == "p": return "paragraph"
    if node.name == "table": return "table"
    if node.name == "math" or classes.intersection({"formula", "equation", "math-block"}): return "formula"
    if node.name == "img": return "image_placeholder"
    if node.name == "svg": return "diagram"
    if node.name in {"pre"}: return "code"
    if node.name == "code": return "inline_code"
    if node.name in {"ul", "ol"}: return "list"
    if node.name == "figure" and "topic-diagram" in classes: return "diagram"
    if node.name == "figure" and "topic-image-reference" in classes: return "image_placeholder"
    if node.name == "div":
        for cls, kind in [("exercise","quiz_ref"),("lab","lab_ref"),("example","example"),("tip","tip"),("trap","trap"),("why","callout"),("alert","callout"),("warning","callout"),("info","callout"),("pdf","source_text"),("sec","section"),("part-note","note"),("motion","motion_omitted")]:
            if cls in classes: return kind
    if node.name == "span" and "tnum" in classes: return "source_metadata"
    if node.name == "details": return "disclosure"
    if node.name == "figure": return "figure"
    return "html_fragment"


def make_block(node, topic_id: str, order_path: str, topic_title: str, labs_by_ref: dict, quizzes_by_ref: dict, ordinals: dict):
    if isinstance(node, NavigableString):
        value = str(node)
        if not value.strip(): return None
        raw = value
        raw_hash=sha(raw)
        return {"id": f"block:{topic_id}:{sha(order_path+'|'+raw_hash)[:16]}", "type": "text_fragment", "order": int(order_path.split(".")[-1]), "source_path": order_path,
                "source_ref": f"#{topic_id}::node[{order_path}]", "source_html_id": None,
                "text": value, "raw_sha256": raw_hash, "safe_raw_html": value}
    if not isinstance(node, Tag): return None
    kind = node_kind(node)
    raw_original = str(node)
    raw_hash = sha(raw_original)
    result = {"id": f"block:{topic_id}:{sha(order_path+'|'+raw_hash)[:16]}", "type": kind, "order": int(order_path.split(".")[-1]), "source_path": order_path,
              "source_ref": f"#{topic_id}::node[{order_path}]", "source_html_id": node.get("id"),
              "classes": list(node.get("class", [])), "raw_sha256": raw_hash,
              "safe_raw_html": clean_html(node)}
    if kind == "motion_omitted":
        return {"id": result["id"], "type": kind, "order": int(order_path.split(".")[-1]), "source_path": order_path, "source_ref": result["source_ref"],
                "source_html_id": result["source_html_id"], "raw_sha256": result["raw_sha256"],
                "omitted_reason": "animation_and_motion_are_excluded_by_project_policy"}
    if kind == "image_placeholder":
        img = node if node.name == "img" else node.find("img")
        cap = node.find("figcaption") if node.name != "img" else None
        result.update({"alt_text": (img.get("alt", "") if img else "") or (node.get("aria-label", "") or ""),
                       "caption": cap.get_text(" ", strip=True) if cap else (node.get_text(" ", strip=True) if node.name != "img" else ""),
                       "placeholder_state": "awaiting_local_asset", "external_source_removed": True})
        return result
    if kind == "diagram":
        svg = node if node.name == "svg" else node.find("svg")
        cap = node.find("figcaption") if node.name != "svg" else None
        result.update({"svg_markup": clean_html(svg) if svg else None,
                       "accessibility_label": (svg.get("aria-label", "") if svg else ""),
                       "caption": cap.get_text(" ", strip=True) if cap else "", "is_animated": False})
        return result
    if kind == "quiz_ref":
        ref = f"#{topic_id} .exercise[{len([x for x in quizzes_by_ref if x.startswith('#'+topic_id+' .exercise[')])+1}]"
        # source_ref is computed from the actual source order via ordinal below
        ordinals["exercise"] = ordinals.get("exercise", 0) + 1
        ordinal = ordinals["exercise"]
        ref = f"#{topic_id} .exercise[{ordinal}]"
        q = quizzes_by_ref.get(ref)
        result.update({"native_ref_id": q["native_id"] if q else None, "source_ref": ref,
                       "ordinal_in_topic": ordinal, "render_as": "QuizBlock"})
        return result
    if kind == "lab_ref":
        ordinals["lab"] = ordinals.get("lab", 0) + 1
        ordinal = ordinals["lab"]
        ref = f"#{topic_id} .lab[{ordinal}]"
        lab = labs_by_ref.get(ref)
        result.update({"native_ref_id": lab["native_id"] if lab else None, "source_ref": ref,
                       "ordinal_in_topic": ordinal, "render_as": "LabBlock"})
        return result
    if kind == "formula":
        result.update({"expression": node.get_text("", strip=False), "notation": node.get("data-notation")})
    elif kind == "heading":
        result.update({"level": int(node.name[1]), "text": node.get_text(" ", strip=True),
                       "role": "topic_title" if node.name == "h2" and node.get_text(" ", strip=True) == topic_title else "section_heading"})
    elif kind in {"paragraph", "inline_code"}:
        result["text"] = node.get_text("", strip=False)
    elif kind == "table":
        rows=[]
        for tr in node.find_all("tr"):
            cells=[]
            for cell in tr.find_all(["th","td"], recursive=False):
                cells.append({"kind":"header" if cell.name=="th" else "data", "text":cell.get_text(" ",strip=True),
                              "colspan":int(cell.get("colspan",1)), "rowspan":int(cell.get("rowspan",1))})
            rows.append(cells)
        result["rows"] = rows
    elif kind == "code":
        result["code"] = node.get_text("", strip=False)
        result["language"] = node.get("data-language") or node.get("class", [None])[0]
    elif kind == "list":
        result["ordered"] = node.name == "ol"
        result["items"] = [li.get_text(" ",strip=True) for li in node.find_all("li",recursive=False)]
    elif kind in {"callout","source_text","example","tip","trap","section","note","disclosure","figure","html_fragment"}:
        label = node.find(class_="lbl", recursive=False)
        result["label"] = label.get_text(" ",strip=True) if label else None
        result["text"] = node.get_text(" ",strip=True)
        result["children"] = []
        child_idx=0
        for child in node.children:
            child_idx += 1
            result["children"].extend(make_blocks(child, topic_id, f"{order_path}.{child_idx}", topic_title, labs_by_ref, quizzes_by_ref, ordinals))
    else:
        result["text"] = node.get_text(" ",strip=True)
    return result


def motion_captions(node: Tag, topic_id: str, order_path: str, topic_title: str, labs_by_ref: dict, quizzes_by_ref: dict, ordinals: dict):
    """Educational prose inside an omitted motion block (e.g. <p class="cap">) is content, not animation.

    Only the animation itself (title label, SVG, controls) is dropped. Every direct <p> child of the
    motion container becomes a normal native paragraph block, with its real node path preserved.
    """
    out = []
    idx = 0
    for child in node.children:
        idx += 1
        if isinstance(child, Tag) and child.name == "p" and child.get_text("", strip=True):
            blk = make_block(child, topic_id, f"{order_path}.{idx}", topic_title, labs_by_ref, quizzes_by_ref, ordinals)
            if blk is not None:
                blk["origin"] = "motion_caption_preserved"
                out.append(blk)
    return out


def make_blocks(child, topic_id, order_path, topic_title, labs_by_ref, quizzes_by_ref, ordinals):
    blk = make_block(child, topic_id, order_path, topic_title, labs_by_ref, quizzes_by_ref, ordinals)
    if blk is None:
        return []
    res = [blk]
    if blk["type"] == "motion_omitted":
        res += motion_captions(child, topic_id, order_path, topic_title, labs_by_ref, quizzes_by_ref, ordinals)
    return res


def main():
    ap=argparse.ArgumentParser(); ap.add_argument("--source-index",required=True); ap.add_argument("--output",required=True)
    ap.add_argument("--chapter",type=int,action="append",default=[],help="1-based nav chapter to migrate completely (all topics, their quizzes, labs and practice-bank items); repeatable")
    args=ap.parse_args(); d=json.loads(Path(args.source_index).read_text(encoding="utf-8"))
    assert d["source"]["sha256"] == EXPECTED_HTML_SHA, "Source HTML hash mismatch"
    # Scope = the original 4 audited sample topics + every topic of each requested chapter, in source chapter order.
    topic_ids = list(TOPIC_IDS)
    practice_ids = list(PRACTICE_IDS)
    chapter_scope = []
    learning_to_tid = {t["learning_number"]: t["html_id"] for t in d["topics"]}
    for n in args.chapter:
        ch = d["chapters"][n-1]
        chapter_scope.append({"chapter":n,"title":ch["title"],"topic_ids":list(ch["topic_ids"])})
        for tid_ in ch["topic_ids"]:
            if tid_ not in topic_ids: topic_ids.append(tid_)
        nums = {t["learning_number"] for t in d["topics"] if t["html_id"] in ch["topic_ids"]}
        for pr in d["practices"]:
            if pr["t"] in nums and pr["id"] not in practice_ids: practice_ids.append(pr["id"])
    # Practices are always emitted in the order of source-index.json (the order of the source practice banks).
    source_pos = {pr["id"]: i for i, pr in enumerate(d["practices"])}
    practice_ids.sort(key=lambda pid: source_pos[pid])
    topics={t["html_id"]:t for t in d["topics"]}
    quizzes_by_ref={}
    for q in d["quizzes"]:
        q["native_id"]="quiz:"+sha(q["source_ref"])[:16]
        quizzes_by_ref[q["source_ref"]]=q
    labs_by_ref={}
    for l in d["labs"]:
        l["native_id"]="lab:"+sha(l["source_ref"])[:16]
        labs_by_ref[l["source_ref"]]=l
    practice_by_id={p["id"]:p for p in d["practices"]}
    sample_practices=[]
    for pid in practice_ids:
        p=practice_by_id[pid]
        source_ref=f"practice-bank:{p['bank']}/items/{p['id']}"
        row={"native_id":"practice:"+p["id"], "source_html_id":None, "source_ref":source_ref,
             "source_practice_id":p["id"], "source_topic_learning_number":p["t"],
             "source_topic_html_id":next((t["html_id"] for t in d["topics"] if t["learning_number"]==p["t"]),None),
             "bank_number":p["bank"], "level":p["l"], "type":p["y"], "title":p["h"], "prompt":p["q"],
             "options":p["o"], "answer":p["a"], "explanation":p["w"], "common_error":p["x"],
             "safety_note":p["s"], "numeric_rule":p["e"] if p["y"]=="numeric" else None,
             "spot_svg":clean_html(BeautifulSoup(p["g"],"html.parser")) if p.get("g") else None, "spot_zones":[], "uninterpreted_source_fields":{k:p[k] for k in ("ga",) if k in p}}
        if p["y"]=="spot" and p.get("g"):
            svg=BeautifulSoup(p["g"],"html.parser")
            row["spot_zones"]=[{"key":g.get("data-k"),"label":g.get("aria-label"),"source_order":i}
                               for i,g in enumerate(svg.select("[data-k]"),1)]
        sample_practices.append(row)
    selected_quizzes=[]
    for q in d["quizzes"]:
        if q["topic_html_id"] in topic_ids:
            selected_quizzes.append({"native_id":q["native_id"],"source_html_id":q["source_html_id"],
              "source_ref":q["source_ref"],"topic_html_id":q["topic_html_id"],"ordinal_in_topic":q["ordinal_in_topic"],
              "question":q["question"],"options":q["options"],"correct_option_indexes":q["correct_option_indexes"],
              "explanation":q["explanation"],"source_content_html_sha256":sha(q["content_html"])})
    selected_labs=[]
    for l in d["labs"]:
        if l["topic_html_id"] in topic_ids or l["source_ref"] in EXTRA_LAB_REFS:
            soup=BeautifulSoup(l["content_html"],"html.parser")
            controls=[]
            for i,c in enumerate(soup.find_all(["input","select","button","textarea"]),1):
                item={"order":i,"tag":c.name,"html_id":c.get("id"),"label":None,"input_type":c.get("type"),"default_value":c.get("value")}
                label=c.find_parent(class_="lf")
                if label:
                    lab=label.find("label",recursive=False); item["label"]=lab.get_text(" ",strip=True) if lab else None
                if c.name=="select": item["options"]=[{"value":o.get("value"),"label":o.get_text(" ",strip=True),"selected":o.has_attr("selected")} for o in c.find_all("option")]
                controls.append(item)
            mount_ids=[x.get("id") for x in soup.find_all(id=True)]
            script_refs=[]
            if l["category"]=="javascript_generated":
                for sc in d["scripts"]:
                    if any(mid and mid in sc["source"] for mid in mount_ids):
                        script_refs.append({"script_ordinal":sc["ordinal"],"script_html_id":sc["html_id"],"source_sha256":sc["sha256"],"source_bytes":sc["bytes"]})
            selected_labs.append({"native_id":l["native_id"],"source_html_id":l["source_html_id"],"source_ref":l["source_ref"],
              "topic_html_id":l["topic_html_id"],"ordinal_in_topic":l["ordinal_in_topic"],"category":l["category"],
              "title":l["title"],"control_count":l["control_count"],"control_ids":l["control_ids"],"controls":controls,
              "dynamic_mount_ids":mount_ids if l["category"]=="javascript_generated" else [],"script_refs":script_refs,
              "raw_html_sha256":sha(l["content_html"]),"safe_raw_html":clean_html(soup)})
    sample_topics=[]
    for tid in topic_ids:
        t=topics[tid]; soup=BeautifulSoup(t["content_html"],"html.parser")
        blocks=[]; idx=0; ordinals={"exercise":0,"lab":0}
        for child in soup.contents:
            idx+=1
            blocks.extend(make_blocks(child,tid,str(idx),t["title"],labs_by_ref,quizzes_by_ref,ordinals))
        chapter=next((c for c in d["chapters"] if tid in c["topic_ids"]),None)
        sample_topics.append({"native_id":tid,"source_html_id":t["html_id"],"source_ref":"#"+tid,
          "chapter_group_title":t["chapter_group"],"display_label":t["display_label"],"learning_number":t["learning_number"],
          "title":t["title"],"source_order_in_index":next(i for i,x in enumerate(d["topics"],1) if x["html_id"]==tid),
          "display_order_in_chapter":(chapter["topic_ids"].index(tid)+1 if chapter else None),
          "source_content_html_sha256":sha(t["content_html"]),"element_counts":t["element_counts"],"blocks":blocks})
    # Appendix B: preserve its complete static HTML tables and the 33 data-driven port rows.
    appendix_rows=[]
    appendix=next(x for x in d["appendices"] if x["html_id"]=="apB")
    appendix_soup=BeautifulSoup(appendix["content_html"],"html.parser")
    appendix_blocks=[]
    appendix_ordinals={"exercise":0,"lab":0}
    for appendix_idx, child in enumerate(appendix_soup.contents,1):
        appendix_blocks.extend(make_blocks(child,"apB",str(appendix_idx),appendix["title"],labs_by_ref,quizzes_by_ref,appendix_ordinals))
    port_script=next(sc["source"] for sc in d["scripts"] if "function renderPorts" in sc["source"])
    port_array=re.search(r"var\s+PORTS\s*=\s*(\[.*?\])\s*;",port_script,re.S)
    if not port_array: raise ValueError("Could not locate source PORTS array")
    port_objects=re.findall(r"\{([^{}]*)\}",port_array.group(1),re.S)
    ports=[]
    for obj in port_objects:
        fields={}
        for match in re.finditer(r"([A-Za-z_][A-Za-z0-9_]*)\s*:\s*'((?:\\.|[^'\\])*)'",obj,re.S):
            fields[match.group(1)]=re.sub(r"\\(.)",lambda m:{"n":"\n","t":"\t"}.get(m.group(1),m.group(1)),match.group(2))
        if fields:
            required={"port","service","desc","cat","proto","risk"}
            if set(fields)!=required: raise ValueError(f"Unexpected PORTS record fields: {set(fields)}")
            ports.append(fields)
    if len(ports)!=33: raise ValueError(f"Expected 33 source ports, got {len(ports)}")
    appendix_rows.append({
      "native_id":"appendix:apB","source_html_id":"apB","source_ref":"#apB",
      "display_label":appendix["display_label"],"title":appendix["title"],
      "display_order":next(i for i,x in enumerate(d["appendices"],1) if x["html_id"]=="apB"),
      "source_content_html_sha256":sha(appendix["content_html"]),"blocks":appendix_blocks,
      "ports":ports,
      "references":[
        {"kind":"internal","href":"#t352","target_id":"t352","label":"موضوع ۳۵۶","target_exists":any(t["html_id"]=="t352" for t in d["topics"])},
        {"kind":"external","href":"https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml","label":"IANA Service Name and Transport Protocol Port Number Registry"}
      ],
      "port_categories":{"web":"وب","remote":"دسترسی از راه دور","stream":"استریم","infra":"زیرساخت","vendor":"اختصاصی سازنده"}
    })
    # only one chapter group record is needed for fixture navigation examples
    chapter_rows=[]
    for c in d["chapters"]:
        if any(tid in c["topic_ids"] for tid in topic_ids):
            nav_order=d["chapters"].index(c)+1
            chapter_rows.append({"native_id":f"group:nav-{nav_order:02d}","source_html_id":None,"source_ref":f"source-index:chapters[{nav_order}]","title":c["title"],
              "display_order":nav_order,"kind":"chapter","topic_ids":[x for x in c["topic_ids"] if x in topic_ids]})
    out={"schema_version":1,"source":{"filename":d["source"]["filename"],"sha256":d["source"]["sha256"],"bytes":d["source"]["bytes"]},
      "fixture_scope":{"topic_ids":topic_ids,"practice_ids":practice_ids,**({"chapters":chapter_scope} if chapter_scope else {}),"extra_lab_source_refs":sorted(EXTRA_LAB_REFS),"note":"Samples only; not a course import."},
      "chapter_groups":chapter_rows,"topics":sample_topics,"appendices":appendix_rows,"quizzes":selected_quizzes,"practices":sample_practices,"labs":selected_labs,
      "scenarios":[],"internal_references":[],
      "omission_policy":{"motion":"animation/SVG/title omitted from Native fixture; educational <p> captions inside it are preserved as paragraph blocks; original raw block hash retained","images":"external src/href removed; caption and alt retained as local placeholder metadata"}}
    Path(args.output).parent.mkdir(parents=True,exist_ok=True)
    Path(args.output).write_text(json.dumps(out,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
    print(json.dumps({"output":args.output,"topics":len(sample_topics),"blocks":sum(len(t['blocks']) for t in sample_topics),
      "quizzes":len(selected_quizzes),"practices":len(sample_practices),"labs":len(selected_labs),
      "sha256":sha(Path(args.output).read_text(encoding='utf-8'))},ensure_ascii=False))

if __name__=="__main__": main()
