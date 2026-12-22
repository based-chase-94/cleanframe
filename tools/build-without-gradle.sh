#!/usr/bin/env bash
# Builds an APK with the bare Android tools (aapt, javac, dx, apksigner) instead of Gradle.
# Used where Google's Maven repo is unreachable. On a Mac, prefer ./gradlew assembleFrameRelease
# (or assembleAuburnRelease).
#
#   ANDROID_JAR=/path/to/android-28/android.jar tools/build-without-gradle.sh [frame|auburn]
set -euo pipefail
cd "$(dirname "$0")/.."

FLAVOR=${1:-frame}
ANDROID_JAR=${ANDROID_JAR:?set ANDROID_JAR to an API 28 android.jar}
DX=${DX:-$(command -v dalvik-exchange || command -v dx)}
OUT=out/$FLAVOR
BLOCK=$(awk -v f="$FLAVOR" '$1 == f && $2 == "{" {on=1} on {print} on && /}/ {exit}' app/build.gradle)
[ -n "$BLOCK" ] || { echo "No flavor '$FLAVOR' in app/build.gradle"; exit 1; }
APP_ID=$(sed -n "s/.*applicationId '\(.*\)'.*/\1/p" <<<"$BLOCK")
VERSION=$(sed -n "s/.*versionName '\(.*\)'.*/\1/p" <<<"$BLOCK")
VERSION_CODE=$(sed -n "s/.*versionCode \([0-9]*\).*/\1/p" <<<"$BLOCK")
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes"

# Flavor resources override main ones of the same name, as in Gradle.
RES=(-S app/src/main/res)
[ -d "app/src/$FLAVOR/res" ] && RES=(-S "app/src/$FLAVOR/res" "${RES[@]}")
ASSETS=(-A app/src/main/assets)
[ -d "app/src/$FLAVOR/assets" ] && ASSETS+=(-A "app/src/$FLAVOR/assets")

# The Java package stays com.cleanframe.launcher (R lives there); only the app id changes.
aapt package -f -m --auto-add-overlay \
  -M app/src/main/AndroidManifest.xml "${RES[@]}" "${ASSETS[@]}" -I "$ANDROID_JAR" \
  -J "$OUT/gen" -F "$OUT/unsigned.apk" \
  --rename-manifest-package "$APP_ID" --custom-package com.cleanframe.launcher \
  --min-sdk-version 25 --target-sdk-version 28 \
  --version-code "$VERSION_CODE" --version-name "$VERSION"

javac -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" \
  -d "$OUT/classes" $(find app/src/main/java "app/src/$FLAVOR/java" "$OUT/gen" -name '*.java')

"$DX" --dex --min-sdk-version=25 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && zip -q unsigned.apk classes.dex)

zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --ks keystore/cleanframe-debug.jks --ks-pass pass:cleanframe --key-pass pass:cleanframe \
  --ks-key-alias cleanframe --out "$OUT/CleanFrame-$VERSION.apk" "$OUT/aligned.apk"
apksigner verify "$OUT/CleanFrame-$VERSION.apk"
echo "Built $OUT/CleanFrame-$VERSION.apk ($APP_ID)"
