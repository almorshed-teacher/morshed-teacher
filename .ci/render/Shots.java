package rl;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "ar-rEG-w412dp-h914dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Shots {
  private static final int W = 824, H = 1828;

  @SuppressWarnings({"unchecked","rawtypes"})
  private Activity launch(Class<?> cls) {
    Activity a = (Activity) Robolectric.buildActivity((Class) cls).setup().get();
    ShadowLooper.idleMainLooper();
    return a;
  }

  private void shoot(Activity a, String name) throws Exception {
    View root = a.getWindow().getDecorView();
    root.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
                 View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
    root.layout(0, 0, W, H);
    Bitmap bm = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
    Canvas cv = new Canvas(bm);
    root.draw(cv);
    java.io.FileOutputStream fo = new java.io.FileOutputStream(System.getProperty("shots.dir", "/downloads") + "/r-" + name + ".png");
    bm.compress(Bitmap.CompressFormat.PNG, 100, fo);
    fo.close();
    System.out.println("SHOT " + name);
  }

  private void seed(android.content.Context c) {
    SharedPreferences p = c.getSharedPreferences("mr_app_native", android.content.Context.MODE_PRIVATE);
    p.edit()
     .putBoolean("onboarded_v1", true)
     .putBoolean("admin_checked", true)
     .putString("teacher_name", "أشرف عبد المرشد")
     .putString("name2", "عبد المرشد")
     .putString("specialty", "لغة عربية ودراسات إسلامية")
     .putInt("stage", 1).putInt("subject", 0).putInt("grade", 4).putInt("term", 1)
     .putString("classes", "[\"عربي رابعة أ\",\"عربي رابعة ب\",\"عربي خامسة أ\"]")
     .putString("schedule", "{\"الأحد:1\":0,\"الأحد:2\":0,\"الأحد:3\":1,\"الأحد:4\":2,\"الأحد:5\":3,"
        + "\"الاثنين:1\":0,\"الاثنين:2\":1,\"الاثنين:3\":1,\"الاثنين:4\":2,\"الاثنين:5\":4,"
        + "\"الثلاثاء:1\":0,\"الثلاثاء:2\":0,\"الثلاثاء:3\":2,\"الثلاثاء:4\":3,\"الثلاثاء:5\":5,"
        + "\"الأربعاء:1\":1,\"الأربعاء:2\":1,\"الأربعاء:3\":0,\"الأربعاء:4\":4,\"الأربعاء:5\":2,"
        + "\"الخميس:1\":0,\"الخميس:2\":2,\"الخميس:3\":2,\"الخميس:4\":5,\"الخميس:5\":0,"
        + "\"الأحد:1|c\":\"رابعة أ\",\"الاثنين:3|c\":\"رابعة ب\",\"الأربعاء:1|c\":\"خامسة أ\"}")
     .apply();
    SharedPreferences sp = c.getSharedPreferences("mr_native_schedule", android.content.Context.MODE_PRIVATE);
    sp.edit().putString("times", "{\"0\":{\"f\":\"07:30\",\"t\":\"08:15\"},\"1\":{\"f\":\"08:20\",\"t\":\"09:05\"},"
        + "\"2\":{\"f\":\"09:25\",\"t\":\"10:10\"},\"3\":{\"f\":\"10:15\",\"t\":\"11:00\"},"
        + "\"4\":{\"f\":\"11:20\",\"t\":\"12:05\"},\"5\":{\"f\":\"12:10\",\"t\":\"12:55\"},"
        + "\"6\":{\"f\":\"13:00\",\"t\":\"13:45\"}}").putString("bell","1")
      .putString("lessons", lessons()).apply();
  }

  /** جدول حصص مبني بنفس شكل ScheduleActivity.syncLessons عشان المنبهات تتسجل */
  private String lessons() {
    String[][] m = {
      {"عربي","رابعة أ","عربي","رابعة أ","رابعة ب","رياضيات"},
      {"عربي","رابعة ب","رابعة ب","رابعة أ","عربي","عربي"},
      {"عربي","رابعة أ","عربي","رابعة ب","رابعة أ","علوم"},
      {"رابعة ب","رابعة ب","عربي","عربي","رابعة أ","عربي"},
      {"عربي","رابعة أ","رابعة أ","عربي","عربي","عربي"}
    };
    StringBuilder b = new StringBuilder("{");
    for (int d = 0; d < m.length; d++) {
      for (int p = 0; p < m[d].length; p++) {
        if (b.length() > 1) b.append(",");
        b.append("\"").append(d).append("|").append(p).append("\":{\"s\":\"")
         .append(m[d][p]).append("\",\"c\":\"\"}");
      }
    }
    return b.append("}").toString();
  }

  @Test public void home() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    a.recreate();
    shoot(launch(com.morshed.teacher.nativeapp.HomeActivity.class), "home");
  }

  @Test public void schedule() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    shoot(launch(com.morshed.teacher.nativeapp.ScheduleActivity.class), "schedule-view");
  }

  @Test public void settings() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    com.morshed.teacher.nativeapp.AlarmScheduler.reschedule(seedA);
    shoot(launch(com.morshed.teacher.nativeapp.SettingsActivity.class), "settings");
  }

  /** نفس الشاشة بس بعد ما منبه ضاع (النظام منعه) — بيبان بلوك التحذير */
  @Test public void settingsAlarmWarn() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    com.morshed.teacher.nativeapp.AlarmScheduler.reschedule(seedA);
    seedA.getSharedPreferences("mr_native_alarm", android.content.Context.MODE_PRIVATE)
         .edit().putLong("missed", System.currentTimeMillis() - 3600000L).apply();
    shoot(launch(com.morshed.teacher.nativeapp.SettingsActivity.class), "settings-alarm");
  }

  @Test public void books() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    shoot(launch(com.morshed.teacher.nativeapp.BooksActivity.class), "books");
  }

  @Test public void more() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    Activity h = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    java.lang.reflect.Method m = h.getClass().getDeclaredMethod("showMoreSheet");
    m.setAccessible(true);
    m.invoke(h);
    ShadowLooper.idleMainLooper();
    shoot(h, "more");
  }

  @Test public void scheduleEdit() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    java.lang.reflect.Field f = com.morshed.teacher.nativeapp.ScheduleActivity.class.getDeclaredField("editMode");
    f.setAccessible(true);
    f.setBoolean(null, true);
    shoot(launch(com.morshed.teacher.nativeapp.ScheduleActivity.class), "schedule-edit");
    f.setBoolean(null, false);
  }

  @Test public void perf() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.PerfActivity.class), "perf");
  }

  @Test public void assess() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.AssessActivity.class), "assess");
  }

  @Test public void dist() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.DistActivity.class), "dist");
  }

  @Test public void reader() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.ReaderActivity.class), "reader");
  }

  @Test public void subjects() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.SubjectsActivity.class), "subjects");
  }

  @Test public void pick() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    shoot(launch(com.morshed.teacher.nativeapp.PickActivity.class), "pick");
  }

  private void seedRasd(android.content.Context c) {
    SharedPreferences r = c.getSharedPreferences("rasd_prefs", android.content.Context.MODE_PRIVATE);
    String json = "{\"v\":1,\"cur\":\"c1\",\"classes\":[{\"id\":\"c1\",\"name\":\"عربي · ٤/١\",\"students\":"
      + "[\"أحمد سيد\",\"مريم حسن\",\"يوسف علي\",\"سلمى محمود\",\"كريم فتحي\",\"نور الدين\"]},"
      + "{\"id\":\"c2\",\"name\":\"عربي · ٥/١\",\"students\":[]}],"
      + "\"marks\":{},\"exams\":{},\"dates\":{},"
      + "\"att\":{\"c1\":{\"0\":{\"أحمد سيد|السبت\":\"p\",\"مريم حسن|السبت\":\"a\",\"يوسف علي|الأحد\":\"l\",\"سلمى محمود|السبت\":\"p\"}}},"
      + "\"ui\":{\"tab\":\"att\",\"week\":0,\"month\":0}}";
    r.edit().putString("rasd_v1", json).putString("rasd_ndays","5").apply();
  }

  @Test public void rasd() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    seedRasd(a);
    shoot(launch(com.morshed.teacher.nativeapp.RasdActivity.class), "rasd");
  }

  private void seedCert(android.content.Context c, int model) {
    String[] t = { "أ. أشرف عبد المرشد", "مريم أحمد سيد", "اجتهاده وحسن سلوكه وتفوقه في مادة اللغة العربية",
                   "١٢ / مايو / ٢٠٢٦", "أشرف عبد المرشد" };
    c.getSharedPreferences("mr_app_native", android.content.Context.MODE_PRIVATE)
     .edit().putString("cert_text", String.join("\u0001", t)).putInt("cert_model", model).apply();
  }

  @Test public void cert() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    seedCert(seedA, 0);
    shoot(launch(com.morshed.teacher.nativeapp.CertActivity.class), "cert");
  }

  @Test public void cert2() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    seedCert(seedA, 1);
    shoot(launch(com.morshed.teacher.nativeapp.CertActivity.class), "cert2");
  }

  @Test public void cert3() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    seedCert(seedA, 2);
    shoot(launch(com.morshed.teacher.nativeapp.CertActivity.class), "cert3");
  }

  @Test public void splashUpdate() throws Exception {
    Activity a = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(a);
    android.app.Activity sp = launch(com.morshed.teacher.nativeapp.SplashActivity.class);
    java.lang.reflect.Method m = sp.getClass().getDeclaredMethod("showUpdate", int.class, String.class, String.class);
    m.setAccessible(true);
    m.invoke(sp, 78, "7.8", "morshed-teacher-native-v78.apk");
    ShadowLooper.idleMainLooper();
    shoot(sp, "splash-update");
  }

  /** اختبار حقيقي لمسار المنبه: جدولة → بث → إشعار */
  @Test public void alarmFire() throws Exception {
    android.app.Application app = (android.app.Application) org.robolectric.RuntimeEnvironment.getApplication();
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    com.morshed.teacher.nativeapp.AlarmScheduler.reschedule(app);
    android.app.AlarmManager am = (android.app.AlarmManager) app.getSystemService(android.content.Context.ALARM_SERVICE);
    System.out.println("ALARMS " + org.robolectric.Shadows.shadowOf(am).getScheduledAlarms().size());
    System.out.println("COUNT0 " + com.morshed.teacher.nativeapp.AlarmScheduler.count(app));
    org.robolectric.Shadows.shadowOf(app).grantPermissions(com.morshed.teacher.nativeapp.Perms.POST_NOTIFICATIONS);
    android.content.Intent it = new android.content.Intent(app, com.morshed.teacher.nativeapp.AlarmReceiver.class);
    it.putExtra("period", 1); it.putExtra("endPeriod", 2);
    it.putExtra("subj", "عربي"); it.putExtra("cls", "رابعة أ");
    app.sendBroadcast(it);
    ShadowLooper.idleMainLooper();
    android.app.NotificationManager nm = (android.app.NotificationManager) app.getSystemService(android.content.Context.NOTIFICATION_SERVICE);
    System.out.println("NOTIFS " + org.robolectric.Shadows.shadowOf(nm).size());
    System.out.println("LAST " + app.getSharedPreferences("mr_native_alarm", 0).getLong("last", 0));
    System.out.println("COUNT1 " + com.morshed.teacher.nativeapp.AlarmScheduler.count(app));
    System.out.println("NEXT " + com.morshed.teacher.nativeapp.AlarmScheduler.when(com.morshed.teacher.nativeapp.AlarmScheduler.next(app)));
  }

  private android.content.Intent alarmIntent(Activity c, boolean inline) {
    android.content.Intent it = new android.content.Intent(c, com.morshed.teacher.nativeapp.AlarmActivity.class);
    it.putExtra("period", 1); it.putExtra("endPeriod", 2);
    it.putExtra("subj", "عربي"); it.putExtra("cls", "رابعة أ");
    it.putExtra("inline", inline);
    return it;
  }

  @SuppressWarnings({"unchecked","rawtypes"})
  private Activity launchWith(android.content.Intent it) {
    Activity a = (Activity) Robolectric.buildActivity((Class) com.morshed.teacher.nativeapp.AlarmActivity.class, it).setup().get();
    ShadowLooper.idleMainLooper();
    return a;
  }

  /** شاشة الرنة كاملة — التطبيق مقفول/في الخلفية */
  @Test public void alarmFull() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    shoot(launchWith(alarmIntent(seedA, false)), "alarm-full");
  }

  /** شاشة الرنة صغيرة في نص التطبيق — الغطاء الشفاف بيغطي الشاشة كلها زي ١٢٩٩ */
  @Test public void alarmInline() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    Activity a = launchWith(alarmIntent(seedA, true));
    View root = a.getWindow().getDecorView();
    root.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
                 View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
    root.layout(0, 0, W, H);
    int w = W, hh = H;
    Bitmap base = android.graphics.BitmapFactory.decodeFile("/downloads/r-home.png");
    Bitmap bm = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
    Canvas cv = new Canvas(bm);
    if (base != null) {
      cv.drawBitmap(Bitmap.createScaledBitmap(base, W, H, true), 0, 0, null);
    }
    root.draw(cv);
    java.io.FileOutputStream fo = new java.io.FileOutputStream("/downloads/r-alarm-inline.png");
    bm.compress(Bitmap.CompressFormat.PNG, 100, fo);
    fo.close();
    System.out.println("SHOT alarm-inline " + w + "x" + hh);
  }

  /** شاشة الأذونات اللي بتظهر أول تشغيل بس */
  @Test public void perms() throws Exception {
    shoot(launch(com.morshed.teacher.nativeapp.PermissionsActivity.class), "perms");
  }

  /** تاب الشهر في سجل الرصد */
  @Test public void rasdMonth() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    seedRasd(seedA);
    Activity a = launch(com.morshed.teacher.nativeapp.RasdActivity.class);
    java.lang.reflect.Field f = a.getClass().getDeclaredField("tab");
    f.setAccessible(true); f.set(a, "month");
    java.lang.reflect.Method m = a.getClass().getDeclaredMethod("build");
    m.setAccessible(true); m.invoke(a);
    ShadowLooper.idleMainLooper();
    shoot(a, "rasd-month");
  }

  /** تاب الأسبوع بالأعمدة الأربعة */
  @Test public void rasdWeek() throws Exception {
    Activity seedA = launch(com.morshed.teacher.nativeapp.HomeActivity.class);
    seed(seedA);
    seedRasd(seedA);
    Activity a = launch(com.morshed.teacher.nativeapp.RasdActivity.class);
    java.lang.reflect.Field f = a.getClass().getDeclaredField("tab");
    f.setAccessible(true); f.set(a, "week");
    java.lang.reflect.Method m = a.getClass().getDeclaredMethod("build");
    m.setAccessible(true); m.invoke(a);
    ShadowLooper.idleMainLooper();
    shoot(a, "rasd-week");
  }
}
