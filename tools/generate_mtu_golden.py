#!/usr/bin/env python3
"""Run the *source* JavaScript of lab #t33 (MTU) in Node for boundary inputs and store the results as golden data.

The handler text is cut out of source/index.html itself ("// ═══ Lab 33: MTU ═══" .. next lab marker), so the golden
file reflects the real source behaviour, not our reading of it. Requires node. Output is plain text (tags removed,
<br> -> newline) with the tone taken from the result CSS class (ok/no/warn).
  python3 -I tools/generate_mtu_golden.py --html source/index.html --output app/src/test/resources/mtu-golden.json
"""
import argparse, json, re, subprocess, tempfile, os

CASES = ["1600", "1500", "1499", "1501", "1400", "1492", "9000", "9001", "0", "", "abc", "-5", "1500.5", "1e3", "0.1", "1499.9", "Infinity", "  1200 "]
MTUS = [1500, 1400, 1492, 9000]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--html", required=True)
    ap.add_argument("--output", required=True)
    a = ap.parse_args()
    html = open(a.html, encoding="utf-8").read()
    start = html.index("// ═══ Lab 33: MTU ═══")
    end = html.index("// ═══ Lab 53", start)
    handler = html[start:end]
    js = """
var els = {}; function mk(id){ return els[id] = els[id] || {value:'', className:'', innerHTML:''}; }
var document = { getElementById: function(id){ return mk(id); } };
mk('mt-btn').addEventListener = function(ev, fn){ this.fn = fn; };
%s
var cases = %s, mtus = %s, out = [];
cases.forEach(function(size){ mtus.forEach(function(mtu){
  els['mt-size'].value = size; els['mt-mtu'].value = String(mtu);
  els['mt-res'].className = ''; els['mt-res'].innerHTML = '';
  els['mt-btn'].fn();
  var tone = /\\bok\\b/.test(els['mt-res'].className) ? 'SUCCESS' : 'ERROR';
  var text = els['mt-res'].innerHTML.replace(/<br\\s*\\/?>/g, '\\n').replace(/<[^>]+>/g, '');
  out.push({size: size, mtu: mtu, tone: tone, text: text});
}); });
console.log(JSON.stringify(out));
""" % (handler, json.dumps(CASES), json.dumps(MTUS))
    # the handler registers on the element returned by getElementById('mt-btn'); make that element exist first
    js = js.replace("var cases =", "mk('mt-size'); mk('mt-mtu'); mk('mt-res');\nvar cases =", 1)
    with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False, encoding="utf-8") as f:
        f.write(js)
        path = f.name
    try:
        res = subprocess.run(["node", path], capture_output=True, text=True, check=True)
    finally:
        os.unlink(path)
    data = json.loads(res.stdout)
    json.dump({"source": "index.html Lab 33: MTU handler executed in node", "cases": data}, open(a.output, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(len(data), "golden cases")


if __name__ == "__main__":
    main()
