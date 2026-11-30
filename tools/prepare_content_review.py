#!/usr/bin/env python3
"""Assemble the exact checked-out sources and emulator images for human review."""
import argparse
import csv
import hashlib
import io
import json
import subprocess
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path
from lesson_metadata import lesson_metadata

ROOT = Path(__file__).resolve().parents[1]


def translation_table(resources):
    table = io.StringIO(newline="")
    writer = csv.writer(table, delimiter="\t", lineterminator="\n")
    writer.writerow(("key", *resources, "review note"))
    for key in resources["ar"]:
        writer.writerow((key, *(strings[key] for strings in resources.values()), ""))
    return table.getvalue().encode()


def write_archive(destination, evidence, tracks_dir=None):
    revision = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip()
    registry = json.loads((ROOT / "docs/CONTENT_REGISTRY.json").read_text())
    files = {
        name: (ROOT / name).read_bytes()
        for name in ("README.md", "CONTRIBUTING.md", "NOTICE.md", "LICENSE",
                     "docs/ARCHITECTURE.md", "docs/TEST_PLAN.md", "docs/PROJECT_CHARTER.md",
                     "docs/SECURITY.md", "docs/DEVELOPER_GUIDE.md",
                     "docs/CONTENT_REGISTRY.json", "docs/CONTENT_POLICY.md",
                     "docs/CONTENT_REVIEW.md", "docs/CONTENT_PACKS.md", "docs/FEATURE_PARITY.md",
                     "docs/HUMAN_ACCEPTANCE.md", "docs/RELEASE_CHECKLIST.md",
                     "docs/DEPENDENCIES.md", "docs/THIRD_PARTY_NOTICES.md", "docs/DEBUG_RUNTIME_PINS.tsv",
                     "docs/BUILD_TOOLING_PINS.tsv", "docs/BUILD_TOOLING_ADVISORIES.tsv",
                     "docs/DEVELOPMENT_LOG.md", "docs/USER_GUIDE.md",
                     "docs/review/README.md", "docs/review/curriculum.json",
                     "docs/review/item-decision.md", "docs/review/item.schema.json",
                     "docs/review/linguistic-track.md", "docs/review/rights-track.md",
                     "docs/review/acceptance-track.md", "docs/review/scope-proposals.md",
                     "docs/review/owner-acceptance.md", "docs/review/device-performance.md",
                     "docs/RELEASE_GATES.md", "docs/V1_RELEASE_SCOPE.md",
                     "docs/ACCESSIBILITY.md", "docs/WORK_PROFILE.md", "PRIVACY.md",
                     "app/src/main/res/drawable-nodpi/guide_reference.jpg",
                     "app/src/main/res/drawable/ic_erthi.xml")
    }
    for entry in registry["entries"]:
        content = (ROOT / entry["path"]).read_bytes()
        if hashlib.sha256(content).hexdigest() != entry["sha256"]:
            raise ValueError(f"Registered content changed: {entry['path']}")
        files[entry["path"]] = content
    metadata = lesson_metadata(ROOT)
    files["docs/review/lesson-metadata.json"] = encode_json(metadata)
    resources = {}
    resource_paths = {}
    for locale in ("ar", "en", "fr", "tr", "ur", "id", "de", "es"):
        qualifier = {"ar": "values", "id": "values-in"}.get(locale, f"values-{locale}")
        path = f"app/src/main/res/{qualifier}/strings.xml"
        files[path] = (ROOT / path).read_bytes()
        plural_path = f"app/src/main/res/{qualifier}/plurals.xml"
        files[plural_path] = (ROOT / plural_path).read_bytes()
        resource_paths[locale] = {path, plural_path}
        resources[locale] = {
            element.attrib["name"]: "".join(element.itertext())
            for element in ET.fromstring(files[path]).findall("string")
        }
    files["docs/review/interface-strings.tsv"] = translation_table(resources)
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
                capture_metadata = image.with_suffix(".tsv")
                if not capture_metadata.exists():
                    raise ValueError(f"Missing capture metadata for API {api}: {image.name}")
                row = capture_metadata.read_text().strip().split("\t")
                if len(row) != 9 or row[0] != str(api) or row[-1] != image.stem:
                    raise ValueError(f"Invalid capture metadata for API {api}: {image.name}")
                files[f"screenshots/API-{api}/{capture_metadata.name}"] = capture_metadata.read_bytes()
    files["REVIEW_STATUS.txt"] = (
        f"Tested repository revision: {revision}\n"
        f"Emulator evidence included: {'yes' if evidence else 'no'}\n"
        "Scholarly, linguistic, rights and physical-device acceptance: pending\n"
        "Use the included review worksheet and decision form to start review.\n"
    ).encode()
    write_zip(destination, files)
    if tracks_dir is None:
        return

    common = {"REVIEW_STATUS.txt", "docs/review/item-decision.md"}
    tracks = {
        "linguistic-review": {
            "docs/review/linguistic-track.md", "docs/review/interface-strings.tsv",
            "app/src/main/assets/learning-activities.json",
            *(path for path in files if path.endswith(("/strings.xml", "/plurals.xml"))),
        },
        "rights-review": {
            "docs/review/rights-track.md", "docs/CONTENT_REGISTRY.json", "NOTICE.md", "LICENSE",
            "docs/DEPENDENCIES.md", "docs/THIRD_PARTY_NOTICES.md", "docs/DEBUG_RUNTIME_PINS.tsv",
            *(entry["path"] for entry in registry["entries"]),
            *(path for path in files if path.startswith("app/src/main/res/drawable")),
        },
        "accessibility-and-child-review": {
            "docs/review/lesson-metadata.json",
            "docs/review/acceptance-track.md", "docs/ACCESSIBILITY.md", "PRIVACY.md",
            "docs/HUMAN_ACCEPTANCE.md", "docs/USER_GUIDE.md", "docs/review/curriculum.json",
            *(path for path in files if path.startswith("screenshots/")),
        },
    }
    for name, paths in tracks.items():
        write_zip(tracks_dir / f"{name}.zip", {path: files[path] for path in common | paths})
    for locale, paths in resource_paths.items():
        locale_paths = common | paths | {"docs/review/linguistic-track.md"}
        locale_archive = {path: files[path] for path in locale_paths}
        locale_archive["LOCALE.txt"] = f"Interface locale: {locale}\nAcceptance: pending\n".encode()
        write_zip(tracks_dir / f"language-{locale}.zip", locale_archive)
    curriculum = json.loads(files["docs/review/curriculum.json"])
    for unit in curriculum["units"]:
        module = unit["id"]
        steps = [record for record in metadata["lessons"] if record["moduleId"] == module]
        source_paths = {record["source"]["path"] for record in steps}
        unit_paths = common | source_paths | {"docs/CONTENT_REGISTRY.json", "docs/CONTENT_POLICY.md", "NOTICE.md"}
        unit_paths.update(name for name in files if name.startswith("screenshots/") and
                          Path(name).stem == f"unit-{module}-tablet")
        unit_archive = {path: files[path] for path in unit_paths}
        unit_archive["docs/review/unit.json"] = encode_json({"unit": unit, "lessons": steps})
        write_zip(tracks_dir / f"unit-{module}.zip", unit_archive)


def encode_json(value):
    return (json.dumps(value, ensure_ascii=False, indent=2) + "\n").encode()


def write_zip(destination, files):
    checksums = "".join(
        f"{hashlib.sha256(content).hexdigest()}  {name}\n"
        for name, content in sorted(files.items())
    ).encode()
    destination.parent.mkdir(parents=True, exist_ok=True)
    archive_files = {**files, "SHA256SUMS": checksums}
    with zipfile.ZipFile(destination, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name, content in sorted(archive_files.items()):
            entry = zipfile.ZipInfo(name)
            archive.writestr(entry, content, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--evidence", type=Path, help="downloaded emulator artifacts")
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--tracks-dir", type=Path, help="directory for independent review archives")
    args = parser.parse_args()
    write_archive(args.output, args.evidence, args.tracks_dir)


if __name__ == "__main__":
    main()
