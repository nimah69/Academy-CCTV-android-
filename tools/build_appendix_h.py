#!/usr/bin/env python3
"""Build the native Appendix H interview bank from the source INTERVIEW data literal only."""
import argparse, gzip, hashlib, json, re
from pathlib import Path
import json5
EXPECTED_HTML_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
EXPECTED_ARRAY_SHA = "0f9c89c63b82666e65c1f3222a4f67858b8abfed551d15c6407fde08ef029313"
def main():
 p=argparse.ArgumentParser(); p.add_argument('--index-html',required=True); p.add_argument('--output',required=True); a=p.parse_args()
 raw_html=Path(a.index_html).read_bytes(); html_sha=hashlib.sha256(raw_html).hexdigest()
 if html_sha != EXPECTED_HTML_SHA: raise SystemExit(f'index.html SHA mismatch: {html_sha}')
 html=raw_html.decode('utf-8'); m=re.search(r'var INTERVIEW\s*=\s*\[(.*?)\n\];\s*\n\n// ═══ رندر سوالات',html,re.S)
 if not m: raise SystemExit('INTERVIEW source array not found')
 raw=m.group(1); array_sha=hashlib.sha256(raw.encode()).hexdigest()
 if array_sha != EXPECTED_ARRAY_SHA: raise SystemExit(f'INTERVIEW array SHA mismatch: {array_sha}')
 items=json5.loads('['+raw+']')
 if len(items)!=408 or len({x['ch'] for x in items})!=26: raise SystemExit('Unexpected source question/chapter count')
 questions=[{'id':f'interview-{i+1:03d}','order':i+1,'category':x['cat'],'chapter':x['ch'],'topic_id':x['t'],'topic_label':x['tn'],'question':x['q'],'answer':x['a']} for i,x in enumerate(items)]
 data={'native_id':'appendix:apH','source_html_id':'apH','source_ref':'#apH','title':'سؤال‌های مصاحبه با پاسخ‌های کوتاه','source_html_sha256':html_sha,'source_interview_array_sha256':array_sha,'count':len(items),'chapter_count':len({x['ch'] for x in items}),'questions':questions}
 payload=json.dumps(data,ensure_ascii=False,separators=(',',':')).encode(); dest=Path(a.output); dest.parent.mkdir(parents=True,exist_ok=True)
 with dest.open('wb') as f:
  with gzip.GzipFile(filename='',mode='wb',fileobj=f,mtime=0,compresslevel=9) as z:z.write(payload)
 print(f"Built {len(items)} interview Q&A across {data['chapter_count']} chapters; {dest.stat().st_size} bytes")
if __name__=='__main__': main()
