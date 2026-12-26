#!/usr/bin/env python3
"""Validate the phase-2 sample fixture against its audit index and v1 JSON Schema."""
from __future__ import annotations
import argparse, hashlib, json, re
from pathlib import Path
from bs4 import BeautifulSoup

EXPECTED_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"

def sha(s: str) -> str: return hashlib.sha256(s.encode("utf-8")).hexdigest()
def stable(kind: str, source_ref: str) -> str: return kind + ":" + sha(source_ref)[:16]

def walk(blocks):
    for b in blocks:
        yield b
        yield from walk(b.get("children", []))

def main():
    ap=argparse.ArgumentParser(); ap.add_argument("--fixture",required=True); ap.add_argument("--source-index",required=True); ap.add_argument("--schema",required=True)
    a=ap.parse_args(); fixture=json.loads(Path(a.fixture).read_text(encoding="utf-8")); source=json.loads(Path(a.source_index).read_text(encoding="utf-8")); schema=json.loads(Path(a.schema).read_text(encoding="utf-8"))
    assert fixture["source"]["sha256"] == EXPECTED_SHA == source["source"]["sha256"]
    try:
        import jsonschema
        jsonschema.Draft202012Validator(schema).validate(fixture)
        schema_result="jsonschema Draft 2020-12: PASS"
    except ImportError:
        schema_result="jsonschema package unavailable; structural checks only"
    src_topics={t["html_id"]:t for t in source["topics"]}
    fixture_topics=fixture["topics"]
    scope=fixture["fixture_scope"]
    assert [t["native_id"] for t in fixture_topics] == scope["topic_ids"]
    assert [p["source_practice_id"] for p in fixture["practices"]] == scope["practice_ids"]
    assert len({t["native_id"] for t in fixture_topics})==len(fixture_topics)
    assert all(t["native_id"]==t["source_html_id"] for t in fixture_topics)
    for t in fixture_topics:
        original=src_topics[t["source_html_id"]]
        assert t["learning_number"] == original["learning_number"]
        assert t["display_label"] == original["display_label"]
        assert t["title"] == original["title"]
        assert t["source_content_html_sha256"] == sha(original["content_html"])
        source_dom=BeautifulSoup(original["content_html"], "html.parser")
        # Sibling order is judged by the full source node path (11 < 11.3 < 13), because an educational
        # caption preserved from inside an omitted motion block keeps its real nested path.
        path_keys=[tuple(int(x) for x in b["source_path"].split(".")) for b in t["blocks"]]
        assert path_keys == sorted(path_keys), (t["native_id"],path_keys)
        paths=[b["source_path"] for b in walk(t["blocks"])]
        assert len(paths)==len(set(paths)), (t["native_id"],"duplicate source path")
        for b in walk(t["blocks"]):
            assert re.fullmatch(r"[a-f0-9]{64}",b["raw_sha256"])
            assert b["id"] == "block:"+t["native_id"]+":"+sha(b["source_path"]+"|"+b["raw_sha256"])[:16]
            node=source_dom
            for segment in b["source_path"].split("."):
                node=node.contents[int(segment)-1]
            assert sha(str(node)) == b["raw_sha256"], (t["native_id"],b["source_path"],"source fragment hash/order mismatch")
            assert b["order"] == int(b["source_path"].split(".")[-1])
            safe=b.get("safe_raw_html","")
            assert not re.search(r"(?i)\b(?:src|href|srcset|poster)\s*=\s*['\"]https?://",safe), (t["native_id"],b["source_path"])
            if b["type"]=="motion_omitted":
                assert "omitted_reason" in b and "safe_raw_html" not in b
    q_src={q["source_ref"]:q for q in source["quizzes"]}
    q_ids={q["native_id"] for q in fixture["quizzes"]}
    assert len(q_ids)==len(fixture["quizzes"])
    for q in fixture["quizzes"]:
        assert q["native_id"]==stable("quiz",q["source_ref"])
        s=q_src[q["source_ref"]]
        assert q["question"]==s["question"] and q["options"]==s["options"]
        assert q["correct_option_indexes"]==s["correct_option_indexes"]
        assert len(q["options"])==4 and len(q["correct_option_indexes"])==1
        assert all(0<=i<4 for i in q["correct_option_indexes"])
    lab_src={l["source_ref"]:l for l in source["labs"]}
    lab_ids={l["native_id"] for l in fixture["labs"]}
    assert len(lab_ids)==len(fixture["labs"])
    assert {l["category"] for l in fixture["labs"]} == {"html_controls", "javascript_generated", "workshop"}
    script_src={sc["ordinal"]:sc for sc in source["scripts"]}
    for l in fixture["labs"]:
        assert l["native_id"]==stable("lab",l["source_ref"])
        s=lab_src[l["source_ref"]]
        assert l["category"]==s["category"] and l["control_ids"]==s["control_ids"]
        assert l["control_count"]==len(l["controls"])
        assert l["raw_html_sha256"]==sha(s["content_html"])
        if l["category"]=="javascript_generated":
            assert l["dynamic_mount_ids"] and l["script_refs"]
            for ref in l["script_refs"]:
                assert script_src[ref["script_ordinal"]]["sha256"] == ref["source_sha256"]
        else:
            assert not l["script_refs"]
        assert not re.search(r"(?i)\b(?:src|href|srcset|poster)\s*=\s*['\"]https?://",l["safe_raw_html"])
    p_src={p["id"]:p for p in source["practices"]}
    for p in fixture["practices"]:
        s=p_src[p["source_practice_id"]]
        assert p["native_id"]=="practice:"+s["id"]
        assert p["source_topic_learning_number"]==s["t"] and p["level"]==s["l"] and p["type"]==s["y"]
        resolved=[t["html_id"] for t in source["topics"] if t["learning_number"]==s["t"]]
        assert len(resolved)==1 and p["source_topic_html_id"]==resolved[0]
        assert p["answer"]==s["a"] and p["prompt"]==s["q"]
        if p["type"] in ("single","multi","order"):
            assert isinstance(p["options"],list) and len(p["options"])>=2, p["source_practice_id"]
        if p["type"]=="numeric":
            assert isinstance(p["numeric_rule"],list) and len(p["numeric_rule"])==2
            assert isinstance(p["answer"],(int,float))
        if p["type"]=="spot":
            assert "spot_svg" not in p and "spot_zones" not in p
    # Appendix B completeness: preserve all three source tables and all 33 typed IANA/CCTV rows.
    source_apb=next(a for a in source["appendices"] if a["html_id"]=="apB")
    fixture_apb=next(a for a in fixture["appendices"] if a["source_html_id"]=="apB")
    assert fixture_apb["native_id"]=="appendix:apB"
    assert fixture_apb["source_ref"]=="#apB"
    assert fixture_apb["title"]==source_apb["title"]
    assert fixture_apb["source_content_html_sha256"]==sha(source_apb["content_html"])
    source_apb_soup=BeautifulSoup(source_apb["content_html"],"html.parser")
    assert len(source_apb_soup.find_all("table"))==3
    assert sum(1 for b in walk(fixture_apb["blocks"]) if b["type"]=="table")==3
    assert all(not re.search(r"(?i)\b(?:src|href|srcset|poster)\s*=\s*['\"]https?://",b.get("safe_raw_html","")) for b in walk(fixture_apb["blocks"]))
    port_script=next(sc["source"] for sc in source["scripts"] if "function renderPorts" in sc["source"])
    port_array=re.search(r"var\s+PORTS\s*=\s*(\[.*?\])\s*;",port_script,re.S)
    assert port_array
    port_objects=re.findall(r"\{([^{}]*)\}",port_array.group(1),re.S)
    source_ports=[]
    for obj in port_objects:
        fields={}
        for match in re.finditer(r"([A-Za-z_][A-Za-z0-9_]*)\s*:\s*('(?:\\.|[^'])*')",obj,re.S):
            fields[match.group(1)]=json.loads('"'+match.group(2)[1:-1].replace('\\','\\\\').replace('"','\\"')+'"')
        if fields: source_ports.append(fields)
    assert len(source_ports)==33
    assert fixture_apb["ports"]==source_ports
    assert {p["cat"] for p in source_ports}=={"web","remote","stream","infra","vendor"}
    assert fixture_apb["references"][0]["href"]=="#t352"
    assert fixture_apb["references"][0]["target_id"]=="t352"
    assert fixture_apb["references"][0]["target_exists"] is True
    assert fixture_apb["references"][1]["href"]=="https://www.iana.org/assignments/service-names-port-numbers/service-names-port-numbers.xhtml"
    assert fixture_apb["port_categories"]=={"web":"وب","remote":"دسترسی از راه دور","stream":"استریم","infra":"زیرساخت","vendor":"اختصاصی سازنده"}
    for t in fixture_topics:
        for b in walk(t["blocks"]):
            if b["type"]=="quiz_ref": assert b["native_ref_id"] in q_ids
            if b["type"]=="lab_ref": assert b["native_ref_id"] in lab_ids
    # Chapter-scoped completeness: every topic/quiz/lab/practice-bank item of each migrated chapter is present.
    q_by_topic={}
    for q in source["quizzes"]: q_by_topic.setdefault(q["topic_html_id"],[]).append(q["source_ref"])
    fx_q={q["source_ref"] for q in fixture["quizzes"]}
    for ch in scope.get("chapters",[]):
        assert ch["topic_ids"]==source["chapters"][ch["chapter"]-1]["topic_ids"]
        assert all(t in {x["native_id"] for x in fixture_topics} for t in ch["topic_ids"])
        for tid in ch["topic_ids"]:
            assert set(q_by_topic.get(tid,[])) <= fx_q, (tid,"missing quizzes")
            assert {l["source_ref"] for l in source["labs"] if l["topic_html_id"]==tid} <= {l["source_ref"] for l in fixture["labs"]}, (tid,"missing labs")
        nums={t["learning_number"] for t in source["topics"] if t["html_id"] in ch["topic_ids"]}
        assert {p["id"] for p in source["practices"] if p["t"] in nums} <= set(scope["practice_ids"]), "missing practices"
    print("PASS",schema_result)
    print("PASS source hash, topic IDs/learning numbers/content hashes, exact DOM block order/raw fragment hashes and unique block paths")
    print("PASS quiz IDs/options/answer indexes and topic links")
    print("PASS lab IDs/all three categories/control counts/script dependencies/source refs")
    print("PASS numeric and spot practice mapping, answers and hotspot keys")
    assert all(b["type"] not in {"diagram","image_placeholder","figure"} for t in fixture_topics for b in walk(t["blocks"]))
    assert all("spot_svg" not in p and "spot_zones" not in p for p in fixture["practices"])
    print("PASS all image/diagram/SVG blocks and visual descriptions are excluded from Native fixtures")
    print("SUMMARY",json.dumps({"topics":len(fixture["topics"]),"blocks":sum(len(t['blocks']) for t in fixture['topics']),"quizzes":len(fixture['quizzes']),"practices":len(fixture['practices']),"labs":len(fixture['labs'])},ensure_ascii=False))
if __name__=="__main__": main()
