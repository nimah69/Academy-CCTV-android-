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

INLINE_TAGS = {"a", "b", "bdi", "br", "code", "em", "i", "mark", "small", "span", "strong", "sub", "sup", "u"}
CONTAINER_TAGS = {"div", "section", "article", "blockquote", "aside", "details", "header", "footer", "main", "nav"}
VISUAL_TAGS = {"img", "svg", "canvas", "video", "audio", "picture"}
INTERACTIVE_CLASSES = {"exercise": "quiz_ref", "quiz": "quiz_ref", "lab": "lab_ref"}

def classes_of(node: Node) -> set[str]:
    return set(node.attrs.get("class","").lower().split())

def omitted_visual(node: Node) -> str | None:
    """Reason when a whole subtree is excluded from the text fixture, else None."""
    if node.tag in VISUAL_TAGS: return f"visual_asset_requires_native_asset_pipeline:{node.tag}"
    if node.tag=="figure" and (classes_of(node) & {"topic-diagram","topic-image-reference"} or any(x.tag in {"img","svg"} for x,_ in walk(node))):
        return "visual_asset_requires_native_asset_pipeline:figure"
    if "motion" in classes_of(node): return "motion_excluded_by_native_policy"
    return None

def visible_text(node: Any) -> str:
    if isinstance(node,str): return node
    if node.tag=="br": return "\n"
    if node.tag in DROP_TAGS or node.tag=="style" or omitted_visual(node): return ""
    text="".join(visible_text(x) for x in node.children)
    return text if node.tag in INLINE_TAGS else f"\n{text}\n"

def clean_text(text: str) -> str:
    """Collapse spacing but keep the source line breaks."""
    return "\n".join(line for line in (" ".join(x.split()) for x in text.split("\n")) if line)

def only_inline(node: Node) -> bool:
    return all(isinstance(x,str) or (x.tag in INLINE_TAGS and only_inline(x)) for x in node.children)

def convert_blocks(content_html: str, topic_id: str, refs: dict[str,list[dict[str,Any]]] | None = None) -> tuple[list[dict[str,Any]],list[dict[str,str]]]:
    """Convert a source fragment in document order. Every visible text node ends up in a block.

    refs holds the typed quiz/lab records; each one is placed where its source markup was.
    """
    root=parse_fragment(content_html); review=[]; used={"quiz_ref":0,"lab_ref":0}; counter=[0]

    def block(path: str, raw: str, kind: str, **fields: Any) -> dict[str,Any]:
        counter[0]+=1
        return {"id":f"block:{topic_id}:{sha(path+'|'+raw)[:16]}","order":counter[0],"source_path":path,
                "source_ref":f"#{topic_id} {path}","source_html_id":None,"raw_sha256":sha(raw),"type":kind,**fields}

    def convert_children(parent: Node, prefix: str) -> list[dict[str,Any]]:
        out: list[dict[str,Any]] = []; run: list[tuple[str,Any]] = []
        def flush():
            if not run: return
            text=clean_text("".join(visible_text(x) for _,x in run))
            if text:
                raw="".join(x.render() if isinstance(x,Node) else x for _,x in run)
                out.append(block(run[0][0],raw,"text_fragment",text=text))
            run.clear()
        for i,child in enumerate(parent.children,1):
            path=f"{prefix}.{i}" if prefix else str(i)
            if isinstance(child,str) or (child.tag in INLINE_TAGS and only_inline(child) and not classes_of(child) & {"lbl","motion"}):
                run.append((path,child)); continue
            flush()
            out.extend(convert_node(child,path))
        flush()
        return out

    def convert_node(node: Node, path: str) -> list[dict[str,Any]]:
        tag=node.tag; cls=classes_of(node); raw=node.render(); text=clean_text(visible_text(node))
        if tag=="style": return []
        if tag in DROP_TAGS:
            review.append({"source_path":path,"tag":tag,"reason":f"active_or_embedded_content:{tag}"})
            return [block(path,raw,"motion_omitted",omitted_reason=f"active_or_embedded_content:{tag}")]
        reason=omitted_visual(node)
        if reason:
            kind="motion_omitted" if reason.startswith("motion") else "figure"
            review.append({"source_path":path,"tag":tag,"reason":reason})
            return [block(path,raw,kind,omitted_reason=reason)]
        interactive=next((INTERACTIVE_CLASSES[c] for c in sorted(cls) if c in INTERACTIVE_CLASSES),None)
        if interactive:
            records=(refs or {}).get(interactive,[]); n=used[interactive]; used[interactive]+=1
            if n<len(records):
                ref=str(records[n].get("source_ref",""))
                return [block(path,ref,interactive,source_ref=ref,native_ref_id=records[n]["native_id"])]
            if refs is not None:
                review.append({"source_path":path,"tag":tag,"reason":f"no_typed_record_for_{interactive}"})
            return []
        if re.fullmatch(r"h[1-6]",tag): return [block(path,raw,"heading",level=int(tag[1]),text=text)]
        if tag=="p": return [block(path,raw,"paragraph",text=text)] if text else []
        if tag in {"ul","ol"}:
            items=[clean_text(visible_text(x)) for x in node.children if isinstance(x,Node) and x.tag=="li"]
            return [block(path,raw,"list",ordered=tag=="ol",items=items)]
        if tag=="table":
            rows=[]
            for tr in (x for x,_ in walk(node) if x.tag=="tr"):
                cells=[{"text":clean_text(visible_text(c)),"header":c.tag=="th","column_span":int(c.attrs.get("colspan","1") or 1),"row_span":int(c.attrs.get("rowspan","1") or 1)}
                       for c in tr.children if isinstance(c,Node) and c.tag in {"td","th"}]
                if cells: rows.append(cells)
            caption=next((clean_text(visible_text(x)) for x,_ in walk(node) if x.tag=="caption"),"")
            return [block(path,raw,"table",rows=rows,**({"caption":caption} if caption else {}))]
        if tag=="pre": return [block(path,raw,"code",text=node.text())]
        if tag in INLINE_TAGS or tag in {"summary","label","button","li"}:
            if not text: return []
            return [block(path,raw,"inline_code" if tag=="code" else "text_fragment",text=text,**({"classes":sorted(cls)} if cls else {}))]
        if tag in CONTAINER_TAGS or tag=="figure":
            if not cls and only_inline(node) and tag!="details":
                return [block(path,raw,"paragraph",text=text)] if text else []
            label=next((clean_text(visible_text(x)) for x in node.children if isinstance(x,Node) and "lbl" in classes_of(x)),None)
            outer=block(path,raw,"disclosure" if tag=="details" else "callout" if cls else "section",text=text,classes=sorted(cls),label=label)
            if cls: outer["style"]=next(iter(sorted(cls & KNOWN_CONTAINER_CLASSES or cls)))
            outer["children"]=convert_children(node,path)
            return [outer] if outer["children"] else []
        review.append({"source_path":path,"tag":tag,"reason":"unmapped_html_element_requires_review"})
        return [block(path,raw,"html_fragment",tag=tag,text=text,safe_raw_html=safe_html(node),omitted_reason="unmapped_html_element_requires_review")]

    blocks=convert_children(root,"")
    for kind,records in (refs or {}).items():
        if len(records)!=used[kind]:
            review.append({"source_path":"-","tag":kind,"reason":f"record_count_mismatch:{len(records)}_records_{used[kind]}_positions"})
    return blocks,review

