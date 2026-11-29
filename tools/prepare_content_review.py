#!/usr/bin/env python3
"""Assemble the exact checked-out sources and emulator images for human review."""
import argparse
import hashlib
import json
import subprocess
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def write_archive(destination, evidence):
    revision = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip()
    registry = json.loads((ROOT / "docs/CONTENT_REGISTRY.json").read_text())
    files = {
        name: (ROOT / name).read_bytes()
        for name in ("NOTICE.md", "LICENSE", "docs/CONTENT_REGISTRY.json", "docs/CONTENT_POLICY.md",
                     "docs/CONTENT_REVIEW.md", "docs/CONTENT_PACKS.md", "docs/FEATURE_PARITY.md",
                     "docs/HUMAN_ACCEPTANCE.md", "docs/RELEASE_CHECKLIST.md",
                     "docs/DEPENDENCIES.md", "docs/DEBUG_RUNTIME_PINS.tsv",
                     "docs/DEVELOPMENT_LOG.md", "docs/USER_GUIDE.md",
                     "docs/review/README.md", "docs/review/curriculum.json",
                     "docs/review/item-decision.md")
    }
    for entry in registry["entries"]:
        content = (ROOT / entry["path"]).read_bytes()
        if hashlib.sha256(content).hexdigest() != entry["sha256"]:
            raise ValueError(f"Registered content changed: {entry['path']}")
        files[entry["path"]] = content
    for locale in ("values", "values-en", "values-fr", "values-tr", "values-ur", "values-in", "values-de", "values-es"):
        path = f"app/src/main/res/{locale}/strings.xml"
        files[path] = (ROOT / path).read_bytes()
    if evidence is not None:
        for api in (26, 35):
            captures = evidence / f"instrumentation-API-{api}" / "screenshots"
            if (captures / "TESTED_COMMIT").read_text().strip() != revision:
                raise ValueError(f"API {api} screenshots do not match {revision}")
            images = sorted(image for image in captures.glob("*.png") if not image.stem.endswith("-synthetic"))
            if not images:
                raise ValueError(f"API {api} screenshots are missing")
            for image in images:
                files[f"screenshots/API-{api}/{image.name}"] = image.read_bytes()
    files["REVIEW_STATUS.txt"] = (
        f"Tested repository revision: {revision}\n"
        f"Emulator evidence included: {'yes' if evidence else 'no'}\n"
        "Scholarly, linguistic, rights and physical-device acceptance: pending\n"
        "Use docs/CONTENT_REVIEW.md and docs/CONTENT_REGISTRY.json to start review.\n"
    ).encode()
    files["SHA256SUMS"] = "".join(
        f"{hashlib.sha256(content).hexdigest()}  {name}\n"
        for name, content in sorted(files.items())
    ).encode()
    destination.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(destination, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name, content in sorted(files.items()):
            entry = zipfile.ZipInfo(name)
            archive.writestr(entry, content, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--evidence", type=Path, help="downloaded emulator artifacts")
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    write_archive(args.output, args.evidence)


if __name__ == "__main__":
    main()
