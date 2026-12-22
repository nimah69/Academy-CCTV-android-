#!/usr/bin/env python3
"""Validate the source-derived Native Appendix E asset."""
import argparse, gzip, json, sys
from collections import Counter

SOURCE_SHA = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"
CATEGORIES = {"s": 10, "c": 21, "p": 12, "n": 22, "i": 14, "r": 15, "z": 10, "k": 8, "a": 11, "e": 11, "h": 7}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--asset", required=True)
    args = parser.parse_args()
    try:
        with gzip.open(args.asset, "rt", encoding="utf-8") as stream:
            data = json.load(stream)
    except Exception as error:
        print(f"Appendix E validation FAILED: {error}")
        return 1

    cards = data.get("challenges", [])
    checks = {
        "source HTML SHA": data.get("source_html_sha256") == SOURCE_SHA,
        "card ids/order": [(c.get("id"), c.get("order")) for c in cards] == [(f"ch{i}", i) for i in range(1, 142)],
        "card text": all(c.get("title") and c.get("cause") and c.get("tip") and c.get("steps") for c in cards),
        "step count": sum(len(c.get("steps", [])) for c in cards) == 439,
        "technology counts": Counter(c.get("technology") for c in cards) == {"all": 60, "an": 40, "ip": 41},
        "category counts": Counter(c.get("category") for c in cards) == CATEGORIES,
        "category filters": [f.get("key") for f in data.get("categories", [])] == list(CATEGORIES),
        "references": [r.get("href") for r in data.get("references", [])] == ["#t349", "#t351", "#t350"],
        "common mistakes": len(data.get("common_mistakes", [])) == 6,
    }
    errors = [name for name, ok in checks.items() if not ok]
    if errors:
        print("Appendix E validation FAILED:\n - " + "\n - ".join(errors))
        return 1
    print("Appendix E OK: 141 challenges, 439 steps, 3 references")
    return 0


if __name__ == "__main__":
    sys.exit(main())