def missing_source_text(content_html: str, record: dict[str,Any]) -> list[str]:
    """Visible source strings (outside visuals, motion, scripts, quizzes and labs) absent from the blocks."""
    wanted: list[str] = []
    def collect(node: Node):
        if node.tag in DROP_TAGS or node.tag=="style" or omitted_visual(node) or classes_of(node) & set(INTERACTIVE_CLASSES): return
        for x in node.children:
            if isinstance(x,Node): collect(x)
            elif x.strip(): wanted.append(x)
    collect(parse_fragment(content_html))
    found: list[str] = []
    def gather(value: Any):
        if isinstance(value,str): found.append(value)
        elif isinstance(value,list):
            for x in value: gather(x)
        elif isinstance(value,dict):
            for key in ("text","items","rows","caption","children"):
                if key in value: gather(value[key])
    gather(record.get("blocks",[]))
    haystack="".join("".join(found).split())
    return [x.strip() for x in wanted if "".join(x.split()) not in haystack]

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
            # SVG/diagram payloads are omitted; retain the complete textual exercise and answer.
            extra={k:v for k,v in p.items() if k not in {"id","t","l","y","h","q","o","a","w","x","s","e","g"}}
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
    # A dict keeps document order; a set would reorder dynamic_mount_ids on every run.
    content_ids=dict.fromkeys(node.attrs.get("id") for node,_ in walk(root) if node.attrs.get("id"))
    for script in scripts:
        src=str(script.get("source",""))
        if any(f"getElementById('{cid}')" in src or f'getElementById("{cid}")' in src for cid in content_ids):
            refs.append({"script_ordinal":script.get("ordinal"),"script_html_id":script.get("html_id"),
                         "source_sha256":script.get("sha256"),"source_bytes":script.get("bytes")})
    safe=safe_html(root)
    return {
        "native_id":f"lab:{sha(str(item.get('source_ref','')))[:16]}",
        "control_count":len(controls),
        "control_ids":[c["html_id"] for c in controls if c["html_id"]],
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
            "content_html":safe_html(parse_fragment(str(item.get("content_html",""))))})
    return out

def convert_internal_references(index:dict[str,Any], topic_ids:set[str]) -> list[dict[str,Any]]:
    out=[]
    for i,ref in enumerate(index.get("internal_links",[]),1):
        source=ref.get("source_section_id")
        if source and str(source) not in topic_ids: continue
        href=str(ref.get("href",""))
        if not href.startswith("#"): continue
        out.append({"source_section_id":str(source) if source else None,"href":href,
                    "target_id":str(ref.get("target_id") or href[1:]),
                    "label":str(ref.get("label","")),
                    "target_exists":bool(ref.get("target_exists",False))})
    return out

