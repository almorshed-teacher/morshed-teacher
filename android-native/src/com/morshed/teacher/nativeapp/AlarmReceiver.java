package com.morshed.teacher.nativeapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String CHANNEL = "mr_alarm";
    public static final String CHANNEL_BASE = "mr_alarm3_";
    public static final int NOTIF_ID = 7200;

    @Override
    public void onReceive(Context c, Intent in) {
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "morshed:lesson");
            wl.acquire(90000L);
        } catch (Exception e) { }

        int period = in.getIntExtra("period", 0);
        int end = in.getIntExtra("endPeriod", period);
        String subj = in.getStringExtra("subj");
        String cls = in.getStringExtra("cls");
        if (subj == null) subj = "";

        Intent act = new Intent(c, AlarmActivity.class);
        act.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
        act.putExtra("period", period);
        act.putExtra("endPeriod", end);
        act.putExtra("subj", subj);
        act.putExtra("cls", cls == null ? "" : cls);
        act.putExtra("inline", HomeActivity.foreground);

        // ١) سجّل إن المنبه اشتغل فعلًا — شاشة الضبط بتقرا ده وتكشف لو النظام منع منبه
        try {
            android.content.SharedPreferences.Editor ed = AlarmScheduler.ap(c).edit();
            ed.putLong("last", System.currentTimeMillis());
            ed.putLong("missed", 0L);
            ed.putLong("expect", 0L);
            if (in.getBooleanExtra("test", false)) ed.putLong("testat", 0L);
            ed.apply();
        } catch (Exception e) { }

        // ٢) الإشعار في كل الحالات — قبل كده كان بيرجع من غير إشعار لو التطبيق مفتوح
        postNotification(c, act, period, end, subj, cls == null ? "" : cls);

        // ٣) شاشة الرنة — بنحاول دايمًا؛ لو النظام منعها الإشعار بيفضل موجود
        try { c.startActivity(act); } catch (Exception e) { }

        AlarmScheduler.reschedule(c);
    }

    private boolean postNotification(Context c, Intent act, int period, int end, String subj, String cls) {
        try {
            if (!Perms.notifGranted(c)) {
                // الإشعارات ممنوعة من النظام — نسجّل ده عشان الضبط يوضحه للمستخدم
                AlarmScheduler.ap(c).edit().putLong("blocked", System.currentTimeMillis()).apply();
                return false;
            }
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return false;
            String chan = CHANNEL;
            if (Build.VERSION.SDK_INT >= 26) {
                chan = channelFor(c, nm);
            }
            int pf = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) pf |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent full = PendingIntent.getActivity(c, NOTIF_ID, act, pf);
            String title = "الحصة " + AlarmScheduler.periodName(period)
                    + (end > period ? " + " + AlarmScheduler.periodName(end) : "");
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(c, chan);
            else b = new Notification.Builder(c);
            b.setSmallIcon(R.drawable.ic_bell)
                    .setContentTitle(title)
                    .setContentText(subj + (cls.length() > 0 ? " · " + cls : ""))
                    .setCategory(Notification.CATEGORY_ALARM)
                    .setPriority(Notification.PRIORITY_MAX)
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setContentIntent(full)
                    .setFullScreenIntent(full, true)
                    .setVisibility(Notification.VISIBILITY_PUBLIC);
            if (Build.VERSION.SDK_INT < 26) {
                b.setSound(Prefs.soundUri(c));
                b.setVibrate(new long[]{ 300, 150, 300, 150, 300 });
            }
            nm.notify(NOTIF_ID, b.build());
            AlarmScheduler.ap(c).edit().putLong("shown", System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            AlarmScheduler.ap(c).edit().putLong("postfail", System.currentTimeMillis()).apply();
            return false;
        }
    }

    /** قناة إشعارات بنغمة الرنة المختارة؛ النغمة بتتغير مع تغيير القناة */
    public static String channelFor(Context c, NotificationManager nm) {
        String id = CHANNEL_BASE + Prefs.ringtoneKey(c);
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = nm.getNotificationChannel(id);
                if (ch == null) {
                    ch = new NotificationChannel(id, "رنة الحصص", NotificationManager.IMPORTANCE_HIGH);
                    ch.setDescription("تنبيه بداية الحصة");
                    ch.enableVibration(true);
                    ch.setVibrationPattern(new long[]{ 300, 150, 300, 150, 300 });
                    Uri snd = Prefs.soundUri(c);
                    try {
                        ch.setSound(snd, new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build());
                    } catch (Exception e) {
                        ch.setSound(Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.bell2),
                                new AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_ALARM)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                        .build());
                    }
                    ch.setBypassDnd(false);
                    nm.createNotificationChannel(ch);
                    // امسح القنوات القديمة اللي بنغمة تانية
                    try {
                        for (NotificationChannel old : nm.getNotificationChannels()) {
                            if ((old.getId().startsWith(CHANNEL_BASE) || old.getId().startsWith("mr_alarm_")
                                    || old.getId().startsWith("mr_alarm2_"))
                                    && !old.getId().equals(id)) {
                                nm.deleteNotificationChannel(old.getId());
                            }
                        }
                    } catch (Exception e) { }
                }
            }
        } catch (Exception e) { }
        return id;
    }

    /** بعد تغيير النغمة من الإعدادات: امسح كل قنوات الرنة عشان تتبني تاني بالنغمة الجديدة */
    public static void resetChannel(Context c) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null || Build.VERSION.SDK_INT < 26) return;
            for (NotificationChannel old : nm.getNotificationChannels()) {
                if (old.getId().startsWith(CHANNEL_BASE) || old.getId().startsWith("mr_alarm_")
                        || old.getId().startsWith("mr_alarm2_") || old.getId().equals(CHANNEL)) {
                    nm.deleteNotificationChannel(old.getId());
                }
            }
        } catch (Exception e) { }
    }
}
