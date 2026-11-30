#!/usr/bin/env python3
"""Verify official Maven Central hashes for the upgraded build-tool artifacts."""
import argparse
import csv
import re
from pathlib import Path
from urllib.parse import urlsplit

PIN_FILE = Path(__file__).resolve().parents[1] / "docs/BUILD_TOOLING_PINS.tsv"
SHA256 = re.compile(r"[a-f0-9]{64}")


def published_artifact(row):
    for field in ("artifact", "license-pom"):
        url = urlsplit(row[field])
        if url.scheme != "https" or url.netloc != "repo.maven.apache.org" or not url.path.startswith("/maven2/"):
            raise ValueError(f"Unexpected publisher for {row['coordinate']}")
    group, artifact, version = row["coordinate"].split(":")
    expected_path = f"/maven2/{group.replace('.', '/')}/{artifact}/{version}/{row['filename']}"
    if urlsplit(row["artifact"]).path != expected_path or not row["declared-license"].strip():
        raise ValueError(f"Invalid publisher evidence for {row['coordinate']}")


def indexed(rows):
    result = {}
    for row in rows:
        key = (row["coordinate"], row["filename"])
        if key in result or not SHA256.fullmatch(row["sha256"]):
            raise ValueError(f"Invalid or duplicate tooling digest for {key}")
        result[key] = row["sha256"]
    if not result:
        raise ValueError("Tooling inventory is empty")
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("inventory", type=Path)
    args = parser.parse_args()
    with PIN_FILE.open(encoding="utf-8", newline="") as stream:
        pins = list(csv.DictReader(stream, delimiter="\t"))
    for row in pins:
        published_artifact(row)
    expected = indexed(pins)
    with args.inventory.open(encoding="utf-8", newline="") as stream:
        actual = indexed(csv.DictReader((line for line in stream if not line.startswith("#")), delimiter="\t"))
    mismatches = sorted(key for key, digest in expected.items() if actual.get(key) != digest)
    if mismatches:
        raise ValueError(f"Missing or changed tooling digests: {mismatches}")
    print(f"Verified {len(expected)} upgraded build-tool artifacts against publisher-derived SHA-256 pins")


if __name__ == "__main__":
    main()
