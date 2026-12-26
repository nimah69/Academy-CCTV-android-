#!/usr/bin/env python3
"""Build the Native Appendix E asset from the audited source-index.json.

Usage: python tools/build_appendix_e.py source/source-index.json app/src/main/assets/appendix-e-native.json.gz
Requires: beautifulsoup4
"""
import gzip, json, sys
from pathlib import Path
from bs4 import BeautifulSoup
sys.path.insert(0, str(Path(__file__).resolve().parent))
from source_inputs import SOURCE_HTML_SHA, load_index  # noqa: E402

index = load_index(sys.argv[1])
s = BeautifulSoup(next(a for a in index["appendices"] if a["html_id"] == "apE")["content_html"], "html.parser")
t=lambda e:e.get_text().strip()
info=s.select('div.info')
chips=s.select('button.chb')
cards=[{"id":d['id'],"order":i+1,"title":t(d.summary).replace(d.summary.em.get_text(),'').strip(),"technology":d['data-t'],"category":d['data-c'],
 "cause":t(d.find('p',recursive=False)),"steps":[t(l) for l in d.select('.stp li')],"tip":t(d.select_one('p.tip'))} for i,d in enumerate(s.select('details.ch'))]
j={"schema_version":1,"source_html_id":"apE","source_html_sha256":SOURCE_HTML_SHA,"title":t(s.h2),"introduction":t(info[0]),
"technology_filters":[{"key":b['data-t'],"label":t(b)} for b in chips if b.get('data-t')],"categories":[{"key":b['data-c'],"label":t(b)} for b in chips if b.get('data-c') not in (None,'all')],"challenges":cards,
"references":[{"href":a['href'],"label":t(a)} for a in s.select('a[href^="#"]')],
"calculator":{"current_a":0.5,"length_m":50,"section_mm2":0.5,"supply_v":12,"resistivity":0.0175},"common_mistakes":[t(l) for l in info[2].select('li')]}
b=json.dumps(j,ensure_ascii=False,separators=(',',':')).encode()
open(sys.argv[2],'wb').write(gzip.compress(b,9,mtime=0))
