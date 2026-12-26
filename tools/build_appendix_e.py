#!/usr/bin/env python3
"""Build the Native Appendix E asset from the authoritative index.html.

Usage: python tools/build_appendix_e.py index.html app/src/main/assets/appendix-e-native.json.gz
Requires: beautifulsoup4
"""
import gzip, hashlib, json, sys
from bs4 import BeautifulSoup

SOURCE_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
raw = open(sys.argv[1], "rb").read()
if hashlib.sha256(raw).hexdigest() != SOURCE_SHA:
    sys.exit("source HTML SHA mismatch")
s = BeautifulSoup(raw, "html.parser").find(id="apE")
t=lambda e:e.get_text().strip()
info=s.select('div.info')
chips=s.select('button.chb')
cards=[{"id":d['id'],"order":i+1,"title":t(d.summary).replace(d.summary.em.get_text(),'').strip(),"technology":d['data-t'],"category":d['data-c'],
 "cause":t(d.find('p',recursive=False)),"steps":[t(l) for l in d.select('.stp li')],"tip":t(d.select_one('p.tip'))} for i,d in enumerate(s.select('details.ch'))]
j={"schema_version":1,"source_html_id":"apE","source_html_sha256":"bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039","title":t(s.h2),"introduction":t(info[0]),
"technology_filters":[{"key":b['data-t'],"label":t(b)} for b in chips if b.get('data-t')],"categories":[{"key":b['data-c'],"label":t(b)} for b in chips if b.get('data-c') not in (None,'all')],"challenges":cards,
"references":[{"href":a['href'],"label":t(a)} for a in s.select('a[href^="#"]')],
"calculator":{"current_a":0.5,"length_m":50,"section_mm2":0.5,"supply_v":12,"resistivity":0.0175},"common_mistakes":[t(l) for l in info[2].select('li')]}
b=json.dumps(j,ensure_ascii=False,separators=(',',':')).encode()
open(sys.argv[2],'wb').write(gzip.compress(b,9,mtime=0))
