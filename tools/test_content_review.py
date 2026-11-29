import csv
import hashlib
import io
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
            self.assertEqual({path.name for path in output.glob("*.zip")}, {
                "content-review.zip", "linguistic-review.zip", "rights-review.zip",
                "accessibility-and-child-review.zip",
            })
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

    def test_evidence_requires_matching_revisions_and_excludes_synthetic_captures(self):
        with tempfile.TemporaryDirectory() as directory:
            evidence = Path(directory)
            revision = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT).strip()
            for api in (26, 35):
                screenshots = evidence / f"instrumentation-API-{api}" / "screenshots"
                screenshots.mkdir(parents=True)
                (screenshots / "TESTED_COMMIT").write_bytes(revision)
                (screenshots / "source.png").write_bytes(b"test-only capture fixture")
                (screenshots / "assessment-synthetic.png").write_bytes(b"synthetic fixture")

            destination = evidence / "content-review.zip"
            write_archive(destination, evidence)
            with ZipFile(destination) as archive:
                images = {name for name in archive.namelist() if name.endswith(".png")}
                self.assertEqual(images, {"screenshots/API-26/source.png", "screenshots/API-35/source.png"})
            (evidence / "instrumentation-API-35" / "screenshots" / "TESTED_COMMIT").write_text("other revision")
            with self.assertRaisesRegex(ValueError, "API 35 screenshots do not match"):
                write_archive(destination, evidence)
