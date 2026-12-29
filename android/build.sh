#!/usr/bin/env bash
# Requires the Android SDK, JDK 17+, unzip/zip and bash. Produces a test build only.
set -eu -o pipefail
cd "$(dirname "$0")/.."
SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME}}"
TOOLS="$(find "$SDK_ROOT/build-tools" -mindepth 1 -maxdepth 1 -type d | grep -E '/[0-9]+\.[0-9]+\.[0-9]+$' | sort -V | tail -1)"
JAR="$(find "$SDK_ROOT/platforms" -name android.jar | grep -E '/android-[0-9]+/android.jar$' | sort -V | tail -1)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
mkdir -p "$WORK"/{assets,classes,dex} dist
cp Test-USB.html "$WORK/assets/"
"$TOOLS/aapt2" link -I "$JAR" --manifest android/AndroidManifest.xml -A "$WORK/assets" -o "$WORK/raw.apk"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$JAR" -d "$WORK/classes" android/MainActivity.java
jar cf "$WORK/app.jar" -C "$WORK/classes" .
"$TOOLS/d8" --min-api 26 --lib "$JAR" --output "$WORK/dex" "$WORK/app.jar"
(cd "$WORK/dex" && zip -q "$WORK/raw.apk" classes.dex)
"$TOOLS/zipalign" -f 4 "$WORK/raw.apk" "$WORK/aligned.apk"
# Keep the disposable test key outside the repo. No production key is used.
keytool -genkeypair -noprompt -keystore "$WORK/debug.jks" -storepass android -keypass android \
    -alias testusb -dname "CN=USB Local Test" -keyalg RSA -keysize 2048 -validity 365
"$TOOLS/apksigner" sign --ks "$WORK/debug.jks" --ks-pass pass:android --out dist/Test-USB.apk "$WORK/aligned.apk"
"$TOOLS/apksigner" verify --verbose dist/Test-USB.apk
unzip -p dist/Test-USB.apk assets/Test-USB.html | cmp - Test-USB.html
cp Test-USB.html dist/
