#!/usr/bin/env bash
# بناء وتوقيع APK «مرشد المعلم» من غير Gradle — بيتشغّل من GitHub Actions.
# المطلوب: JDK 17 على PATH، والأسرار KEYSTORE_B64 و KEYSTORE_PASS.
# مفيش أي نشر هنا: الناتج في out/ بس.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"
echo "== ١) Android SDK =="
if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "${ANDROID_HOME:-/nonexistent}" ]; then
  export ANDROID_HOME="$HOME/android-sdk"
fi
if [ ! -x "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" ]; then
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  curl -sSL -o /tmp/cmdline-tools.zip \
    https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q -o /tmp/cmdline-tools.zip -d "$ANDROID_HOME/cmdline-tools"
  rm -rf "$ANDROID_HOME/cmdline-tools/latest"
  mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
fi
SDKM="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
yes 2>/dev/null | "$SDKM" --sdk_root="$ANDROID_HOME" --licenses >/dev/null || true
"$SDKM" --sdk_root="$ANDROID_HOME" "platforms;android-35" "build-tools;35.0.0" >/dev/null
BT="$ANDROID_HOME/build-tools/35.0.0"
AJ="$ANDROID_HOME/platforms/android-35/android.jar"
test -x "$BT/aapt2" && test -f "$AJ" && echo "SDK جاهز: $BT"

echo "== ٢) المفتاح =="
: "${KEYSTORE_B64:?لازم KEYSTORE_B64}"
: "${KEYSTORE_PASS:?لازم KEYSTORE_PASS}"
KEYS="$RUNNER_TEMP/keys"
mkdir -p "$KEYS"
printf '%s' "$KEYSTORE_B64" | base64 -d > "$KEYS/morshed-native.jks"
printf '%s' "$KEYSTORE_PASS" > "$KEYS/keystore.pass"
chmod 600 "$KEYS"/*
keytool -list -keystore "$KEYS/morshed-native.jks" -storepass "$KEYSTORE_PASS" | head -3

echo "== ٣) البناء =="
cd "$ROOT/android-native"
NOPDF=1 BT="$BT" AJ="$AJ" JDK="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(which javac)")")")}" \
  KS="$KEYS/morshed-native.jks" KPF="$KEYS/keystore.pass" \
  bash build.sh

echo "== ٤) التحقق =="
"$BT/apksigner" verify --print-certs build/morshed-teacher-native.apk | head -4
sha256sum build/morshed-teacher-native.apk

echo "== ٥) المخرجات =="
CODE=$(grep -o 'android:versionCode="[0-9]*"' AndroidManifest.xml | grep -o '[0-9]*')
NAME=$(grep -o 'android:versionName="[^"]*"' AndroidManifest.xml | sed 's/.*="//; s/"//')
mkdir -p "$ROOT/out"
OUT="$ROOT/out/morshed-teacher-native-v$CODE.apk"
cp build/morshed-teacher-native.apk "$OUT"
ls -l "$OUT"
echo "VERSION v$CODE ($NAME)"

echo "== ٦) الرندر (Robolectric) =="
if [ "${RENDER:-1}" = "1" ]; then
  bash "$ROOT/.ci/android-render.sh" || echo "!! الرندر فشل — البناء نفسه سليم"
  if ls "$ROOT/out/renders/"*.png >/dev/null 2>&1; then
    ( cd "$ROOT/out/renders" && zip -q -r "$ROOT/out/renders.apk" . )
    echo "renders packed: $(ls -l "$ROOT/out/renders.apk" | awk '{print $5}') bytes"
  fi
fi
