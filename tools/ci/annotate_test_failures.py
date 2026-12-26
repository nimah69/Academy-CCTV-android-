"""Prints each failed test as a GitHub annotation, readable without downloading report artifacts."""
import pathlib
import sys
import xml.etree.ElementTree as ElementTree

for report in pathlib.Path(sys.argv[1]).rglob("TEST-*.xml"):
    for case in ElementTree.parse(report).getroot().iter("testcase"):
        for failure in list(case.findall("failure")) + list(case.findall("error")):
            detail = (failure.text or failure.get("message") or "")[:1500]
            detail = detail.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
            print(f"::error title={case.get('classname', '').rsplit('.', 1)[-1]}.{case.get('name')}::{detail}")
