#!/bin/bash
# يبني APK لتطبيق «مرشد المعلم — نسخة أصلية» من غير Gradle.
# محتاج: JDK 17 + Android build-tools 35 + android.jar (platform 35).
# كل المسارات ممكن تتغير: BT= AJ= JDK= KS= KPF=
set -e
cd "$(dirname "$0")"
BT=${BT:-/workspace/sdk/android-VanillaIceCream}
AJ=${AJ:-/workspace/sdk/android-35/android.jar}
JDK=${JDK:-/workspace/sdk/jdk-17.0.21.1+2}
# مفتاح التوقيع محفوظ في /workspace/keys (بيفضل موجود بعد إعادة بناء البيئة)
KS=${KS:-/workspace/keys/morshed-native.jks}
KPF=${KPF:-/workspace/keys/keystore.pass}
export JAVA_HOME=$JDK
export PATH=$JDK/bin:$PATH

rm -rf build/gen build/classes build/dex
mkdir -p build/gen build/classes build/dex
rm -rf build/res.zip build/app*.apk build/morshed-teacher-native.apk

ASSETS=assets
if [ "${NOPDF:-0}" = "1" ]; then
  rm -rf build/assets-nopdf
  mkdir -p build/assets-nopdf
  cp -r assets/. build/assets-nopdf/
  rm -rf build/assets-nopdf/books
  ASSETS=build/assets-nopdf
fi

$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/app-unaligned.apk -I "$AJ" --manifest AndroidManifest.xml \
    -R build/res.zip -A "$ASSETS" -0 .pdf --java build/gen --custom-package com.morshed.teacher.nativeapp \
    --min-sdk-version 21 --target-sdk-version 34 --auto-add-overlay \
    -0 .png -0 .jpg -0 .ttf -0 .wav -0 .mp3
$JDK/bin/javac -encoding UTF-8 --release 8 -classpath "$AJ" -d build/classes $(find src build/gen -name '*.java')
jar cf build/classes.jar -C build/classes .
$BT/d8 --lib "$AJ" --min-api 21 --output build/dex build/classes.jar
cp build/app-unaligned.apk build/app.apk
(cd build/dex && zip -q ../app.apk classes.dex)
$BT/zipalign -f 4 build/app.apk build/app-aligned.apk

# مفتاح التوقيع: بيتولّد أول مرة لو مش موجود. مينفعش يتحفظ في المستودع.
if [ ! -f "$KS" ]; then
  mkdir -p "$(dirname "$KS")"
  head -c 18 /dev/urandom | base64 | tr -d '/+=' | head -c 20 > "$KPF"
  chmod 600 "$KPF"
  $JDK/bin/keytool -genkeypair -keystore "$KS" -alias morshed -keyalg RSA -keysize 2048 \
    -validity 10950 -storepass "$(cat "$KPF")" -keypass "$(cat "$KPF")" \
    -dname "CN=Morshed Teacher Native, O=Morshed, C=EG"
fi
PASS=$(cat "$KPF")
$BT/apksigner sign --ks "$KS" --ks-key-alias morshed --ks-pass pass:"$PASS" \
    --key-pass pass:"$PASS" --min-sdk-version 21 --v1-signing-enabled true --v2-signing-enabled true \
    --out build/morshed-teacher-native.apk build/app-aligned.apk
$BT/apksigner verify build/morshed-teacher-native.apk && echo "SIGNED OK"
ls -la build/morshed-teacher-native.apk
