#!/usr/bin/env python3
"""Source-index driven CCTV Academy migration auditor/converter (Python stdlib only).

The converter is deliberately conservative: unsupported HTML is represented as
html_fragment with a review reason; executable scripts and remote resources are
never copied into the native fixture.
"""
from __future__ import annotations

import argparse
import hashlib
import html
import json
import re
import sys
from dataclasses import dataclass, field
from html.parser import HTMLParser
from pathlib import Path
from typing import Any

SCHEMA_VERSION = 1
VOID = {"area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "param", "source", "track", "wbr"}
DROP_TAGS = {"script", "iframe", "object", "embed"}
KNOWN_CONTAINER_CLASSES = {"callout", "note", "tip", "trap", "example", "warning", "danger", "info", "exercise", "lab", "quiz", "motion"}
BLOCK_TYPES = {"source_metadata", "heading", "paragraph", "text_fragment", "table", "code", "inline_code", "formula", "callout", "source_text", "example", "tip", "trap", "section", "note", "list", "checklist", "quiz_ref", "practice_ref", "lab_ref", "motion_omitted", "disclosure", "figure", "html_fragment"}

def sha(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()

def native_id(kind: str, ref: str) -> str:
    return f"{kind}:{sha(ref)[:16]}"

@dataclass
class Node:
    tag: str
    attrs: dict[str, str] = field(default_factory=dict)
    children: list[Any] = field(default_factory=list)
    parent: "Node | None" = None
    def text(self) -> str:
        return "".join(x.text() if isinstance(x, Node) else x for x in self.children)
    def inner_html(self) -> str:
        return "".join(x.render() if isinstance(x, Node) else html.escape(x, quote=False) for x in self.children)
    def render(self) -> str:
        attrs = "".join(f' {k}="{html.escape(v, quote=True)}"' for k,v in self.attrs.items())
        if self.tag in VOID: return f"<{self.tag}{attrs}>"
        return f"<{self.tag}{attrs}>{self.inner_html()}</{self.tag}>"

class TreeParser(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.root=Node("root"); self.stack=[self.root]
    def handle_starttag(self, tag, attrs):
        node=Node(tag, {k:(v or "") for k,v in attrs}, parent=self.stack[-1])
        self.stack[-1].children.append(node)
        if tag not in VOID: self.stack.append(node)
    def handle_startendtag(self, tag, attrs):
        self.stack[-1].children.append(Node(tag,{k:(v or "") for k,v in attrs},parent=self.stack[-1]))
    def handle_endtag(self, tag):
        for i in range(len(self.stack)-1,0,-1):
            if self.stack[i].tag==tag:
                del self.stack[i:]; break
    def handle_data(self, data):
        if data: self.stack[-1].children.append(data)
    def handle_entityref(self, name): self.stack[-1].children.append(html.unescape(f"&{name};"))
    def handle_charref(self, name): self.stack[-1].children.append(html.unescape(f"&#{name};"))

def parse_fragment(source: str) -> Node:
    p=TreeParser(); p.feed(source); p.close(); return p.root

def safe_html(node: Node) -> str:
    """Sanitize active content, event handlers and external URL attributes."""
    if node.tag in DROP_TAGS: return ""
    attrs={}
    for k,v in node.attrs.items():
        lk=k.lower()
        if lk.startswith("on") or lk in {"srcdoc"}: continue
        if lk in {"src","href","xlink:href","poster"} and re.match(r"(?is)\s*(?:https?:|//|javascript:|data:)",v): continue
        attrs[k]=v
    rendered="".join(safe_html(x) if isinstance(x,Node) else html.escape(x,quote=False) for x in node.children)
    if node.tag in VOID: return "<"+node.tag+"".join(f' {k}="{html.escape(v,quote=True)}"' for k,v in attrs.items())+">"
    return "<"+node.tag+"".join(f' {k}="{html.escape(v,quote=True)}"' for k,v in attrs.items())+">"+rendered+"</"+node.tag+">"

def walk(node: Node, path: str="") -> list[tuple[Node,str]]:
    out=[]
    for i,child in enumerate(node.children,1):
        if isinstance(child,Node):
            p=f"{path}.{i}" if path else str(i); out.append((child,p)); out.extend(walk(child,p))
    return out

def first_class(node: Node) -> str:
    return node.attrs.get("class","").split()[0].lower() if node.attrs.get("class") else ""

def block_for(node: Node, order: int, path: str, topic_id: str, source_ref: str) -> dict[str,Any] | None:
    tag=node.tag.lower(); cls=set(node.attrs.get("class","").lower().split())
    raw=node.render(); digest=sha(raw); ref=f"#{topic_id} {path}"
    base={"id":f"block:{topic_id}:{sha(path+'|'+digest)[:16]}","order":order,"source_path":path,"source_ref":ref,"source_html_id":node.attrs.get("id"),"raw_sha256":digest}
    text=" ".join(node.text().split())
    if tag in DROP_TAGS: return {**base,"type":"motion_omitted","omitted_reason":f"active_or_embedded_content:{tag}"}
    if tag in {"h1","h2","h3","h4","h5","h6"}:
        return {**base,"type":"heading","level":int(tag[1]),"text":text}
    if tag=="p":
        if not text: return None
        return {**base,"type":"paragraph","text":text}
    if tag in {"ul","ol"}:
        items=[" ".join(x.text().split()) for x in node.children if isinstance(x,Node) and x.tag=="li"]
        return {**base,"type":"list","ordered":tag=="ol","items":items}
    if tag=="table":
        rows=[]
        for tr in (x for x,_ in walk(node) if x.tag=="tr"):
            cells=[]
            for c in tr.children:
                if isinstance(c,Node) and c.tag in {"td","th"}:
                    cells.append({"text":" ".join(c.text().split()),"header":c.tag=="th","column_span":int(c.attrs.get("colspan","1") or 1),"row_span":int(c.attrs.get("rowspan","1") or 1)})
            if cells: rows.append(cells)
        return {**base,"type":"table","rows":rows}
    if tag=="pre":
        return {**base,"type":"code","text":node.text()}
    if tag in {"strong","b","em","i","span","a","code"} and text:
        return {**base,"type":"text_fragment" if tag!="code" else "inline_code","text":text}
    if tag in {"img","svg","canvas","video","audio","picture"}:
        # Current native fixture policy intentionally excludes visual payloads.
        return {**base,"type":"figure","omitted_reason":f"visual_asset_requires_native_asset_pipeline:{tag}"}
    if tag in {"div","section","article","blockquote","aside"}:
        if cls & KNOWN_CONTAINER_CLASSES:
            kind=next(iter(sorted(cls & KNOWN_CONTAINER_CLASSES)))
            return {**base,"type":"callout","style":kind,"classes":sorted(cls),"label":next((" ".join(x.text().split()) for x in node.children if isinstance(x,Node) and x.tag=="span" and "lbl" in x.attrs.get("class","").split()),None),"text":text,"safe_raw_html":safe_html(node)}
        # Keep structural wrappers as containers only when they have no child blocks;
        # otherwise recurse to avoid duplicating text in parent and descendants.
        if not any(isinstance(c,Node) and c.tag in {"p","h1","h2","h3","h4","ul","ol","table","pre","div","section","article"} for c in node.children):
            return {**base,"type":"paragraph","text":text} if text else None
        return None
    if text or raw:
        return {**base,"type":"html_fragment","tag":tag,"text":text,"safe_raw_html":safe_html(node),"omitted_reason":"unmapped_html_element_requires_review"}
    return None

def convert_blocks(content_html: str, topic_id: str) -> tuple[list[dict[str,Any]],list[dict[str,str]]]:
    root=parse_fragment(content_html); blocks=[]; review=[]
    candidates=[]
    # Emit only top-level semantic blocks. Nested content is retained by its parent
    # raw fragment or represented in a table/list; unsupported descendants are audited.
    semantic={"h1","h2","h3","h4","h5","h6","p","ul","ol","table","pre","img","svg","canvas","video","audio","picture","blockquote","aside"}
    def visit(parent:Node, prefix=""):
        for i,ch in enumerate(parent.children,1):
            if not isinstance(ch,Node): continue
            path=f"{prefix}.{i}" if prefix else str(i)
            if ch.tag in DROP_TAGS:
                candidates.append((ch,path)); continue
            # Interactive exercises and labs have dedicated typed records below;
            # do not duplicate their markup as prose/callouts.
            if set(ch.attrs.get("class","").lower().split()) & {"exercise","lab","quiz"}:
                continue
            if ch.tag in semantic or (ch.tag in {"div","section","article"} and set(ch.attrs.get("class","").split()) & KNOWN_CONTAINER_CLASSES):
                candidates.append((ch,path))
            else:
                # A leaf/custom element with meaningful text must remain visible to
                # the converter so it becomes an explicit html_fragment review item.
                if ch.text().strip() and not any(isinstance(x,Node) for x in ch.children):
                    candidates.append((ch,path))
                else:
                    visit(ch,path)
    visit(root)
    for n,(node,path) in enumerate(candidates,1):
        block=block_for(node,n,path,topic_id,f"#{topic_id}")
        if block:
            blocks.append(block)
            if block["type"]=="html_fragment" or block.get("omitted_reason"):
                review.append({"source_path":path,"tag":node.tag,"reason":block.get("omitted_reason","unknown")})
    return blocks,review

def load_json(path: Path) -> dict[str,Any]:
    data=json.loads(path.read_text(encoding="utf-8"))
    if not isinstance(data,dict): raise ValueError(f"{path} must contain a JSON object")
    return data

def source_topics(index:dict[str,Any], chapter_filter:str|None=None, topic_filter:str|None=None):
    chapters=index.get("chapters",[])
    topics=index.get("topics",[])
    by_id={str(t.get("html_id") or t.get("id")):t for t in topics}
    selected=[]
    for ci,ch in enumerate(chapters,1):
        ids=ch.get("topic_ids",[]) or []
        title=str(ch.get("title",""))
        chapter_id=str(ch.get("id") or ch.get("html_id") or f"chapter-{ci}")
        if chapter_filter and chapter_filter not in {str(ci),chapter_id,title}: continue
        for ti,tid in enumerate(ids,1):
            tid=str(tid)
            if topic_filter and tid!=topic_filter: continue
            topic=by_id.get(tid)
            if topic is None:
                selected.append({"missing_topic_id":tid,"chapter_title":title,"chapter_order":ci,"topic_order":ti})
            else:
                selected.append({"topic":topic,"chapter":ch,"chapter_order":ci,"topic_order":ti})
    if topic_filter and not any(x.get("topic",{}).get("html_id")==topic_filter for x in selected):
        raise ValueError(f"topic {topic_filter!r} was not found in selected chapter mapping")
    return selected

def audit(index:dict[str,Any], html_path:Path|None, chapter:str|None, topic:str|None) -> dict[str,Any]:
    selected=source_topics(index,chapter,topic)
    counts=index.get("counts",{})
    missing=[x for x in selected if "missing_topic_id" in x]
    report={"status":"NEEDS_REVIEW" if missing else "PASS","source_index_version":index.get("source",{}).get("filename","unknown"),"declared_counts":counts,"selected_topic_count":sum("topic" in x for x in selected),"missing_topic_ids":[x["missing_topic_id"] for x in missing],"chapters_discovered":len(index.get("chapters",[])),"topics_discovered":len(index.get("topics",[])),"appendices_discovered":len(index.get("appendices",[])),"quizzes_discovered":len(index.get("quizzes",[])),"practice_banks_discovered":len(index.get("practice_banks",[])),"labs_discovered":len(index.get("labs",[])),"scenarios_discovered":len(index.get("case_scenarios",[])),"storage_keys":index.get("storage_keys",[]),"html_file_supplied":bool(html_path)}
    if html_path:
        raw=html_path.read_bytes(); report["html_sha256"]=hashlib.sha256(raw).hexdigest(); report["html_bytes"]=len(raw)
        expected=index.get("counts",{}).get("html_sha256")
        report["html_hash_matches_index"]=not expected or expected==report["html_sha256"]
        if not report["html_hash_matches_index"]: report["status"]="FAILED"
    return report


def selected_topic_ids(selected:list[dict[str,Any]]) -> set[str]:
    return {str(x["topic"].get("html_id") or x["topic"].get("id")) for x in selected if "topic" in x}

def source_content_hash(item:dict[str,Any]) -> str:
    return sha(str(item.get("content_html","")))

def convert_quizzes(index:dict[str,Any], topic_ids:set[str]) -> list[dict[str,Any]]:
    out=[]
    for q in index.get("quizzes",[]):
        tid=str(q.get("topic_html_id",""))
        if tid not in topic_ids: continue
        ref=str(q.get("source_ref",""))
        content=str(q.get("content_html",""))
        out.append({
            "native_id":f"quiz:{sha(ref)[:16]}",
            "source_html_id":q.get("source_html_id"),
            "source_ref":ref,
            "topic_html_id":tid,
            "ordinal_in_topic":int(q.get("ordinal_in_topic",0)),
            "question":str(q.get("question","")),
            "options":q.get("options") or [],
            "correct_option_indexes":q.get("correct_option_indexes") or [],
            "explanation":str(q.get("explanation","")),
            "source_content_html_sha256":sha(content),
        })
    return out

def convert_practices(index:dict[str,Any], topic_records:list[dict[str,Any]]) -> list[dict[str,Any]]:
    by_learning={int(t["topic"]["learning_number"]):str(t["topic"].get("html_id") or t["topic"].get("id"))
                 for t in topic_records if "topic" in t and t["topic"].get("learning_number") is not None}
    out=[]
    for bank in index.get("practice_banks",[]):
        bank_number=int(bank.get("bank",0))
        for p in bank.get("items",[]):
            learning=int(p.get("t",0))
            topic_id=by_learning.get(learning)
            if topic_id is None: continue
            kind=str(p.get("y",""))
            if kind not in {"single","multi","numeric","order","spot"}:
                continue
            answer=p.get("a")
            if kind in {"multi","order"} and not isinstance(answer,list): continue
            if kind=="single" and not isinstance(answer,int): continue
            if kind=="numeric" and not isinstance(answer,(int,float)): continue
            if kind=="spot" and not isinstance(answer,str): continue
            extra={k:v for k,v in p.items() if k not in {"id","t","l","y","h","q","o","a","w","x","s","e"}}
            out.append({
                "native_id":f"practice:{p.get('id','')}",
                "source_html_id":None,
                "source_ref":f"practice-bank:{bank_number}/items/{p.get('id','')}",
                "source_practice_id":str(p.get("id","")),
                "source_topic_learning_number":learning,
                "source_topic_html_id":topic_id,
                "bank_number":bank_number,
                "level":int(p.get("l",0)),
                "type":kind,
                "title":str(p.get("h","")),
                "prompt":str(p.get("q","")),
                "options":p.get("o"),
                "answer":answer,
                "explanation":str(p.get("w","")),
                "common_error":str(p.get("x","")),
                "safety_note":str(p.get("s","")),
                "numeric_rule":p.get("e") if kind=="numeric" else None,
                "uninterpreted_source_fields":extra,
            })
    return out

def _label_map(root:Node) -> dict[str,str]:
    labels={}
    for node,_ in walk(root):
        if node.tag=="label" and node.attrs.get("for"):
            labels[node.attrs["for"]]=" ".join(node.text().split())
    return labels

def convert_lab(item:dict[str,Any], scripts:list[dict[str,Any]]) -> dict[str,Any]:
    content=str(item.get("content_html","")); root=parse_fragment(content)
    labels=_label_map(root); controls=[]
    for order,(node,path) in enumerate(walk(root),1):
        if node.tag not in {"input","select","textarea","button"}: continue
        if node.tag=="button" and node.attrs.get("type","button")!="button": continue
        html_id=node.attrs.get("id")
        label=labels.get(html_id or "")
        if not label and node.parent and node.parent.tag=="label": label=" ".join(node.parent.text().split())
        options=[]
        if node.tag=="select":
            for child in node.children:
                if isinstance(child,Node) and child.tag=="option":
                    options.append({"value":child.attrs.get("value"),"label":" ".join(child.text().split()),"selected":"selected" in child.attrs})
        controls.append({"order":order,"tag":node.tag,"html_id":html_id,"label":label,
                         "input_type":node.attrs.get("type"),"default_value":node.attrs.get("value") or node.attrs.get("placeholder"),
                         "options":options})
    refs=[]
    # Script inventory is metadata only; executable source is never included.
    content_ids={node.attrs.get("id") for node,_ in walk(root) if node.attrs.get("id")}
    for script in scripts:
        src=str(script.get("source",""))
        if any(f"getElementById('{cid}')" in src or f'getElementById("{cid}")' in src for cid in content_ids):
            refs.append({"script_ordinal":script.get("ordinal"),"script_html_id":script.get("html_id"),
                         "source_sha256":script.get("sha256"),"source_bytes":script.get("bytes")})
    safe=safe_html(root)
    return {
        "native_id":f"lab:{sha(str(item.get('source_ref','')))[:16]}",
        "source_html_id":item.get("source_html_id"),
        "source_ref":str(item.get("source_ref","")),
        "raw_html_sha256":sha(content),
        "safe_raw_html":safe,
        "topic_html_id":str(item.get("topic_html_id","")),
        "ordinal_in_topic":int(item.get("ordinal_in_topic",0)),
        "category":str(item.get("category","")),
        "title":str(item.get("title","")),
        "controls":controls,
        "dynamic_mount_ids":[x for x in content_ids if x and x not in {c.get("html_id") for c in controls}],
        "script_refs":refs,
    }

def convert_labs(index:dict[str,Any], topic_ids:set[str]) -> list[dict[str,Any]]:
    return [convert_lab(x,index.get("scripts",[])) for x in index.get("labs",[]) if str(x.get("topic_html_id","")) in topic_ids]


def convert_appendices(index:dict[str,Any]) -> tuple[list[dict[str,Any]],list[dict[str,Any]]]:
    out=[]; review=[]
    for order,item in enumerate(index.get("appendices",[]),1):
        html_id=str(item.get("html_id",""))
        content=str(item.get("content_html",""))
        blocks,issues=convert_blocks(content,html_id)
        for issue in issues: review.append({"kind":"appendix_block","appendix_id":html_id,**issue})
        out.append({"native_id":f"appendix:{html_id}","source_html_id":html_id,"source_ref":f"#{html_id}",
            "source_content_html_sha256":sha(content),"source_html_sha256":sha(content),
            "display_label":str(item.get("display_label","")),"title":str(item.get("title","")),
            "display_order":int(item.get("display_order",order)),"source_order_in_index":order,
            "blocks":blocks,"ports":[],"references":[],"port_categories":{},
            "glossary":[],"glossary_categories":{},"glossary_insert_index":0})
        if html_id=="apA":
            review.append({"kind":"appendix_interactive_data_pending","appendix_id":html_id,
                "reason":"glossary entries and category filter data are generated from source JavaScript and are not yet extracted"})
    return out,review

def convert_scenarios(index:dict[str,Any]) -> list[dict[str,Any]]:
    out=[]
    for order,item in enumerate(index.get("case_scenarios",[]),1):
        html_id=str(item.get("html_id",""))
        out.append({"html_id":html_id,"appendix_html_id":str(item.get("appendix_html_id","")),
            "title":str(item.get("title","")),"full_text":str(item.get("full_text","")),
            "display_order":int(item.get("display_order",order))})
    return out

def convert_internal_references(index:dict[str,Any], topic_ids:set[str]) -> list[dict[str,Any]]:
    out=[]
    for i,ref in enumerate(index.get("internal_links",[]),1):
        source=ref.get("source_section_id")
        if source and str(source) not in topic_ids: continue
        href=str(ref.get("href",""))
        if not href.startswith("#"): continue
        out.append({"native_id":f"reference:{sha(href+'|'+str(i))[:16]}",
                    "source_ref":href,"source_topic_id":source,
                    "source_section_id":ref.get("source_section_id"),
                    "target_id":str(ref.get("target_id") or href[1:]),
                    "label":str(ref.get("label","")),
                    "target_exists":bool(ref.get("target_exists",False))})
    return out

def make_reference_block(topic_id:str, kind:str, record:dict[str,Any], ordinal:int) -> dict[str,Any]:
    ref=str(record.get("source_ref",""))
    return {"id":f"block:{topic_id}:{sha(kind+'|'+ref)[:16]}","type":kind,"order":ordinal,
        "source_path":f"generated.{kind}.{ordinal}","source_ref":ref,"source_html_id":None,
        "raw_sha256":sha(ref),"native_ref_id":record["native_id"]}


def convert(index:dict[str,Any], html_path:Path, chapter:str|None, topic_filter:str|None) -> dict[str,Any]:
    selected=source_topics(index,chapter,topic_filter)
    counts=index.get("counts",{})
    html_bytes=html_path.read_bytes()
    source_hash=hashlib.sha256(html_bytes).hexdigest()
    expected=counts.get("html_sha256")
    if expected and expected!=source_hash:
        raise ValueError(f"HTML SHA-256 mismatch: index={expected}, actual={source_hash}")
    groups=[]; topics=[]; review=[]
    for ci,ch in enumerate(index.get("chapters",[]),1):
        title=str(ch.get("title","")); ids=[str(x) for x in ch.get("topic_ids",[]) or []]
        if chapter and chapter not in {str(ci),str(ch.get("id") or ch.get("html_id") or f"chapter-{ci}"),title}: continue
        groups.append({"native_id":f"group:nav-{ci:02d}","source_html_id":ch.get("html_id"),"source_ref":f"source-index:chapters[{ci}]","title":title,"display_order":ci,"kind":"chapter","topic_ids":[x for x in ids if not topic_filter or x==topic_filter]})
    for item in selected:
        if "topic" not in item:
            review.append({"kind":"missing_topic","id":item["missing_topic_id"]}); continue
        t=item["topic"]; tid=str(t.get("html_id") or t.get("id")); content=str(t.get("content_html",""))
        blocks,issues=convert_blocks(content,tid)
        for issue in issues: review.append({"kind":"block","topic_id":tid,**issue})
        ch=item["chapter"]
        topics.append({"native_id":tid,"source_html_id":tid,"source_ref":f"#{tid}","chapter_group_title":str(ch.get("title","")),"display_label":str(t.get("display_label","")),"learning_number":t.get("learning_number"),"title":str(t.get("title","")),"display_order_in_chapter":item["topic_order"],"source_order_in_index":item["topic_order"],"source_content_html_sha256":sha(content),"element_counts":t.get("element_counts",{}),"blocks":blocks})
    topic_ids=selected_topic_ids(selected)
    quizzes=convert_quizzes(index,topic_ids)
    practices=convert_practices(index,selected)
    labs=convert_labs(index,topic_ids)
    references=convert_internal_references(index,topic_ids)
    quiz_counts={}
    for q in quizzes: quiz_counts[q["topic_html_id"]]=quiz_counts.get(q["topic_html_id"],0)+1
    practice_counts={}
    for p in practices: practice_counts[p["source_topic_html_id"]]=practice_counts.get(p["source_topic_html_id"],0)+1
    lab_counts={}
    for lab in labs: lab_counts[lab["topic_html_id"]]=lab_counts.get(lab["topic_html_id"],0)+1
    for topic in topics:
        tid=topic["native_id"]
        for kind,records,key in (("quiz_ref",quizzes,"topic_html_id"),("practice_ref",practices,"source_topic_html_id"),("lab_ref",labs,"topic_html_id")):
            matches=[x for x in records if x.get(key)==tid]
            for n,record in enumerate(matches,1):
                topic["blocks"].append(make_reference_block(tid,kind,record,len(topic["blocks"])+1))
    appendices,appendix_review=convert_appendices(index)
    scenarios=convert_scenarios(index)
    review.extend(appendix_review)
    expected_scenarios=len(index.get("case_scenarios",[]))
    if len(scenarios)!=expected_scenarios: review.append({"kind":"scenario_count_mismatch","expected":expected_scenarios,"actual":len(scenarios)})
    if len(appendices)!=len(index.get("appendices",[])): review.append({"kind":"appendix_count_mismatch","expected":len(index.get("appendices",[])),"actual":len(appendices)})
    outstanding = {}
    
    expected_selected_quizzes=sum(1 for q in index.get("quizzes",[]) if str(q.get("topic_html_id","")) in topic_ids)
    expected_selected_labs=sum(1 for lab in index.get("labs",[]) if str(lab.get("topic_html_id","")) in topic_ids)
    if len(quizzes)!=expected_selected_quizzes: review.append({"kind":"quiz_count_mismatch","expected":expected_selected_quizzes,"actual":len(quizzes)})
    if len(labs)!=expected_selected_labs: review.append({"kind":"lab_count_mismatch","expected":expected_selected_labs,"actual":len(labs)})
    source_inventory={"appendices":len(index.get("appendices",[])),"quizzes":len(index.get("quizzes",[])),
        "practice_banks":len(index.get("practice_banks",[])),"practices":sum(len(b.get("items",[])) for b in index.get("practice_banks",[])),
        "labs":len(index.get("labs",[])),"scenarios":len(index.get("case_scenarios",[])),"internal_references":len(index.get("internal_links",[]))}
    bundle={"schema_version":SCHEMA_VERSION,"source":{"filename":html_path.name,"sha256":source_hash,"bytes":len(html_bytes)},
        "fixture_scope":{"chapter_filter":chapter,"topic_filter":topic_filter,"topic_ids":[t["native_id"] for t in topics]},
        "chapter_groups":groups,"topics":topics,"appendices":appendices,"quizzes":quizzes,"practices":practices,"labs":labs,
        "scenarios":scenarios,"internal_references":references,
        "omission_policy":{"motion":"scripts and animated DOM are not executed; native equivalents require explicit engines",
            "images":"external and embedded visual media are excluded from this text fixture pending local asset pipeline",
            "visual_media":"SVG/canvas/video/audio are reported for manual/native media conversion"},
        "migration_audit":{"status":"NEEDS_REVIEW" if review else "PASS","review_items":review,
            "source_inventory":source_inventory,"converted_counts":{"topics":len(topics),"appendices":len(appendices),"quizzes":len(quizzes),"practices":len(practices),"labs":len(labs),"scenarios":len(scenarios),"internal_references":len(references)}}}
    return bundle

def validate(index:dict[str,Any], bundle:dict[str,Any]) -> dict[str,Any]:
    errors=[]; warnings=[]
    if bundle.get("schema_version")!=1: errors.append("unsupported schema_version")
    source=index.get("counts",{}).get("html_sha256")
    if source and bundle.get("source",{}).get("sha256")!=source: errors.append("source HTML hash mismatch")
    ids=[t.get("native_id") for t in bundle.get("topics",[])]
    if len(ids)!=len(set(ids)): errors.append("duplicate topic native_id")
    declared={str(t.get("html_id") or t.get("id")) for t in index.get("topics",[])}
    unknown=set(ids)-declared
    if unknown: errors.append(f"unknown topic ids: {sorted(unknown)}")
    scope=bundle.get("fixture_scope",{})
    selected=source_topics(index,scope.get("chapter_filter"),scope.get("topic_filter"))
    expected_ids=[str(x["topic"].get("html_id") or x["topic"].get("id")) for x in selected if "topic" in x]
    expected_topics=len(expected_ids)
    if ids!=expected_ids:
        warnings.append("topic identity/order differs from source-index chapter order")
    if len(ids)<expected_topics: warnings.append(f"partial topic conversion: {len(ids)}/{expected_topics}")
    for topic in bundle.get("topics",[]):
        source_topic=next((x["topic"] for x in selected if "topic" in x and str(x["topic"].get("html_id") or x["topic"].get("id"))==topic.get("native_id")),None)
        if source_topic is None:
            errors.append(f"topic not present in selected source scope: {topic.get('native_id')}")
        else:
            expected_fragment=sha(str(source_topic.get("content_html","")))
            if topic.get("source_content_html_sha256")!=expected_fragment:
                errors.append(f"source fragment hash mismatch for {topic.get('native_id')}")
    for t in bundle.get("topics",[]):
        for b in t.get("blocks",[]):
            if b.get("type") not in BLOCK_TYPES: errors.append(f"unsupported block type {b.get('type')}")
            if not b.get("source_ref") or not re.fullmatch(r"[a-f0-9]{64}",b.get("raw_sha256","")): errors.append(f"invalid source trace in {t.get('native_id')}:{b.get('id')}")
    for collection in ("quizzes","practices","labs","appendices","scenarios","internal_references"):
        records=bundle.get(collection,[])
        if not isinstance(records,list): errors.append(f"{collection} must be an array"); continue
        if collection in {"quizzes","practices","labs","appendices","scenarios"}:
            keys={"quizzes":"native_id","practices":"native_id","labs":"native_id","appendices":"native_id","scenarios":"html_id"}
            values=[x.get(keys[collection]) for x in records]
            if len(values)!=len(set(values)): errors.append(f"duplicate identity in {collection}")
    quiz_source=[q for q in index.get("quizzes",[]) if str(q.get("topic_html_id","")) in set(ids)]
    lab_source=[x for x in index.get("labs",[]) if str(x.get("topic_html_id","")) in set(ids)]
    if len(bundle.get("quizzes",[]))!=len(quiz_source): errors.append("quiz source count mismatch")
    if len(bundle.get("labs",[]))!=len(lab_source): errors.append("lab source count mismatch")
    if len(bundle.get("appendices",[]))!=len(index.get("appendices",[])): errors.append("appendix source count mismatch")
    if len(bundle.get("scenarios",[]))!=len(index.get("case_scenarios",[])): errors.append("scenario source count mismatch")
    if len(bundle.get("internal_references",[]))>len(index.get("internal_links",[])): errors.append("internal reference count exceeds source")
    review=bundle.get("migration_audit",{}).get("review_items",[])
    if review: warnings.append(f"{len(review)} block(s) need manual/native review")
    status="FAILED" if errors else ("NEEDS_REVIEW" if warnings or bundle.get("migration_audit",{}).get("status")=="NEEDS_REVIEW" else "PASS")
    return {"status":status,"errors":errors,"warnings":warnings,"converted_topics":len(ids),"expected_topics":expected_topics,"block_count":sum(len(t.get("blocks",[])) for t in bundle.get("topics",[])),"review_item_count":len(review)}

def main():
    p=argparse.ArgumentParser(description=__doc__); sub=p.add_subparsers(dest="command",required=True)
    for name in ("audit","convert","validate"):
        s=sub.add_parser(name); s.add_argument("--source-index",required=True,type=Path); s.add_argument("--html",type=Path); s.add_argument("--output",type=Path); s.add_argument("--chapter"); s.add_argument("--topic")
    a=p.parse_args()
    try:
        index=load_json(a.source_index)
        if a.command=="audit":
            report=audit(index,a.html,a.chapter,a.topic)
        else:
            if not a.html: raise ValueError("--html is required for convert/validate to verify the source hash")
            if a.command=="convert":
                report=convert(index,a.html,a.chapter,a.topic)
                if a.output: a.output.parent.mkdir(parents=True,exist_ok=True); a.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
            else:
                if not a.output: raise ValueError("--output is required for validate")
                report=validate(index,load_json(a.output))
        print(json.dumps(report,ensure_ascii=False,indent=2))
        if report.get("status")=="FAILED": return 2
        if a.command=="validate" and report.get("status")=="NEEDS_REVIEW": return 1
        return 0
    except Exception as exc:
        print(f"ERROR: {exc}",file=sys.stderr); return 2

if __name__=="__main__": raise SystemExit(main())
