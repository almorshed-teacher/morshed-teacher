package com.morshed.teacher;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.util.List;

public class SetupActivity extends Activity {
    private static final String[] DAYS = { "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت" };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_setup);

        ((Button) findViewById(R.id.btnOverlay)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openOverlay(SetupActivity.this); }
        });
        ((Button) findViewById(R.id.btnNotif)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    requestPermissions(new String[]{ "android.permission.POST_NOTIFICATIONS" }, 11);
                } else {
                    Perms.openNotif(SetupActivity.this);
                }
            }
        });
        ((Button) findViewById(R.id.btnExact)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openExact(SetupActivity.this); }
        });
        ((Button) findViewById(R.id.btnBattery)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openBattery(SetupActivity.this); }
        });
        ((Button) findViewById(R.id.btnAuto)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openAuto(SetupActivity.this); }
        });
        ((Button) findViewById(R.id.btnTest)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                AlarmScheduler.testSoon(SetupActivity.this, 10);
                Toast.makeText(SetupActivity.this, "الرنة هتيجي بعد ١٠ ثواني — اقفل التطبيق أو سيب الموبايل", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void mark(TextView tv, String label, boolean ok, String hint) {
        String st = ok ? "✓ شغال" : "✗ محتاج إذن";
        tv.setText(label + ": " + st + (ok ? "" : "  —  " + hint));
        tv.setTextColor(ok ? 0xFF7BE3A2 : 0xFFFFC24B);
    }

    private void refresh() {
        mark((TextView) findViewById(R.id.statusOverlay), "الظهور فوق التطبيقات",
                Perms.overlay(this), "دوس الزرار واسمح");
        mark((TextView) findViewById(R.id.statusNotif), "التنبيهات",
                Perms.notif(this), "دوس الزرار وفعّل التنبيهات");
        mark((TextView) findViewById(R.id.statusExact), "المنبهات الدقيقة",
                Perms.exact(this), "دوس الزرار واسمح بالمنبهات");
        mark((TextView) findViewById(R.id.statusBattery), "البطارية بلا قيود",
                Perms.battery(this), "اختار «بدون قيود»");

        TextView auto = (TextView) findViewById(R.id.statusAuto);
        auto.setText("التشغيل التلقائي: افتحه لو الرنة مش بتشتغل والتطبيق مقفول (شاومي: التشغيل التلقائي + قفل التطبيق في الخلفية)");
        auto.setTextColor(0xFFC9B7D8);

        TextView info = (TextView) findViewById(R.id.scheduleInfo);
        try {
            if (!ScheduleStore.bellOn(this)) {
                info.setText("جرس الحصص متوقف من داخل التطبيق — افتح جدولي وشغّل الجرس، والمواعيد هتتزامن هنا تلقائيًا.");
                return;
            }
            List<AlarmScheduler.Occ> list = AlarmScheduler.upcoming(this, AlarmScheduler.SLOTS);
            if (list.isEmpty()) {
                info.setText("مفيش حصص مجدولة: تأكد إن مواعيد الحصص متسجلة في جدولي وإن الجرس شغال.");
                return;
            }
            AlarmScheduler.Occ n = list.get(0);
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(n.at);
            String day = DAYS[c.get(Calendar.DAY_OF_WEEK) - 1];
            int hh = c.get(Calendar.HOUR_OF_DAY), mm = c.get(Calendar.MINUTE);
            int h12 = hh % 12; if (h12 == 0) h12 = 12;
            String t = AlarmActivity.ar("" + h12) + ":" + AlarmActivity.ar(mm < 10 ? "0" + mm : "" + mm) + " " + (hh < 12 ? "ص" : "م");
            String label = "الحصة " + AlarmScheduler.periodName(n.period)
                    + (n.endPeriod > n.period ? " + " + AlarmScheduler.periodName(n.endPeriod) : "");
            info.setText("مجدول " + AlarmActivity.ar("" + list.size()) + " رنة. أقرب رنة: " + day + " " + t
                    + " — " + label + " — " + n.subj + (n.cls.length() > 0 ? " · " + n.cls : ""));
        } catch (Exception e) {
            info.setText("");
        }
    }
}
