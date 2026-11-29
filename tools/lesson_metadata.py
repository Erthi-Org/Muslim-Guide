"""Build reviewer-facing metadata from the existing stable lesson catalog."""

import json
import xml.etree.ElementTree as ET
from pathlib import Path

ASSETS = Path("app/src/main/assets")


def lesson_metadata(root: Path):
    def read(path):
        return json.loads((root / path).read_text(encoding="utf-8"))

    paths = read(ASSETS / "lesson-paths.json")["modules"]
    activities = read(ASSETS / "learning-activities.json")
    assessments = {item["id"]: item for item in read(ASSETS / "lesson-assessments.json")["entries"]}
    units = read("docs/review/curriculum.json")["units"]
    registry = {entry["path"]: entry for entry in read("docs/CONTENT_REGISTRY.json")["entries"]}
    if list(paths) != [unit["id"] for unit in units]:
        raise ValueError("Lesson metadata and curriculum units differ")
    sources = {
        "activity": ASSETS / "learning-activities.json",
        "reading": ASSETS / "quran/dua-uthmani-1.1.txt",
        "assessment": ASSETS / "lesson-assessments.json",
    }
    reading_label = {
        language: ET.parse(root / "app/src/main/res" / folder / "strings.xml").findtext(
            "./string[@name='quran_reading']"
        )
        for language, folder in (("ar", "values"), ("en", "values-en"))
    }
    result = []
    identifiers = set()
    for unit in units:
        module = unit["id"]
        earlier = set()
        for order, step in enumerate(paths[module], start=1):
            identifier, kind = step["id"], step["type"]
            if identifier in identifiers or not identifier.startswith(f"{module}:"):
                raise ValueError(f"Duplicate or foreign lesson ID: {identifier}")
            prerequisites = step.get("prerequisites", [])
            if len(prerequisites) != len(set(prerequisites)) or not earlier.issuperset(prerequisites):
                raise ValueError(f"Invalid lesson prerequisites: {identifier}")
            if kind == "activity":
                ar_title, ar_description, en_title, en_description = activities[module][int(identifier.split(":")[1])]
                title = {"ar": ar_title, "en": en_title}
                description = {"ar": ar_description, "en": en_description}
                languages = sorted(title)
            elif kind == "reading":
                reference = ", ".join(step["references"])
                title = {language: f"{label} ({reference})" for language, label in reading_label.items()}
                description = unit["introduction"]
                languages = ["ar"]
            else:
                assessment = assessments[identifier]
                title = {language: copy["prompt"] for language, copy in assessment["content"].items()}
                description = unit["introduction"]
                languages = sorted(title)
            provenance = registry[sources[kind].as_posix()]
            record = {
                "id": identifier, "moduleId": module, "order": order, "type": kind,
                "title": title, "description": description, "objectives": [unit["objective"]],
                "levelProposal": unit["levelProposal"], "ageProposal": unit["ageProposal"],
                "contentLanguages": languages, "references": step.get("references", []),
                "prerequisites": prerequisites,
                "completion": {"activity": "mark-complete", "reading": "mark-read", "assessment": "pass"}[kind],
                "resumeKey": identifier, "metadataReview": "draft",
                "source": {key: provenance[key] for key in (
                    "path", "source", "license", "version", "sha256", "review_status", "last_content_change"
                )},
            }
            if any(not value.strip() for named in (title, description, unit["objective"]) for value in named.values()):
                raise ValueError(f"Blank localized lesson metadata: {identifier}")
            if not unit["levelProposal"].strip() or not unit["ageProposal"].strip():
                raise ValueError(f"Missing level or age proposal: {identifier}")
            identifiers.add(identifier)
            earlier.add(identifier)
            result.append(record)
    return {"schema": 1, "lessons": result}
