#!/usr/bin/env python3
"""Validate the source-derived Native Appendix I asset."""
import argparse, gzip, hashlib, json, re, sys
SOURCE_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
CONTENT_SHA = "9be6b7c49688c7710c652af792b41c25c0af51e4f45227d63a547aa648e3d83f"
def walk(items):
    for item in items:
        yield item
        yield from walk(item.get("children") or [])
def main():
    p=argparse.ArgumentParser(); p.add_argument("--asset", required=True); a=p.parse_args()
    try:
        with gzip.open(a.asset,"rt",encoding="utf-8") as f: data=json.load(f)
    except Exception as e:
        print(f"Appendix I validation FAILED: {e}"); return 1
    errors=[]; blocks=list(walk(data.get("blocks",[])))
    if (data.get("native_id"),data.get("source_html_id"),data.get("source_ref")) != ("appendix:apI","apI","#apI"): errors.append("identity mismatch")
    if data.get("source_html_sha256") != SOURCE_SHA: errors.append("source HTML SHA mismatch")
    if data.get("source_content_html_sha256") != CONTENT_SHA: errors.append("source content SHA mismatch")
    headings=[b for b in blocks if b.get("type")=="heading"]
    if [b.get("text") for b in headings if b.get("level")==3] != ["الف) ساختار هر پاسخ: سه قدم","ب) ۱۲ جملهٔ آمادهٔ مصاحبه","ج) الگوی ۹مرحله‌ای عیب‌یابی"]: errors.append("three section headings/order mismatch")
    tables=[b for b in blocks if b.get("type")=="table"]
    shapes=[(len(t.get("rows",[])),[len(r) for r in t.get("rows",[])]) for t in tables]
    if shapes != [(10,[3]*10)]: errors.append(f"table shape mismatch: {shapes}")
    examples=[b for b in blocks if b.get("type")=="example" and re.match(r"^\d+\s*[·.]|^[۰-۹]+\s*[·.]?",b.get("label",""))]
    if len(examples)!=12: errors.append(f"interview answer cards {len(examples)} != 12")
    refs=data.get("references",[])
    if [(r.get("kind"),r.get("target_id")) for r in refs] != [("internal","t294"),("internal","apH")]: errors.append("internal reference targets/order mismatch")
    if any(re.search(r"<script\b|\son[a-z]+\s*=",b.get("safe_raw_html",""),re.I) for b in blocks): errors.append("executable markup found")
    if errors:
        print("Appendix I validation FAILED:\n - "+"\n - ".join(errors)); return 1
    print(f"Appendix I OK: {len(blocks)} blocks, 12 interview cards, 9-step table, 2 internal references"); return 0
if __name__=="__main__": sys.exit(main())
