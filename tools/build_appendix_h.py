#!/usr/bin/env python3
"""Build the native Appendix H interview bank from source/data/interview.json."""
import argparse, gzip, json, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parent))
from source_inputs import SOURCE_HTML_SHA, load_data  # noqa: E402
# Digest of the original INTERVIEW literal, kept as provenance.
SOURCE_ARRAY_SHA = "0f9c89c63b82666e65c1f3222a4f67858b8abfed551d15c6407fde08ef029313"
def main():
 p=argparse.ArgumentParser(); p.add_argument('--output',required=True); a=p.parse_args()
 items=load_data('interview.json')
 if len(items)!=408 or len({x['ch'] for x in items})!=26: raise SystemExit('Unexpected source question/chapter count')
 questions=[{'id':f'interview-{i+1:03d}','order':i+1,'category':x['cat'],'chapter':x['ch'],'topic_id':x['t'],'topic_label':x['tn'],'question':x['q'],'answer':x['a']} for i,x in enumerate(items)]
 data={'native_id':'appendix:apH','source_html_id':'apH','source_ref':'#apH','title':'سؤال‌های مصاحبه با پاسخ‌های کوتاه','source_html_sha256':SOURCE_HTML_SHA,'source_interview_array_sha256':SOURCE_ARRAY_SHA,'count':len(items),'chapter_count':len({x['ch'] for x in items}),'questions':questions}
 payload=json.dumps(data,ensure_ascii=False,separators=(',',':')).encode(); dest=Path(a.output); dest.parent.mkdir(parents=True,exist_ok=True)
 with dest.open('wb') as f:
  with gzip.GzipFile(filename='',mode='wb',fileobj=f,mtime=0,compresslevel=9) as z:z.write(payload)
 print(f"Built {len(items)} interview Q&A across {data['chapter_count']} chapters; {dest.stat().st_size} bytes")
if __name__=='__main__': main()
