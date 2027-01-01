# مرشد المعلم — تطبيق أندرويد (أوفلاين + أذونات حقيقية + رنة الحصص)

Built 1 Jan 2027 without Gradle: aapt2 + javac + d8 + zipalign + apksigner.

## Toolchain (download once, ~310MB)
- JDK 17: https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse
- build-tools 35: https://dl.google.com/android/repository/build-tools_r35_linux.zip
- platform 35 (android.jar): https://dl.google.com/android/repository/platform-35_r02.zip
Unzip to /tmp/sdk; build.sh expects /tmp/sdk/android-15 (build-tools), /tmp/sdk/android-35/android.jar, /tmp/sdk/jdk-17*.
Override with BT= AJ= JDK= env vars. Signing key: pass KS= (path to .jks) and KPF= (path to its password file) to reuse the same key between builds; otherwise build.sh generates build/morshed.jks and build/keystore.pass on first run (both git-ignored).

## Build
  ./build.sh        -> build/morshed-teacher-alarm.apk (signed, versionCode 4 / versionName 1.3, package com.morshed.teacher)

## What it does

### 1) Offline first
- كل ملفات الويب متسخة في `assets/web/` (شجرة الموقع ١٢٩٩: ٦٦٠ ملف، ما عدا كتب الوزارة و مجلد anim) (index.html, app1076.html, account.html, gadwali.html,
  morshed-screens-dropin.js, sw.js, manifest2.json, rasd/, fonts/, icons/, vendor/, prep/, pdfjs/, sfx/).
- الصفحة بتفتح من أصل https ثابت: `https://appassets.androidplatform.net/assets/web/index.html`
  (نفس أسلوب WebViewAssetLoader، بس مكتوب بإيدنا في `MainActivity.serveAsset` عشان المشروع من غير Gradle
  ومايحتاجش مكتبة androidx). الأصل الثابت ده هو اللي بيخلي localStorage و service worker يشتغلوا.
- `MainActivity` كمان بيسجّل `ServiceWorkerClient` (أندرويد ٧+) لأن طلبات الـ service worker
  مبتعديش على `shouldInterceptRequest` العادي.
- مكتبة supabase من CDN اتنسخت محليًا في `assets/web/vendor/supabase.js` واتغيّر السكربت في
  index.html / app1076.html / account.html، عشان الإقلاع ما يعتمدش على النت.
- لينك «سجلات الرصد» بقى `rasd/rasd.html` المحلي بدل morshed-rasd.surge.sh.
- مجلد `anim/` (٢٥ ميجا، ٢٠٠ فريم) اتشال من الـAPK — مفيش أي حاجة في الكود بتشير ليه.
- **كتب الوزارة:** مش جوه الـAPK. أي مسار تحت `books/` مش موجود في assets بيتجاب وقت النت من
  `https://morshed-teacher.surge.sh/books/...` (MainActivity.serveBook) وبيتخزن في cache التطبيق
  (`getCacheDir()/books`) عشان يفتح أوفلاين بعد أول قراءة. لو مفيش نت، الصفحة بتعرض صورة فيها رسالة
  «محتاج اتصال بالنت — لعرض صفحات كتاب الوزارة» بدل صفحة مكسورة.
- localStorage محفوظ في بيانات التطبيق الخاصة (DomStorage)، وبيفضل بعد قفل التطبيق.

### 2) أذونات حقيقية عند أول فتح (OnboardingActivity)
بالترتيب، كل واحد بنافذة أندرويد الرسمية وشرح قصير، و«تخطي» متاح في كل خطوة:
1. POST_NOTIFICATIONS (أندرويد ١٣+) — نافذة الإذن الرسمية.
2. SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM — شاشة نظام المنبهات الدقيقة.
3. REQUEST_IGNORE_BATTERY_OPTIMIZATIONS — نافذة «بدون قيود».
4. SYSTEM_ALERT_WINDOW — شاشة «الظهور فوق التطبيقات».
الرفض مايمنعش الاستخدام؛ اللي يرفض حاجة بيقدر يفعّلها بعدين من الإعدادات
(زرار الجرس فوق، أو زر الرجوع → «الإعدادات: الأذونات ونغمة الرنة»).

### 3) نغمة الرنة من نغمات الموبايل
- `RingtoneManager.ACTION_RINGTONE_PICKER` (TYPE_ALARM) من شاشة الإعدادات.
- الاختيار بيتحفظ في prefs (`Prefs.ringtoneUri`) وبتشغّل في شاشة الرنة والإشعار.
- قناة الإشعارات بتتبني بنفس النغمة، ولما النغمة تتغير القناة القديمة بتتمسح وواحدة جديدة بتتعمل.
- لو مفيش اختيار أو الملف اتقفل: بيرجع لجرس التطبيق المدمج `res/raw/bell.wav`.

### 4) الاسم والأيقونة وشاشة البداية
- الاسم «مرشد المعلم»، أيقونة تكيّفية (adaptive) من نفس شعار التطبيق.
- `SplashActivity`: شعار + الاسم + «معلم اللغة العربية» + مؤشر تحميل، وبعدها الأذونات أو التطبيق.
- أندرويد ١٢+ بيستخدم نفس ألوان البراند في شاشة البداية النظامية (values-v31).

### 5) رنة الحصص (زي الأول)
- `AlarmScheduler`: منبهات دقيقة لأقرب ٨ بدايات حصص (الأحد–الخميس، الحصص المتتالية بنفس المادة بتدمج)،
  بتتعاد بعد كل رنة، بعد إعادة التشغيل، وعند فتح التطبيق، وكل يوم ٠٠:٠٥.
- `AlarmReceiver` → `AlarmActivity` (شاشة كاملة) + إشعار أهمية عالية بـ fullScreenIntent كاحتياطي.
- `assets/inject.js` بينسخ gadwali_bell_v1 / gadwali_times_v1 / gadwali_v1 من localStorage لـ prefs الأصلية.

### 6) حاجات صغيرة
- اختيار صورة/ملف من الموبايل شغال (`onShowFileChooser`) — صورة البروفايل، صور الشات، إثبات الدفع.
- `window.open` (زي سجلات الرصد) بيفتح جوه التطبيق؛ اللينكات الخارجية (واتساب/تليفون) بتفتح بره.

## Known limits (not done here)
- كتب الوزارة (books/*.pdf) لسه على السيرفر: ٣ كتب ≈ ٣٥.٦ ميجا (14.9 + 6.7 + 14.0).
  مش مدموجة جوه الـAPK عشان الحجم؛ محتاجة نت أول مرة.
- أول دخول محتاج نت مرة واحدة (حساب Supabase). بعد كده الجلسة محفوظة ويفتح أوفلاين.
  فيه في الكود `index.html?guest=1` بيفتح التطبيق من غير حساب (وضع ضيف) لو احتجناه.
- إشعارات الويب (Web Push) مش متاحة في WebView؛ إشعارات الحصص الأصلية هي اللي شغالة.
- مش متجرب على جهاز حقيقي؛ الفحص اللي اتعمل: بناء ناجح + توقيع + فحص المانيفست والـassets بالـaapt2،
  وفتح صفحات الويب من غير نت في متصفح معزول.
- أندرويد ١٣+: التطبيق المنزّل خارج المتجر محتاج Settings > Apps > مرشد المعلم > ⋮ > Allow restricted settings
  قبل ما «الظهور فوق التطبيقات» يشتغل.
