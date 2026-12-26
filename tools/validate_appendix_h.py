import gzip,json,hashlib,sys
p=sys.argv[1]
with gzip.open(p,'rt',encoding='utf-8') as f:d=json.load(f)
q=d['questions']; errors=[]
def check(ok,msg):
 if not ok: errors.append(msg)
check(d.get('native_id')=='appendix:apH','identity')
check(d.get('source_html_id')=='apH','source id')
check(d.get('source_html_sha256')=='bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039','source html hash')
check(d.get('source_interview_array_sha256')=='0f9c89c63b82666e65c1f3222a4f67858b8abfed551d15c6407fde08ef029313','INTERVIEW array hash')
check(len(q)==408,'question count')
check(d.get('count')==408,'declared count')
check(len({x['chapter'] for x in q})==26,'chapter count')
check(d.get('chapter_count')==26,'declared chapter count')
check(len({x['topic_id'] for x in q})==375,'unique topic ids')
check([x['order'] for x in q]==list(range(1,409)),'source order')
check(len({x['id'] for x in q})==408,'stable question ids')
check(all(all(str(x.get(k,'')).strip() for k in ('category','chapter','topic_id','topic_label','question','answer')) for x in q),'empty required fields')
if errors:
 print('Appendix H validation FAILED:',*errors,sep='\n - ');sys.exit(1)
print('Appendix H validation OK: 408 Q&A, 26 chapters, 375 topic ids, source order and hashes verified')
