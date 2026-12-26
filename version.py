"""Generate the packaged manifest from the release-please version."""
import json
import re
from pathlib import Path


def android_code(version):
    if not re.fullmatch(r"(0|[1-9][0-9]*)(\.(0|[1-9][0-9]{0,2})){2}", version):
        raise ValueError("Expected MAJOR.MINOR.PATCH with minor and patch below 1000")
    major, minor, patch = map(int, version.split("."))
    code = major * 1000000 + minor * 1000 + patch
    if not 10000 <= code <= 2100000000:
        raise ValueError("Outside Inkstrip Android version range")
    return 10 if code == 10000 else code


if __name__ == "__main__":
    version = Path("version.txt").read_text().strip()
    if version != json.loads(Path(".release-please-manifest.json").read_text())["."]:
        raise ValueError("Release manifest and version.txt disagree")
    template = Path("AndroidManifest.xml").read_text()
    manifest = template.replace("@VERSION_CODE@", str(android_code(version)))
    print(manifest.replace("@VERSION_NAME@", version), end="")
