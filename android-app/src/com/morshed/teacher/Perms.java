package com.morshed.teacher;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

public class Perms {
    public static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

    public static boolean overlay(Context c) {
        if (Build.VERSION.SDK_INT < 23) return true;
        try { return Settings.canDrawOverlays(c); } catch (Exception e) { return false; }
    }

    public static boolean exact(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        } catch (Exception e) { return false; }
    }

    public static boolean battery(Context c) {
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(c.getPackageName());
        } catch (Exception e) { return false; }
    }

    public static boolean notif(Context c) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 24 && nm != null) return nm.areNotificationsEnabled();
        } catch (Exception e) { }
        return true;
    }

    /** التنبيهات: على أندرويد ١٣+ الإذن نفسه، وقبله حالة تشغيل التنبيهات */
    public static boolean notifGranted(Context c) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                return c.checkSelfPermission(POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            } catch (Exception e) { return notif(c); }
        }
        return notif(c);
    }

    /** نافذة أندرويد الرسمية لطلب إذن التنبيهات (أندرويد ١٣+) */
    public static void requestNotif(Activity a, int rc) {
        try {
            if (Build.VERSION.SDK_INT >= 33) a.requestPermissions(new String[]{ POST_NOTIFICATIONS }, rc);
            else openNotif(a);
        } catch (Exception e) { }
    }

    public static boolean critical(Context c) {
        return overlay(c) && exact(c) && battery(c) && notifGranted(c);
    }

    public static void openOverlay(Activity a) {
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + a.getPackageName()));
            a.startActivity(i);
        } catch (Exception e) { }
    }

    public static void openExact(Activity a) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + a.getPackageName()));
                a.startActivity(i);
            } else {
                a.startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        } catch (Exception e) { }
    }

    public static void openBattery(Activity a) {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + a.getPackageName()));
            a.startActivity(i);
        } catch (Exception e) {
            try { a.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); } catch (Exception e2) { }
        }
    }

    public static void openNotif(Activity a) {
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, a.getPackageName());
            a.startActivity(i);
        } catch (Exception e) { }
    }

    public static void openAuto(Activity a) {
        String[][] tries = {
            { "com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity" },
            { "com.miui.securitycenter", "com.miui.powercenter.PowerSettings" },
            { "com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity" },
            { "com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity" },
            { "com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity" },
            { "com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity" }
        };
        for (int i = 0; i < tries.length; i++) {
            try {
                Intent it = new Intent();
                it.setComponent(new ComponentName(tries[i][0], tries[i][1]));
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                a.startActivity(it);
                return;
            } catch (Exception e) { }
        }
        try {
            Intent i2 = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + a.getPackageName()));
            a.startActivity(i2);
        } catch (Exception e) { }
    }
}
