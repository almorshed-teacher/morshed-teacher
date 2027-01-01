#!/bin/bash
# Builds morshed-teacher-alarm.apk without Gradle.
# Needs: JDK 17, Android build-tools 35, android.jar (platform 35). See README.
set -e
cd "$(dirname "$0")"
BT=${BT:-/tmp/sdk/android-15}
AJ=${AJ:-/tmp/sdk/android-35/android.jar}
JDK=${JDK:-/tmp/sdk/jdk-17.0.21.1+2}
export JAVA_HOME=$JDK; export PATH=$JDK/bin:$PATH

mkdir -p build/gen build/classes build/dex
rm -rf build/res.zip build/app*.apk build/morshed-teacher-alarm.apk

$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/app-unaligned.apk -I "$AJ" --manifest AndroidManifest.xml \
    -R build/res.zip -A assets --java build/gen \
    --min-sdk-version 21 --target-sdk-version 34 --auto-add-overlay
$JDK/bin/javac -encoding UTF-8 --release 8 -classpath "$AJ" -d build/classes $(find src build/gen -name '*.java')
jar cf build/classes.jar -C build/classes .
$BT/d8 --lib "$AJ" --min-api 21 --output build/dex build/classes.jar
cp build/app-unaligned.apk build/app.apk
(cd build/dex && zip -q ../app.apk classes.dex)
$BT/zipalign -f 4 build/app.apk build/app-aligned.apk

# signing key: generated on first build, never committed
if [ ! -f build/morshed.jks ]; then
  head -c 18 /dev/urandom | base64 | tr -d '/+=' | head -c 20 > build/keystore.pass
  $JDK/bin/keytool -genkeypair -keystore build/morshed.jks -alias morshed -keyalg RSA -keysize 2048 \
    -validity 10950 -storepass "$(cat build/keystore.pass)" -keypass "$(cat build/keystore.pass)" \
    -dname "CN=Morshed Teacher, O=Morshed, C=EG"
fi
PASS=$(cat build/keystore.pass)
$BT/apksigner sign --ks build/morshed.jks --ks-key-alias morshed --ks-pass pass:"$PASS" \
    --key-pass pass:"$PASS" --min-sdk-version 21 --out build/morshed-teacher-alarm.apk build/app-aligned.apk
$BT/apksigner verify build/morshed-teacher-alarm.apk && echo "SIGNED OK"
ls -la build/morshed-teacher-alarm.apk
