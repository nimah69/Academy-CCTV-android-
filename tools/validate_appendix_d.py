#!/usr/bin/env python3
"""Validate Appendix D asset identity, source structure, tables, links and safe packaging."""
import argparse,gzip,hashlib,json,re,sys
SOURCE_SHA="bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
CONTENT_SHA="870cba365bb1205d47160454f78e7065c39a42980ed5d19910d53371693e0880"
SHAPES=[(13,26),(6,12),(9,27),(7,21),(10,30),(9,27)]
def walk(blocks):
    for block in blocks:
        yield block
        yield from walk(block.get("children") or [])
def main():
    p=argparse.ArgumentParser();p.add_argument("--asset",required=True);a=p.parse_args()
    try:
        with gzip.open(a.asset,"rt",encoding="utf-8") as f:data=json.load(f)
    except Exception as exc:print(f"Appendix D validation FAILED: {exc}");return 1
    errors=[];blocks=list(walk(data.get("blocks",[])))
    if (data.get("native_id"),data.get("source_html_id"),data.get("source_ref"))!=("appendix:apD","apD","#apD"):errors.append("identity mismatch")
    if data.get("source_html_sha256")!=SOURCE_SHA:errors.append("source HTML SHA mismatch")
    if data.get("source_content_html_sha256")!=CONTENT_SHA:errors.append("source content_html SHA mismatch")
    cards=[b for b in blocks if b.get("type")=="container" and b.get("kind")=="form-card"]
    tables=[b for b in blocks if b.get("type")=="table"]
    shapes=[(len(t.get("rows",[])),sum(len(r) for r in t.get("rows",[]))) for t in tables]
    if len(cards)!=8:errors.append(f"form cards {len(cards)} != 8")
    if shapes!=SHAPES:errors.append(f"table shapes {shapes} != {SHAPES}")
    refs=data.get("references",[])
    if len(refs)!=2 or any(r.get("kind")!="external" for r in refs):errors.append("expected exactly two external references")
    if any(not b.get("id") or not b.get("source_ref") for b in blocks):errors.append("block identity missing")
    if any(re.search(r"<script\\b|\\son[a-z]+\\s*=",b.get("safe_raw_html",""),re.I) for b in blocks):errors.append("executable source markup found")
    if any("http://" in b.get("safe_raw_html","") or "https://" in b.get("safe_raw_html","") for b in blocks):errors.append("external URL embedded in block HTML")
    if errors:print("Appendix D validation FAILED:\\n - "+"\\n - ".join(errors));return 1
    print(f"Appendix D OK: {len(cards)} cards, {len(tables)} tables, shapes={shapes}, 2 external references");return 0
if __name__=="__main__":sys.exit(main())
