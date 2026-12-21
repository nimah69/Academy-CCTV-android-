#!/usr/bin/env python3
"""Build the source-derived Native Appendix D asset; source files are read-only."""
import argparse, gzip, hashlib, json
from pathlib import Path
from bs4 import BeautifulSoup, NavigableString, Tag
EXPECTED_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
def sha(value): return hashlib.sha256(value.encode("utf-8")).hexdigest()
def clean(tag):
    clone = BeautifulSoup(str(tag), "html.parser")
    for node in clone.find_all(["img", "svg", "script", "style"]): node.decompose()
    for node in clone.find_all(True):
        for attr in list(node.attrs):
            if attr.lower().startswith("on") or attr in {"src", "srcset", "poster"}: node.attrs.pop(attr, None)
            elif attr == "href" and str(node.get(attr, "")).lower().startswith(("http://", "https://")): node.attrs.pop(attr, None)
    return str(clone)
def plain(node): return node.get_text(" ", strip=True)
def build(source_index, index_html, output):
    html_sha = hashlib.sha256(Path(index_html).read_bytes()).hexdigest()
    if html_sha != EXPECTED_HTML_SHA: raise SystemExit(f"index.html SHA-256 mismatch: {html_sha}")
    index = json.loads(Path(source_index).read_text(encoding="utf-8"))
    if index.get("source", {}).get("sha256") != EXPECTED_HTML_SHA: raise SystemExit("source-index.json source SHA mismatch")
    app = next(item for item in index["appendices"] if item["html_id"] == "apD")
    soup = BeautifulSoup(app["content_html"], "html.parser")
    def make(node, path):
        if isinstance(node, NavigableString):
            value = str(node)
            if not value.strip(): return None
            kind, raw, value_text, tag = "text_fragment", value, value, None
        elif isinstance(node, Tag):
            tag, raw, value_text = node, str(node), plain(node)
            classes = list(node.get("class", []))
            if node.name == "button" or "print-btn" in classes or "no-print" in classes: return None
            if node.name in {"img", "svg", "script", "style"}: return None
            if node.name in {"h1", "h2", "h3", "h4", "h5", "h6"}: kind = "heading"
            elif node.name == "p": kind = "paragraph"
            elif node.name == "table": kind = "table"
            elif node.name in {"ul", "ol"}: kind = "list"
            elif node.name == "div" and "form-card" in classes: kind = "container"
            elif node.name == "div" and ({"info", "why"} & set(classes)): kind = "callout"
            else: kind = "html_fragment"
        else: return None
        digest = sha(raw)
        result = {"id": f"block:apD:{sha(path + '|' + digest)[:16]}", "type": kind, "order": int(path.split(".")[-1]),
                  "source_path": path, "source_ref": f"#apD::node[{path}]", "source_html_id": tag.get("id") if tag else None,
                  "raw_sha256": digest, "safe_raw_html": clean(tag) if tag else raw, "text": value_text}
        if tag:
            classes = list(tag.get("class", [])); result["classes"] = classes
            if kind == "heading": result.update(level=int(tag.name[1]), role="section_heading")
            elif kind == "table":
                rows = []
                for tr in tag.find_all("tr"):
                    cells = [{"kind": "header" if cell.name == "th" else "data", "text": plain(cell),
                              "colspan": int(cell.get("colspan", 1)), "rowspan": int(cell.get("rowspan", 1))}
                             for cell in tr.find_all(["th", "td"], recursive=False)]
                    if cells: rows.append(cells)
                result["rows"] = rows
            elif kind == "list": result.update(ordered=tag.name == "ol", items=[plain(li) for li in tag.find_all("li", recursive=False)])
            elif kind == "container": result["kind"] = "form-card"
            if kind in {"container", "callout", "html_fragment"}:
                result["children"] = []
                for ordinal, child in enumerate(tag.children, 1):
                    nested = make(child, f"{path}.{ordinal}")
                    if nested: result["children"].append(nested)
        return result
    blocks = []
    for ordinal, node in enumerate(soup.contents, 1):
        block = make(node, str(ordinal))
        if block: blocks.append(block)
    refs = []
    for anchor in soup.find_all("a", href=True):
        href, label = anchor["href"], plain(anchor)
        if href.startswith("#"): refs.append({"kind":"internal","href":href,"label":label,"target_id":href[1:],"target_exists":False})
        elif href.lower().startswith(("http://","https://")): refs.append({"kind":"external","href":href,"label":label,"target_exists":False})
    data = {"native_id":"appendix:apD","source_html_id":"apD","source_ref":"#apD","display_label":app["display_label"],
            "title":app["title"],"display_order":next(i for i,item in enumerate(index["appendices"],1) if item["html_id"]=="apD"),
            "source_content_html_sha256":sha(app["content_html"]),"source_html_sha256":html_sha,"blocks":blocks,"references":refs}
    target=Path(output); target.parent.mkdir(parents=True,exist_ok=True)
    with target.open("wb") as raw:
        with gzip.GzipFile(filename="",mode="wb",fileobj=raw,mtime=0,compresslevel=9) as stream:
            stream.write(json.dumps(data,ensure_ascii=False,separators=(",",":")).encode("utf-8"))
    print(json.dumps({"output":str(target),"blocks":len(blocks),"content_sha256":data["source_content_html_sha256"]},ensure_ascii=False))
if __name__ == "__main__":
    p=argparse.ArgumentParser(); p.add_argument("--index-html",required=True); p.add_argument("--source-index",required=True); p.add_argument("--output",required=True)
    a=p.parse_args(); build(a.source_index,a.index_html,a.output)
