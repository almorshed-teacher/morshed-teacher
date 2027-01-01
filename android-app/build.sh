#!/bin/bash
# Builds morshed-teacher-alarm.apk without Gradle.
# Needs: JDK 17, Android build-tools 35, android.jar (platform 35). See README.
# Every path can be overridden: BT= AJ= JDK= KS= KPF=
set -e
cd "$(dirname "$0")"
BT=${BT:-/tmp/sdk/android-15}
AJ=${AJ:-/tmp/sdk/android-35/android.jar}
JDK=${JDK:-/tmp/sdk/jdk-17.0.21.1+2}
KS=${KS:-build/morshed.jks}          # signing key — keep it, same key = upgrades install over the old app
KPF=${KPF:-build/keystore.pass}      # password file for that key
export JAVA_HOME=$JDK; export PATH=$JDK/bin:$PATH

mkdir -p build/gen build/classes build/dex
rm -rf build/res.zip build/app*.apk build/morshed-teacher-alarm.apk

$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/app-unaligned.apk -I "$AJ" --manifest AndroidManifest.xml \
    -R build/res.zip -A assets --java build/gen \
    --min-sdk-version 21 --target-sdk-version 34 --auto-add-overlay \
    -0 .png -0 .jpg -0 .jpeg -0 .mp3 -0 .mp4 -0 .webm -0 .pdf \
    -0 .woff2 -0 .woff -0 .ttf -0 .m4a -0 .wav -0 .ico
$JDK/bin/javac -encoding UTF-8 --release 8 -classpath "$AJ" -d build/classes $(find src build/gen -name '*.java')
jar cf build/classes.jar -C build/classes .
$BT/d8 --lib "$AJ" --min-api 21 --output build/dex build/classes.jar
cp build/app-unaligned.apk build/app.apk
(cd build/dex && zip -q ../app.apk classes.dex)
$BT/zipalign -f 4 build/app.apk build/app-aligned.apk

# signing key: generated on first build if KS is not supplied. Never commit it.
if [ ! -f "$KS" ]; then
  mkdir -p "$(dirname "$KS")"
  head -c 18 /dev/urandom | base64 | tr -d '/+=' | head -c 20 > "$KPF"; chmod 600 "$KPF"
  $JDK/bin/keytool -genkeypair -keystore "$KS" -alias morshed -keyalg RSA -keysize 2048 \
    -validity 10950 -storepass "$(cat "$KPF")" -keypass "$(cat "$KPF")" \
    -dname "CN=Morshed Teacher, O=Morshed, C=EG"
fi
PASS=$(cat "$KPF")
$BT/apksigner sign --ks "$KS" --ks-key-alias morshed --ks-pass pass:"$PASS" \
    --key-pass pass:"$PASS" --min-sdk-version 21 --v1-signing-enabled true --v2-signing-enabled true \
    --out build/morshed-teacher-alarm.apk build/app-aligned.apk
$BT/apksigner verify build/morshed-teacher-alarm.apk && echo "SIGNED OK"
ls -la build/morshed-teacher-alarm.apk
