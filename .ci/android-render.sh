#!/usr/bin/env bash
# رندر شاشات التطبيق (Robolectric) من غير جهاز — بيشتغل بعد البناء.
# الناتج: out/renders/r-*.png   (السكربت مابيفشّلش البناء لو الرندر وقع)
set -uo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"
APK="$ROOT/android-native/build/app-unaligned.apk"
test -f "$APK" || { echo "لازم android-build.sh يبني الأول"; exit 1; }

echo "== مكتبات الرندر (Maven) =="
WORK="$ROOT/.ci/rlibs"; rm -rf "$WORK"; mkdir -p "$WORK"
cat > "$WORK/pom.xml" <<'POM'
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>ci</groupId><artifactId>render</artifactId><version>1</version>
  <repositories>
    <repository><id>google</id><url>https://maven.google.com</url></repository>
    <repository><id>central</id><url>https://repo1.maven.org/maven2</url></repository>
  </repositories>
  <dependencies>
    <dependency>
      <groupId>org.robolectric</groupId><artifactId>robolectric</artifactId><version>4.14.1</version>
      <exclusions>
        <exclusion><groupId>androidx.test</groupId><artifactId>*</artifactId></exclusion>
        <exclusion><groupId>androidx.test.services</groupId><artifactId>*</artifactId></exclusion>
        <exclusion><groupId>androidx.tracing</groupId><artifactId>*</artifactId></exclusion>
        <exclusion><groupId>androidx.annotation</groupId><artifactId>*</artifactId></exclusion>
        <exclusion><groupId>androidx.lifecycle</groupId><artifactId>*</artifactId></exclusion>
        <exclusion><groupId>androidx.core</groupId><artifactId>*</artifactId></exclusion>
      </exclusions>
    </dependency>
    <dependency><groupId>junit</groupId><artifactId>junit</artifactId><version>4.13.2</version>
      <exclusions><exclusion><groupId>androidx.test</groupId><artifactId>*</artifactId></exclusion></exclusions>
    </dependency>
    <dependency><groupId>androidx.test</groupId><artifactId>core</artifactId><version>1.5.0</version><type>aar</type></dependency>
    <dependency><groupId>androidx.test</groupId><artifactId>monitor</artifactId><version>1.6.1</version><type>aar</type></dependency>
    <dependency><groupId>androidx.tracing</groupId><artifactId>tracing</artifactId><version>1.2.0</version><type>aar</type></dependency>
    <dependency><groupId>androidx.annotation</groupId><artifactId>annotation</artifactId><version>1.7.1</version></dependency>
  </dependencies>
</project>
POM
mvn -B -f "$WORK/pom.xml" dependency:copy-dependencies -DoutputDirectory="$WORK/libs" -DincludeScope=runtime \
  || { echo "!! فشل تحميل مكتبات الرندر — الرندر اتحطّ جانب"; exit 0; }
# aar → classes.jar
for a in "$WORK"/libs/*.aar; do
  [ -f "$a" ] || continue
  d="$WORK/libs/x$(basename "$a" .aar)"
  mkdir -p "$d"
  unzip -o -q "$a" classes.jar -d "$d" || true
done
CP="$(find "$WORK/libs" -name '*.jar' | tr '\n' ':')"
echo "jars: $(find "$WORK/libs" -name '*.jar' | wc -l)"

echo "== ترجمة الهارنس =="
CONF="$ROOT/.ci/renderconf"; rm -rf "$CONF"; mkdir -p "$CONF/com/android/tools"
cat > "$CONF/com/android/tools/test_config.properties" <<PROPS
android_merged_manifest=$ROOT/android-native/AndroidManifest.xml
android_resource_apk=$APK
android_merged_assets=$ROOT/android-native/assets
android_custom_package=com.morshed.teacher.nativeapp
PROPS
OUTDIR="$ROOT/out/renders"; mkdir -p "$OUTDIR"
CLS="$ROOT/.ci/renderclasses"; rm -rf "$CLS"; mkdir -p "$CLS"
AJ="$ANDROID_HOME/platforms/android-35/android.jar"
javac -encoding UTF-8 -cp "$ROOT/android-native/build/classes:$CP$AJ" -d "$CLS" "$ROOT/.ci/render/"*.java \
  || { echo "!! فشل ترجمة الهارنس"; exit 0; }

echo "== تشغيل الرندر =="
cd "$CLS"
java -Xmx2g -cp "$CONF:$CLS:$ROOT/android-native/build/classes:$CP$AJ" \
  -Dshots.dir="$OUTDIR" -Drobolectric.logging=stdout \
  org.junit.runner.JUnitCore rl.Shots || echo "!! الرندر رجع بخطأ (شوف اللوج فوق)"
echo "== الصور =="
ls -l "$OUTDIR" | head -40
exit 0
