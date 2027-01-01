# مرشد المعلم — غلاف أندرويد (WebView + رنة حصص)

Built 1 Jan 2027 without Gradle: aapt2 + javac + d8 + zipalign + apksigner.

## Toolchain (download once, ~310MB)
- JDK 17: https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse
- build-tools 35: https://dl.google.com/android/repository/build-tools_r35_linux.zip
- platform 35 (android.jar): https://dl.google.com/android/repository/platform-35_r02.zip
Unzip to /tmp/sdk; build.sh expects /tmp/sdk/android-15 (build-tools), /tmp/sdk/android-35/android.jar, /tmp/sdk/jdk-17*.

## Build
  ./build.sh        -> build/morshed-teacher-alarm.apk (signed)

## What it does
- WebView on https://morshed-teacher.surge.sh ; assets/inject.js mirrors
  gadwali_bell_v1 / gadwali_times_v1 / gadwali_v1 into native prefs via MrNative.sync()
- AlarmScheduler: exact alarms for the next 8 lesson starts (Sun-Thu only, merged
  consecutive periods ring once, same rules as the web app's #mrAlarm), re-armed on
  boot, on app open, after each ring, and daily 00:05
- AlarmReceiver -> full-screen native AlarmActivity (SYSTEM_ALERT_WINDOW) + high
  importance notification with fullScreenIntent as fallback; rings the same
  bell tone (res/raw/bell.wav = 880/1180 Hz beeps) and vibrates
- SetupActivity: overlay / notifications / exact alarms / battery / MIUI autostart
  + "جرّب الرنة الآن (١٠ ثواني)"
- Skips the native screen when MainActivity is in front (the web app's own #mrAlarm
  already covers that case)

## Open before shipping
- package com.morshed.teacher, versionCode 1 — confirm the Dec-29 APK's package so an
  update replaces it instead of installing a second icon
- localStorage does NOT carry over from Chrome/PWA: the schedule must be re-entered
  once inside this app (bell on + times + lessons)
- untested on a device; only static checks done (signature, DEX annotations, manifest)
- Android 13+: sideloaded app needs Settings > Apps > مرشد المعلم > ⋮ > Allow
  restricted settings before "display over other apps" can be granted
