#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Set ANDROID_JAR to the Android SDK platform android.jar}"
: "${ANDROID_BUILD_TOOLS:?Set ANDROID_BUILD_TOOLS to the Android SDK build-tools directory}"
: "${APK_KEYSTORE:?Set APK_KEYSTORE, APK_KEY_ALIAS and APK_KEYSTORE_PASSWORD}"
: "${APK_KEY_ALIAS:?Set APK_KEY_ALIAS}"
: "${APK_KEYSTORE_PASSWORD:?Set APK_KEYSTORE_PASSWORD}"
bt="$ANDROID_BUILD_TOOLS"
mkdir -p build/{generated,classes,dex,test}
"$bt/aapt2" compile --dir res -o build/res.zip
"$bt/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/generated -o build/resources.apk build/res.zip
mapfile -t files < <(find src build/generated -name '*.java' -type f | sort)
if [[ -n "${ECJ_JAR:-}" ]]; then
  java -jar "$ECJ_JAR" -8 -proc:none -encoding UTF-8 -classpath "$ANDROID_JAR" -d build/classes "${files[@]}"
  java -jar "$ECJ_JAR" -8 -proc:none -encoding UTF-8 -d build/test src/io/ssscfw/planethome/Policy.java tests/PolicyTest.java
else
  javac --release 8 -encoding UTF-8 -cp "$ANDROID_JAR" -d build/classes "${files[@]}"
  javac --release 8 -encoding UTF-8 -d build/test src/io/ssscfw/planethome/Policy.java tests/PolicyTest.java
fi
java -cp build/test io.ssscfw.planethome.PolicyTest
(cd build/classes && zip -qr ../classes.jar .)
"$bt/d8" --min-api 36 --lib "$ANDROID_JAR" --output build/dex build/classes.jar
cp build/resources.apk build/unsigned.apk
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$bt/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$bt/apksigner" sign --ks "$APK_KEYSTORE" --ks-key-alias "$APK_KEY_ALIAS" --ks-pass env:APK_KEYSTORE_PASSWORD --out build/PLANET-HOME.apk build/aligned.apk
"$bt/apksigner" verify --verbose build/PLANET-HOME.apk
"$bt/zipalign" -c 4 build/PLANET-HOME.apk
