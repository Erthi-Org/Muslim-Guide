"""Verify the APK permissions and registered content bytes."""
import argparse
import hashlib
import json
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET_PREFIX = "app/src/main/assets/"
PACKAGE = "org.erthi.guide"


def check_apk(apk, permission_report):
    permissions = permission_report.read_text()
    if not re.search(r"(?m)^package: " + re.escape(PACKAGE) + r"$", permissions):
        raise ValueError(f"Expected package {PACKAGE}")

    allowed = {PACKAGE + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}
    requested = set(re.findall(r"(?m)^uses-permission(?:-[\w-]+)?: name='([^']+)'", permissions))
    if unexpected := requested - allowed:
        raise ValueError(f"Unexpected permissions: {sorted(unexpected)}")

    registry = json.loads((ROOT / "docs/CONTENT_REGISTRY.json").read_text())
    with zipfile.ZipFile(apk) as archive:
        libraries = {Path(name).name for name in archive.namelist()
                     if name.startswith("lib/") and name.endswith(".so")}
        if unexpected := libraries - {"libandroidx.graphics.path.so"}:
            raise ValueError(f"Unexpected native libraries: {sorted(unexpected)}")
        expected_assets = {
            "assets/" + entry["path"].removeprefix(ASSET_PREFIX): entry["sha256"]
            for entry in registry["entries"] if entry["path"].startswith(ASSET_PREFIX)
        }
        apk_names = archive.namelist()
        packaged_assets = {name for name in apk_names if name.startswith("assets/") and not name.endswith("/")}
        if unregistered := packaged_assets - expected_assets.keys():
            raise ValueError(f"Unregistered APK assets: {sorted(unregistered)}")
        for name, digest in expected_assets.items():
            if apk_names.count(name) != 1:
                raise ValueError(f"Expected exactly one APK entry for {name}")
            if hashlib.sha256(archive.read(name)).hexdigest() != digest:
                raise ValueError(f"SHA-256 mismatch for {name}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("permissions", type=Path)
    args = parser.parse_args()
    try:
        check_apk(args.apk, args.permissions)
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        parser.exit(1, f"{error}\n")
    print("Built APK permission/content check passed")


if __name__ == "__main__":
    main()
