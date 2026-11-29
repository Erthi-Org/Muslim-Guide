import csv
import hashlib
import io
import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile

from prepare_content_review import ROOT, write_archive


class ContentReviewTest(unittest.TestCase):
    def test_source_archives_include_matching_digests_and_eight_locale_table(self):
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory)
            write_archive(output / "content-review.zip", None, output)
            locales = ("ar", "en", "fr", "tr", "ur", "id", "de", "es")
            units = json.loads((ROOT / "docs/review/curriculum.json").read_text())["units"]
            self.assertEqual(len(units), 11)
            self.assertEqual({path.name for path in output.glob("*.zip")}, {
                "content-review.zip", "linguistic-review.zip", "rights-review.zip",
                "accessibility-and-child-review.zip",
            } | {f"language-{locale}.zip" for locale in locales} | {f"unit-{unit['id']}.zip" for unit in units})
            for path in output.glob("*.zip"):
                with self.subTest(path=path.name), ZipFile(path) as archive:
                    entries = {
                        name: checksum for checksum, name in (
                            row.split("  ", 1)
                            for row in archive.read("SHA256SUMS").decode().splitlines()
                        )
                    }
                    self.assertEqual(set(entries), set(archive.namelist()) - {"SHA256SUMS"})
                    for name, checksum in entries.items():
                        self.assertEqual(hashlib.sha256(archive.read(name)).hexdigest(), checksum)
                    self.assertIn(b"Emulator evidence included: no", archive.read("REVIEW_STATUS.txt"))
            with ZipFile(output / "linguistic-review.zip") as archive:
                table = io.StringIO(archive.read("docs/review/interface-strings.tsv").decode())
                header = next(csv.reader(table, delimiter="\t"))
                self.assertEqual(header, ["key", "ar", "en", "fr", "tr", "ur", "id", "de", "es", "review note"])
            for locale in locales:
                with self.subTest(locale=locale), ZipFile(output / f"language-{locale}.zip") as archive:
                    qualifier = {"ar": "values", "id": "values-in"}.get(locale, f"values-{locale}")
                    resources = {name for name in archive.namelist() if name.endswith(".xml")}
                    self.assertEqual(resources, {
                        f"app/src/main/res/{qualifier}/strings.xml", f"app/src/main/res/{qualifier}/plurals.xml"
                    })
                    self.assertEqual(archive.read("LOCALE.txt").decode(), f"Interface locale: {locale}\nAcceptance: pending\n")
            for unit in units:
                with self.subTest(unit=unit["id"]), ZipFile(output / f"unit-{unit['id']}.zip") as archive:
                    record = json.loads(archive.read("docs/review/unit.json"))
                    self.assertEqual(record["unit"], unit)
                    self.assertEqual([step["id"] for step in record["lessons"]], unit["existingLessonSteps"])
                    for step in record["lessons"]:
                        source = step["source"]
                        self.assertEqual(hashlib.sha256(archive.read(source["path"])).hexdigest(), source["sha256"])

    def test_evidence_requires_matching_revisions_and_excludes_synthetic_captures(self):
        with tempfile.TemporaryDirectory() as directory:
            evidence = Path(directory)
            revision = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT).strip()
            for api in (26, 35):
                screenshots = evidence / f"instrumentation-API-{api}" / "screenshots"
                screenshots.mkdir(parents=True)
                (screenshots / "TESTED_COMMIT").write_bytes(revision)
                (screenshots / "source.png").write_bytes(b"test-only capture fixture")
                (screenshots / "source.tsv").write_text(f"{api}\tar\t320\t600\t2.0\tdark\t320\t640\tsource\n")
                (screenshots / "assessment-synthetic.png").write_bytes(b"synthetic fixture")
                (screenshots / "assessment-synthetic.tsv").write_text(
                    f"{api}\ten\t320\t600\t1.0\tfixture-light\t320\t640\tassessment-synthetic\n")

            destination = evidence / "content-review.zip"
            tracks = evidence / "tracks"
            write_archive(destination, evidence, tracks)
            with ZipFile(destination) as archive:
                self.assertEqual(archive.read("docs/V1_RELEASE_SCOPE.md"),
                                 (ROOT / "docs/V1_RELEASE_SCOPE.md").read_bytes())
                images = {name for name in archive.namelist() if name.endswith(".png")}
                self.assertEqual(images, {"screenshots/API-26/source.png", "screenshots/API-35/source.png"})
                metadata = {name for name in archive.namelist() if name.startswith("screenshots/") and name.endswith(".tsv")}
                self.assertEqual(metadata, {"screenshots/API-26/source.tsv", "screenshots/API-35/source.tsv"})
            self.assertEqual(len(list(tracks.glob("unit-*.zip"))), 11)
            (evidence / "instrumentation-API-35" / "screenshots" / "TESTED_COMMIT").write_text("other revision")
            with self.assertRaisesRegex(ValueError, "API 35 screenshots do not match"):
                write_archive(destination, evidence)
