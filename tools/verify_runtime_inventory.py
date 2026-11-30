#!/usr/bin/env python3
"""Check the resolved Debug runtime against independently downloaded artifacts."""
import argparse
import csv
import json
import re
from pathlib import Path
from urllib.parse import urlsplit

PIN_FILE = Path(__file__).resolve().parents[1] / "docs/DEBUG_RUNTIME_PINS.tsv"
OFFICIAL_PUBLISHERS = {"dl.google.com", "repo.maven.apache.org"}
SHA256 = re.compile(r"[a-f0-9]{64}")


def verify_inventory(pins, inventory):
    expected = {}
    for row in pins:
        purl, digest = row["purl"], row["sha256"]
        if purl in expected or not purl.startswith("pkg:maven/") or not SHA256.fullmatch(digest):
            raise ValueError(f"Invalid or duplicate dependency pin {purl}")
        if row["spdx"] != "Apache-2.0":
            raise ValueError(f"License approval required for {purl}")
        for field in ("artifact", "license-pom"):
            source = urlsplit(row[field])
            if source.scheme != "https" or source.netloc not in OFFICIAL_PUBLISHERS:
                raise ValueError(f"Unrecognized publisher for {purl}")
        expected[purl] = digest
    if not expected:
        raise ValueError("The Debug dependency pin set is empty")

    actual = {}
    for component in inventory["components"]:
        purl = component["purl"]
        hashes = [entry["content"] for entry in component["hashes"] if entry["alg"] == "SHA-256"]
        if purl in actual or len(hashes) != 1:
            raise ValueError(f"Invalid or duplicate resolved dependency {purl}")
        actual[purl] = hashes[0]
    if actual.keys() != expected.keys():
        raise ValueError(
            f"Runtime inventory differs; unpinned={sorted(actual.keys() - expected.keys())}; "
            f"missing={sorted(expected.keys() - actual.keys())}"
        )
    mismatches = sorted(purl for purl in expected if expected[purl] != actual[purl])
    if mismatches:
        raise ValueError(f"Runtime artifact SHA-256 mismatch: {mismatches}")
    return len(expected)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inventory", type=Path)
    args = parser.parse_args()
    with PIN_FILE.open(encoding="utf-8", newline="") as file:
        pins = csv.DictReader(file, delimiter="\t")
        count = verify_inventory(pins, json.loads(args.inventory.read_text(encoding="utf-8")))
    print(f"Verified {count} Debug runtime artifacts against publisher-derived SHA-256 pins")


if __name__ == "__main__":
    main()
