"""Validate private editorial records and transitions. Decisions stay outside the app."""

import argparse
import json
import re
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCHEMA = json.loads((ROOT / "docs/review/item.schema.json").read_text(encoding="utf-8"))
TRACKS = tuple(SCHEMA["properties"]["review"]["required"])
STATES = tuple(SCHEMA["properties"]["status"]["enum"])
REVIEW_STATES = frozenset(state for state in STATES if state.startswith("pending-"))
TRANSITIONS = {
    "draft": {"source-verified", "rejected", "archived"},
    "source-verified": REVIEW_STATES | {"rejected", "archived"},
    **{state: REVIEW_STATES | {"approved", "rejected", "archived"} for state in REVIEW_STATES},
    "approved": {"archived"},
    "rejected": {"archived"},
    "archived": set(),
}


def require_text(record, fields):
    for field in fields:
        if not isinstance(value := record.get(field), str) or not value.strip():
            raise ValueError(f"Missing editorial field: {field}")


def validate_source(source):
    require_text(source, SCHEMA["$defs"]["source"]["required"])
    if not re.fullmatch(r"https://[^\s/]+(?:/\S*)?", source["url"]):
        raise ValueError("Editorial source must identify an HTTPS reference")


def validate_record(record):
    require_text(record, ("id", "moduleId", "lessonId", "title", "description", "ageGroup", "language"))
    if not re.fullmatch(r"[a-z0-9][a-z0-9:-]*", record["id"]):
        raise ValueError("Invalid editorial item ID")
    if record["moduleId"] not in SCHEMA["properties"]["moduleId"]["enum"]:
        raise ValueError("Unknown module")
    if not re.fullmatch(SCHEMA["$defs"]["language"]["pattern"], record["language"]):
        raise ValueError("Invalid source language")
    for field in ("type", "difficulty", "status"):
        if record[field] not in SCHEMA["properties"][field]["enum"]:
            raise ValueError(f"Unknown editorial {field}")
    if not isinstance(goals := record.get("objectives"), list) or not goals or any(
        not isinstance(goal, str) or not goal.strip() for goal in goals
    ):
        raise ValueError("Editorial objectives are required")
    if type(record.get("contentVersion")) is not int or record["contentVersion"] < 1:
        raise ValueError("Invalid editorial content version")
    if date.fromisoformat(record["updated"]).isoformat() != record["updated"]:
        raise ValueError("Invalid editorial update date")
    digest = record.get("sha256", "")
    if not re.fullmatch(r"[0-9a-f]{64}", digest):
        raise ValueError("Invalid editorial asset digest")
    validate_source(record["source"])
    if record["type"] == "hadith":
        data = record["hadith"]
        required = set(SCHEMA["properties"]["hadith"]["required"]) - {"gradingSource"}
        require_text(data, sorted(required))
        validate_source(data["gradingSource"])
        if "translation" in data:
            translation = data["translation"]
            require_text(translation, ("language", "text"))
            if not re.fullmatch(SCHEMA["$defs"]["language"]["pattern"], translation["language"]):
                raise ValueError("Invalid translation language")
            validate_source(translation["source"])
    elif "hadith" in record:
        raise ValueError("Hadith metadata belongs to a hadith record")

    decisions = record["review"]
    if set(decisions) != set(TRACKS):
        raise ValueError("Editorial decisions must cover every track")
    for track, decision in decisions.items():
        status = decision.get("status")
        if status not in SCHEMA["$defs"]["decision"]["properties"]["status"]["enum"]:
            raise ValueError(f"Unknown reviewer decision: {track}")
        if status != "pending":
            require_text(decision, ("evidenceReference",))
            if decision.get("reviewedSha256") != digest:
                raise ValueError(f"Decision refers to different bytes: {track}")
        if record["status"] == "approved" and status != "approved":
            raise ValueError(f"Approval missing independent track: {track}")


def validate_history(records):
    if not records or records[0].get("status") != "draft":
        raise ValueError("Editorial history must begin in draft")
    previous = None
    for record in records:
        validate_record(record)
        if previous is not None:
            if record["id"] != previous["id"] or record["moduleId"] != previous["moduleId"]:
                raise ValueError("Editorial history switches item identity")
            old, new = previous["contentVersion"], record["contentVersion"]
            if new == old:
                immutable = set(record) | set(previous)
                if any(record.get(key) != previous.get(key) for key in immutable - {"status", "review"}):
                    raise ValueError("Changed content metadata requires a new content version")
                if record["status"] not in {previous["status"], *TRANSITIONS[previous["status"]]}:
                    raise ValueError("Invalid editorial review transition")
            elif new != old + 1 or record["status"] != "draft" or any(
                item["status"] != "pending" for item in record["review"].values()
            ):
                raise ValueError("New editorial versions must restart review")
        previous = record


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("history", type=Path, help="private JSON array of full records in sequence")
    args = parser.parse_args()
    try:
        validate_history(json.loads(args.history.read_text(encoding="utf-8")))
    except (ValueError, KeyError, TypeError, AttributeError) as error:
        parser.exit(1, f"Invalid editorial history: {error}\n")
    print("Editorial history and version-bound decision references validated")


if __name__ == "__main__":
    main()
