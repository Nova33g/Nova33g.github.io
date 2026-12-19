#!/usr/bin/env bash
# Builds the release APK with Android SDK build-tools (no Gradle).
#
# Required environment:
#   JAVA_HOME      JDK 17
#   ANDROID_SDK    SDK root with build-tools/* and platforms/android-34/android.jar
#   KS_FILE        path to the signing keystore (NOT in this repo)
#   KS_PASS        keystore + key password
# Optional:
#   VERSION_CODE / VERSION_NAME   (defaults 2 / 1.1)
set -euo pipefail

: "${JAVA_HOME:?set JAVA_HOME to a JDK 17}"
: "${ANDROID_SDK:?set ANDROID_SDK to the Android SDK root}"
: "${KS_FILE:?set KS_FILE to the signing keystore}"
: "${KS_PASS:?set KS_PASS to the keystore password}"

export PATH="$JAVA_HOME/bin:$PATH"
export LC_ALL=C.UTF-8

HERE="$(cd "$(dirname "$0")" && pwd)"
BT="$(ls -d "$ANDROID_SDK"/build-tools/* | sort -V | tail -1)"
PLATFORM="$ANDROID_SDK/platforms/android-34/android.jar"
OUT="$(mktemp -d)"
KS_ALIAS="${KS_ALIAS:-istamea}"

VERSION_CODE="${VERSION_CODE:-2}"
VERSION_NAME="${VERSION_NAME:-1.1}"

mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$OUT/res"

cat > "$OUT/gen/BuildConfig.java" <<EOF
package eg.istamea.app;

public final class BuildConfig {
    public static final int VERSION_CODE = $VERSION_CODE;
    public static final String VERSION_NAME = "$VERSION_NAME";
}
EOF

sed -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$VERSION_CODE\"/" \
    -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$VERSION_NAME\"/" \
    "$HERE/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"

"$BT/aapt2" compile --dir "$HERE/res" -o "$OUT/res/res.zip"

"$BT/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$OUT/AndroidManifest.xml" \
  -A "$HERE/assets" \
  --java "$OUT/gen" \
  --min-sdk-version 23 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  "$OUT/res/res.zip"

find "$HERE/java" -name '*.java' > "$OUT/sources.txt"
echo "$OUT/gen/BuildConfig.java" >> "$OUT/sources.txt"

set +e
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$PLATFORM" \
  -classpath "$PLATFORM" -d "$OUT/classes" @"$OUT/sources.txt" > "$OUT/javac.log" 2>&1
STATUS=$?
set -e
grep -v -E 'bootstrap class path|source value 8|target value 8|To suppress warnings' "$OUT/javac.log" | head -60
if [ $STATUS -ne 0 ]; then echo "JAVAC FAILED"; exit 1; fi

find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --release --min-api 23 --lib "$PLATFORM" --output "$OUT/dex" @"$OUT/classes.txt"

cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q -X "$OUT/unsigned.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

"$BT/apksigner" sign --ks "$KS_FILE" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out "./istamea-$VERSION_NAME.apk" "$OUT/aligned.apk"

"$BT/apksigner" verify --print-certs "./istamea-$VERSION_NAME.apk" | head -5
ls -la "./istamea-$VERSION_NAME.apk"
echo "APK: $(pwd)/istamea-$VERSION_NAME.apk"
