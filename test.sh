set -eu
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
if [ -n "${ECJ:-}" ]; then
 java -jar "$ECJ" -8 -proc:none -d "$dir" Raster.java Placement.java History.java tests/*.java
else
 javac -source 8 -target 8 -encoding UTF-8 -d "$dir" Raster.java Placement.java History.java tests/*.java
fi
for test in Test PlacementTest HistoryTest; do java -ea -cp "$dir" local.inkstrip.$test; done
