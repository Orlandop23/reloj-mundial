#!/bin/bash
# Builds Reloj Mundial into build/RelojMundial.apk with Ubuntu's Android tools (platform 23 jar, target 34).
set -euo pipefail
cd "$(dirname "$0")"
SDK=/usr/lib/android-sdk; BT=$SDK/build-tools/29.0.3; JAR=$SDK/platforms/android-23/android.jar
KS=${KEYSTORE:?set KEYSTORE to the signing keystore}; PASSF=${KEYPASS_FILE:?set KEYPASS_FILE to the file with its password}
rm -rf build/gen build/obj build/res.zip build/*.apk build/classes.dex; mkdir -p build/gen build/obj
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $JAR --manifest AndroidManifest.xml --java build/gen build/res.zip \
  --min-sdk-version 26 --target-sdk-version 34 --version-code 1 --version-name 1.0 --auto-add-overlay
javac -nowarn -source 8 -target 8 -bootclasspath $JAR -encoding UTF-8 -d build/obj $(find shared android build/gen -name '*.java') 2>&1 | grep -v -e JAVA_TOOL -e 'warning: \[options\]' || true
dalvik-exchange --dex --min-sdk-version=26 --output=build/classes.dex build/obj
(cd build && zip -q base.apk classes.dex)
$BT/zipalign -f -p 4 build/base.apk build/aligned.apk
$BT/apksigner sign --ks "$KS" --ks-pass file:"$PASSF" --out build/RelojMundial.apk build/aligned.apk
$BT/apksigner verify --print-certs build/RelojMundial.apk | head -3
