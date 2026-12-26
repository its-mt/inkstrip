set -eu
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
if [ -n "${ECJ:-}" ]; then
 java -jar "$ECJ" -8 -proc:none -d "$dir" Raster.java Placement.java History.java tests/*.java
else
 javac -source 8 -target 8 -encoding UTF-8 -d "$dir" Raster.java Placement.java History.java tests/*.java
fi
for test in Test PlacementTest HistoryTest; do java -ea -cp "$dir" local.inkstrip.$test; done
python3 -B - <<'PY'
from version import android_code
import subprocess, xml.etree.ElementTree as ET
root = ET.fromstring(subprocess.check_output(["python3","version.py"]))
assert root.attrib["{http://schemas.android.com/apk/res/android}versionName"] == open("version.txt").read().strip()
assert [android_code(v) for v in ("0.10.0","0.11.0","0.11.1","0.999.999","1.0.0")] == [10,11000,11001,999999,1000000]
for invalid in ("0.9.0","0.11","1.2.1000","1.1000.0","2101.0.0","01.1.1"):
    try:
        android_code(invalid)
    except ValueError:
        continue
    raise AssertionError(invalid)
print("Version tests passed")
PY
