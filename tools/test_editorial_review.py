"""Use invented placeholders only. A fixture never grants a content approval."""

import copy
import unittest
from pathlib import Path

from editorial_review import TRACKS, validate_history, validate_record
from lesson_metadata import lesson_metadata

DIGEST = "1" * 64


def source():
    return dict(reference="Fixture reference", edition="Fixture edition", author="Fixture author",
                publisher="Fixture publisher", license="Fixture license", url="https://example.invalid/synthetic")


def fixture(status="draft"):
    return dict(
        id="fixture", moduleId="child", lessonId="child:0", title="Synthetic metadata",
        description="Non-religious fixture", ageGroup="unassigned", language="en",
        contentVersion=1, updated="2026-11-29", sha256=DIGEST, difficulty="beginner",
        type="hadith", status=status, objectives=["Exercise editorial validation"], source=source(),
        review={track: {"status": "pending"} for track in TRACKS},
        hadith=dict(text="Non-religious test placeholder", narrator="Fixture narrator",
                    collection="Fixture collection", book="Fixture book", chapter="Fixture chapter",
                    hadithNumber="Fixture reference", sourceEdition="Fixture edition",
                    recordedGrade="Fixture grade", gradingAuthority="Fixture evaluator",
                    gradingSource=source(), translation=dict(language="ar", text="Fixture translation", source=source())),
    )


class EditorialReviewTest(unittest.TestCase):
    def test_independent_tracks_and_digest_required_for_approval(self):
        draft, source_verified, review, approved = map(fixture, (
            "draft", "source-verified", "pending-scholarly-review", "approved"
        ))
        for decision in approved["review"].values():
            decision.update(status="approved", evidenceReference="synthetic-test", reviewedSha256=DIGEST)
        validate_history([draft, source_verified, review, approved])
        stale = copy.deepcopy(approved)
        stale["review"]["linguistic"]["reviewedSha256"] = "2" * 64
        with self.assertRaisesRegex(ValueError, "different bytes"):
            validate_history([draft, source_verified, review, stale])
        changed = copy.deepcopy(approved)
        changed["review"]["rights"]["status"] = "approved-with-changes"
        with self.assertRaisesRegex(ValueError, "missing independent track"):
            validate_history([draft, source_verified, review, changed])
        with self.assertRaisesRegex(ValueError, "Invalid editorial review transition"):
            validate_history([draft, approved])

    def test_hadith_requires_number_grading_attribution_and_translation_source(self):
        for field in ("hadithNumber", "recordedGrade", "gradingAuthority", "sourceEdition"):
            record = fixture()
            del record["hadith"][field]
            with self.subTest(field=field), self.assertRaisesRegex(ValueError, field):
                validate_record(record)
        record = fixture()
        record["hadith"]["translation"]["source"]["license"] = ""
        with self.assertRaisesRegex(ValueError, "license"):
            validate_record(record)
        record["hadith"]["translation"] = {}
        with self.assertRaisesRegex(ValueError, "language"):
            validate_record(record)

    def test_revised_asset_gets_new_version_and_pending_decisions(self):
        draft, revised = fixture(), fixture()
        revised["sha256"] = "3" * 64
        with self.assertRaisesRegex(ValueError, "new content version"):
            validate_history([draft, revised])
        changed_source = fixture()
        changed_source["hadith"]["recordedGrade"] = "Different synthetic grade"
        with self.assertRaisesRegex(ValueError, "new content version"):
            validate_history([draft, changed_source])
        revised["contentVersion"] += 1
        validate_history([draft, revised])
        revised["review"]["scholarly"].update(status="approved", evidenceReference="synthetic",
                                              reviewedSha256=revised["sha256"])
        with self.assertRaisesRegex(ValueError, "restart review"):
            validate_history([draft, revised])

    def test_lesson_metadata_distinguishes_source_language_from_review_copy(self):
        root = Path(__file__).resolve().parents[1]
        rows = lesson_metadata(root)["lessons"]
        self.assertEqual(35, len(rows))
        self.assertEqual(16, sum(len(row["references"]) for row in rows))
        self.assertEqual(22, sum(row["type"] == "activity" for row in rows))
        reading = next(row for row in rows if row["id"] == "prayer:read:2:43")
        self.assertEqual(["2:43"], reading["references"])
        self.assertEqual(["ar"], reading["contentLanguages"])
        self.assertEqual({"ar", "en"}, set(reading["title"]))
        self.assertEqual("draft", reading["metadataReview"])
        self.assertIn("Tanzil", reading["source"]["license"])
