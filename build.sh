set -eu
B=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}
A=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
mkdir -p out
python3 version.py > out/AndroidManifest.xml
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
if [ -n "${ECJ:-}" ]; then
java -jar "$ECJ" -8 -proc:none -classpath "$A" -d "$classes" *.java
else
 javac -source 8 -target 8 -encoding UTF-8 -classpath "$A" -d "$classes" *.java
fi
"$B/d8" --lib "$A" --min-api 26 --output out "$classes"/local/inkstrip/*.class
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -A assets --manifest out/AndroidManifest.xml -I "$A" -o out/raw.apk out/res.zip
(cd out && zip -q raw.apk classes.dex)
"$B/zipalign" -f 4 out/raw.apk out/aligned.apk
if [ "${UNSIGNED:-0}" = 1 ]; then exit 0; fi
"$B/apksigner" sign --ks "$KEYSTORE" --ks-pass env:PASS --out Inkstrip.apk out/aligned.apk
"$B/apksigner" verify --verbose Inkstrip.apk