def make_reference_block(topic_id:str, kind:str, record:dict[str,Any], ordinal:int) -> dict[str,Any]:
    ref=str(record.get("source_ref",""))
    return {"id":f"block:{topic_id}:{sha(kind+'|'+ref)[:16]}","type":kind,"order":ordinal,
        "source_path":f"generated.{kind}.{ordinal}","source_ref":ref,"source_html_id":None,
        "raw_sha256":sha(ref),"native_ref_id":record["native_id"]}


def convert(index:dict[str,Any], html_path:Path|None, chapter:str|None, topic_filter:str|None) -> dict[str,Any]:
    selected=source_topics(index,chapter,topic_filter)
    counts=index.get("counts",{})
    source_meta=index.get("source",{})
    expected=counts.get("html_sha256") or source_meta.get("sha256")
    indexed_hash=source_meta.get("sha256") or expected
    if expected and indexed_hash and expected!=indexed_hash:
        raise ValueError(f"source-index HTML hash metadata mismatch: counts={expected}, source={indexed_hash}")
    if html_path is not None:
        html_bytes=html_path.read_bytes()
        source_hash=hashlib.sha256(html_bytes).hexdigest()
        source_bytes=len(html_bytes)
        source_filename=html_path.name
        if expected and expected!=source_hash:
            raise ValueError(f"HTML SHA-256 mismatch: index={expected}, actual={source_hash}")
    else:
        source_hash=str(indexed_hash or "")
        if not re.fullmatch(r"[a-f0-9]{64}",source_hash):
            raise ValueError("source-index is missing a valid audited HTML SHA-256")
        source_bytes=source_meta.get("bytes",counts.get("html_bytes"))
        if not isinstance(source_bytes,int) or source_bytes<0:
            raise ValueError("source-index is missing the audited HTML byte count")
        source_filename=str(source_meta.get("filename") or "source-index.json")
    groups=[]; topics=[]; review=[]
    for ci,ch in enumerate(index.get("chapters",[]),1):
        title=str(ch.get("title","")); ids=[str(x) for x in ch.get("topic_ids",[]) or []]
        if chapter and chapter not in {str(ci),str(ch.get("id") or ch.get("html_id") or f"chapter-{ci}"),title}: continue
        groups.append({"native_id":f"group:nav-{ci:02d}","source_html_id":ch.get("html_id"),"source_ref":f"source-index:chapters[{ci}]","title":title,"display_order":ci,"kind":"chapter","topic_ids":[x for x in ids if not topic_filter or x==topic_filter]})
    for item in selected:
        if "topic" not in item:
            review.append({"kind":"missing_topic","id":item["missing_topic_id"]}); continue
        t=item["topic"]; tid=str(t.get("html_id") or t.get("id")); content=str(t.get("content_html",""))
        ch=item["chapter"]
        topics.append({"native_id":tid,"source_html_id":tid,"source_ref":f"#{tid}","chapter_group_title":str(ch.get("title","")),"display_label":str(t.get("display_label","")),"learning_number":t.get("learning_number"),"title":str(t.get("title","")),"display_order_in_chapter":item["topic_order"],"source_order_in_index":item["topic_order"],"source_content_html_sha256":sha(content),"element_counts":t.get("element_counts",{}),"blocks":[]})
    topic_ids=selected_topic_ids(selected)
    quizzes=convert_quizzes(index,topic_ids)
    # Picture-based (SVG) exercises are excluded from the app together with all visual content.
    # Keep textual data for image-based exercises; convert_practices omits only the SVG payload.
    practices=convert_practices(index,selected)
    labs=convert_labs(index,topic_ids)
    references=convert_internal_references(index,topic_ids)
    contents={str(x["topic"].get("html_id") or x["topic"].get("id")):str(x["topic"].get("content_html","")) for x in selected if "topic" in x}
    for topic in topics:
        tid=topic["native_id"]
        refs={"quiz_ref":sorted((q for q in quizzes if q["topic_html_id"]==tid),key=lambda q:q["ordinal_in_topic"]),
              "lab_ref":sorted((x for x in labs if x["topic_html_id"]==tid),key=lambda x:x["ordinal_in_topic"])}
        blocks,issues=convert_blocks(contents[tid],tid,refs)
        for issue in issues: review.append({"kind":"block","topic_id":tid,**issue})
        for record in (p for p in practices if p["source_topic_html_id"]==tid):
            last=max((x["order"] for x in blocks),default=0)
            blocks.append(make_reference_block(tid,"practice_ref",record,last+1))
        topic["blocks"]=blocks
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
    bundle={"schema_version":SCHEMA_VERSION,"source":{"filename":source_filename,"sha256":source_hash,"bytes":source_bytes},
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
            lost=missing_source_text(str(source_topic.get("content_html","")),topic)
            if lost: errors.append(f"source text lost in {topic.get('native_id')}: {len(lost)} piece(s), first: {lost[0][:60]}")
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
