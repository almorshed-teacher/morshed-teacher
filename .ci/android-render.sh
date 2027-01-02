#!/usr/bin/env bash
# رندر شاشات التطبيق (Robolectric) — بيتشغّل بعد البناء، من غير جهاز.
# الناتج: out/renders/r-*.png
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"
APK="$ROOT/android-native/build/app-unaligned.apk"
test -f "$APK" || { echo "لازم تشغّل android-build.sh الأول"; exit 1; }

echo "== أدوات الرندر =="
M=https://repo1.maven.org/maven2
LIBS="$ROOT/.ci/libs"; mkdir -p "$LIBS"
fetch() { [ -f "$LIBS/$2" ] || curl -sSL -o "$LIBS/$2" "$M/$1/$2"; }
fetch org/robolectric/robolectric/4.14.1 robolectric-4.14.1.jar
fetch org/robolectric/junit/4.14.1 junit-4.14.1.jar
fetch junit/junit/4.13.2 junit-4.13.2.jar
fetch org/hamcrest/hamcrest-core/1.3 hamcrest-core-1.3.jar
fetch androidx/test/monitor/1.6.1 monitor-1.6.1.aar
fetch androidx/test/core/1.5.0 core-1.5.0.aar
fetch androidx/annotation/annotation/1.7.1 annotation-1.7.1.jar
fetch androidx/tracing/tracing/1.0.0 tracing-1.0.0.aar
# aar → classes.jar
for a in "$LIBS"/*.aar; do
  [ -f "$a" ] || continue
  unzip -o -q "$a" classes.jar -d "$LIBS/x$(basename "$a" .aar)" || true
done
CP="$LIBS/robolectric-4.14.1.jar:$LIBS/junit-4.14.1.jar:$LIBS/junit-4.13.2.jar:$LIBS/hamcrest-core-1.3.jar:$LIBS/annotation-1.7.1.jar"
for d in "$LIBS"/x*/; do [ -f "$d/classes.jar" ] && CP="$CP:$d/classes.jar"; done
CP="$CP:$(find "$LIBS" -name '*.jar' | tr '\n' ':')"

echo "== ترجمة الهارنس =="
CONF="$ROOT/.ci/renderconf"; rm -rf "$CONF"; mkdir -p "$CONF/com/android/tools"
cat > "$CONF/com/android/tools/test_config.properties" <<PROPS
android_merged_manifest=$ROOT/android-native/AndroidManifest.xml
android_resource_apk=$APK
android_merged_assets=$ROOT/android-native/assets
android_custom_package=com.morshed.teacher.nativeapp
PROPS
OUTDIR="$ROOT/out/renders"; mkdir -p "$OUTDIR"
mkdir -p "$ROOT/.ci/renderclasses"
javac -encoding UTF-8 -cp "$ROOT/android-native/build/classes:$CP:$ANDROID_HOME/platforms/android-35/android.jar" \
  -d "$ROOT/.ci/renderclasses" "$ROOT/.ci/render/"*.java

echo "== تشغيل الرندر =="
cd "$ROOT/.ci/renderclasses"
java -Xmx1500m -cp "$CONF:$ROOT/.ci/renderclasses:$ROOT/android-native/build/classes:$CP:$ANDROID_HOME/platforms/android-35/android.jar" \
  -Dshots.dir="$OUTDIR" -Drobolectric.dependency.repo.url=$M \
  org.junit.runner.JUnitCore rl.Shots
ls -l "$OUTDIR" | head -30
