"""Prints each failed test as a GitHub annotation, readable without downloading report artifacts."""
import pathlib
import sys
import xml.etree.ElementTree as ElementTree

total = failed = 0
for report in pathlib.Path(sys.argv[1]).rglob("TEST-*.xml"):
    for case in ElementTree.parse(report).getroot().iter("testcase"):
        total += 1
        failed += bool(case.findall("failure") or case.findall("error"))
        for failure in list(case.findall("failure")) + list(case.findall("error")):
            lines = (failure.text or failure.get("message") or "").splitlines()
            # The head names the error; app frames and causes further down locate it.
            keep = lines[:8] + [l for l in lines[8:] if "cctvacademy" in l or "Caused by" in l or "Dispatch" in l][:25] + lines[-12:]
            detail = "\n".join(keep)[:5000]
            detail = detail.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
            print(f"::error title={case.get('classname', '').rsplit('.', 1)[-1]}.{case.get('name')}::{detail}")
print(f"::notice title=Test totals::{total} reported, {failed} failed")
