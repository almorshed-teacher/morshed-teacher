package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public class AlarmActivity extends BaseActivity {
    private MediaPlayer mp;
    private Vibrator vib;
    private final Handler h = new Handler();
    private boolean done = false;

    private final Runnable stopSound = new Runnable() {
        public void run() { stopAudio(); }
    };
    private final Runnable autoClose = new Runnable() {
        public void run() { dismiss(); }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_alarm);

        // خلفية شفافة: النظام بيحط سكريم رمادي باهت فوق اللي ورا الشاشة
        try { getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0)); } catch (Exception e) { }

        // جوه التطبيق: كارت صغير في النص. التطبيق مقفول/في الخلفية: شاشة كاملة
        boolean inline = getIntent().getBooleanExtra("inline", false);
        try {
            android.view.View card = findViewById(R.id.alarmCard);
            if (inline) {
                // الغطاء الشفاف بيغطي الشاشة كلها زي ١٢٩٩ — اللي بيصغر هو الكارت بس
                float d = getResources().getDisplayMetrics().density;
                android.widget.LinearLayout.LayoutParams clp =
                        (android.widget.LinearLayout.LayoutParams) card.getLayoutParams();
                clp.width = (int) (300 * d);
                clp.height = android.widget.LinearLayout.LayoutParams.WRAP_CONTENT;
                card.setLayoutParams(clp);
                card.setPadding((int) (16 * d), (int) (20 * d), (int) (16 * d), (int) (16 * d));
                android.view.View bell = ((android.view.ViewGroup) card).getChildAt(1);
                if (bell != null) {
                    android.widget.LinearLayout.LayoutParams blp =
                            (android.widget.LinearLayout.LayoutParams) bell.getLayoutParams();
                    blp.width = (int) (72 * d);
                    blp.height = (int) (72 * d);
                    blp.topMargin = 0;
                    bell.setLayoutParams(blp);
                }
                setFinishOnTouchOutside(true);
            }
        } catch (Exception e) { }

        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(true);
                setTurnScreenOn(true);
            }
        } catch (Exception e) { }

        int period = getIntent().getIntExtra("period", 0);
        int end = getIntent().getIntExtra("endPeriod", period);
        String subj = getIntent().getStringExtra("subj");
        String cls = getIntent().getStringExtra("cls");
        if (subj == null) subj = "";
        if (cls == null) cls = "";

        TextView tp = (TextView) findViewById(R.id.alarmPeriod);
        TextView ts = (TextView) findViewById(R.id.alarmSubject);
        TextView tt = (TextView) findViewById(R.id.alarmTime);

        String label = "الحصة " + AlarmScheduler.periodName(period);
        if (end > period) label = label + " + " + AlarmScheduler.periodName(end);
        tp.setText(label);
        String sc = subj;
        if (cls.length() > 0) sc = sc.length() > 0 ? sc + "  ·  " + cls : cls;
        ts.setText(sc.length() > 0 ? sc : "—");
        tt.setText(nowText());

        Button ok = (Button) findViewById(R.id.alarmOk);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dismiss(); }
        });

        if (!Prefs.soundsMuted(this)) playSound();
        vibrate();

        h.postDelayed(stopSound, 60000L);
        h.postDelayed(autoClose, 90000L);
    }

    private String nowText() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        int hh = c.get(java.util.Calendar.HOUR_OF_DAY);
        int mm = c.get(java.util.Calendar.MINUTE);
        int h12 = hh % 12;
        if (h12 == 0) h12 = 12;
        String ap = hh < 12 ? "ص" : "م";
        return ar("" + h12) + ":" + ar(mm < 10 ? "0" + mm : "" + mm) + " " + ap;
    }

    static String ar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') sb.append("٠١٢٣٤٥٦٧٨٩".charAt(ch - '0'));
            else sb.append(ch);
        }
        return sb.toString();
    }

    private void playSound() {
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.setDataSource(this, Prefs.soundUri(this));
            mp.setLooping(true);
            mp.prepare();
            mp.start();
        } catch (Exception e) {
            try {
                if (mp != null) { mp.release(); }
                mp = new MediaPlayer();
                mp.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
                mp.setDataSource(this, Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.bell));
                mp.setLooping(true);
                mp.prepare();
                mp.start();
            } catch (Exception e2) { mp = null; }
        }
    }

    private void vibrate() {
        try {
            vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                long[] pat = { 0, 300, 150, 300, 150, 300 };
                if (Build.VERSION.SDK_INT >= 26) {
                    vib.vibrate(android.os.VibrationEffect.createWaveform(pat, 0));
                } else {
                    vib.vibrate(pat, 0);
                }
            }
        } catch (Exception e) { }
    }

    private void stopAudio() {
        try { if (mp != null) { if (mp.isPlaying()) mp.stop(); mp.release(); } } catch (Exception e) { }
        mp = null;
        try { if (vib != null) vib.cancel(); } catch (Exception e) { }
    }

    private void dismiss() {
        if (done) return;
        done = true;
        stopAudio();
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(AlarmReceiver.NOTIF_ID);
        } catch (Exception e) { }
        finish();
    }

    @Override
    public void onBackPressed() { dismiss(); }

    @Override
    protected void onDestroy() {
        stopAudio();
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
