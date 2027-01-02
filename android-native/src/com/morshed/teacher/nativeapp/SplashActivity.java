package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class SplashActivity extends BaseActivity {
    private final Handler h = new Handler();
    private boolean navigated = false;
    /** أقصى وقت نقعد فيه على السبلاش لو التهيئة اتأخرت (٨٠٠ مللي) */
    private static final long MAX_WAIT_MS = 800;
    private final Runnable go = new Runnable() {
        public void run() {
            if (navigated) return;
            navigated = true;
            // أول تشغيل: شاشة الأذونات الأول، وبعدها الرئيسية
            // تنضيف: لو فيه جلسة محفوظة بقت بايظة، نشيلها عشان ما نعلقش على شاشة دخول ميتة
            try {
                if (Sync.signedIn(SplashActivity.this)) {
                    new Thread(new Runnable() {
                        public void run() {
                            try {
                                if (!Sync.sessionValid(SplashActivity.this)) {
                                    Sync.signOut(SplashActivity.this);
                                }
                            } catch (Exception e) { }
                        }
                    }).start();
                }
            } catch (Exception e) { }
            // إعادة الطلب في كل فتحة: لو أي إذن ناقص نرجّع شاشة الأذونات (وفيها «مش دلوقتي»)
            boolean permsDone = Prefs.permOnboarded(SplashActivity.this) && Perms.critical(SplashActivity.this);
            Class<?> next = permsDone ? HomeActivity.class : PermissionsActivity.class;
            startActivity(new Intent(SplashActivity.this, next));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        Ui.fonts(findViewById(android.R.id.content), this);

        View tile = findViewById(R.id.splashTile);
        tile.setAlpha(0f);
        tile.setScaleX(0.82f);
        tile.setScaleY(0.82f);
        tile.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(520)
                .setInterpolator(new DecelerateInterpolator()).start();

        View name = findViewById(R.id.splashName);
        View tag = findViewById(R.id.splashSpin);
        name.setAlpha(0f);
        tag.setAlpha(0f);
        name.animate().alpha(1f).setDuration(500).setStartDelay(180).start();
        tag.animate().alpha(1f).setDuration(500).setStartDelay(320).start();

        playVideo();

        // مش مدة ثابتة: بننتظر التهيئة (تجديد الجلسة) وننتقل أول ما تخلص،
        // وبحد أقصى ٨٠٠ مللي عشان ما نعلقش لو الشبكة اتأخرت
        h.postDelayed(go, MAX_WAIT_MS);
        new Thread(new Runnable() {
            public void run() {
                warmUp();
                runOnUiThread(new Runnable() {
                    public void run() { go.run(); }
                });
            }
        }).start();
    }


    /** التهيئة: لو فيه جلسة محفوظة، نتأكد إنها صالحة ونجددها لو محتاجة */
    private void warmUp() {
        try {
            if (Sync.signedIn(this)) Sync.ensureSession(this);
        } catch (Exception e) { }
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** فيديو السبلاش بتاع ١٢٩٩ — بيغطي الشاشة، ولو مش اشتغل بيفضل الشكل العادي */
    private void playVideo() {
        try {
            final android.widget.VideoView v = (android.widget.VideoView) findViewById(R.id.splashVideo);
            final View center = findViewById(R.id.splashCenter);
            android.net.Uri u = android.net.Uri.parse(
                    "android.resource://" + getPackageName() + "/" + R.raw.splash_flat);
            v.setOnPreparedListener(new android.media.MediaPlayer.OnPreparedListener() {
                public void onPrepared(android.media.MediaPlayer mp) {
                    try {
                        mp.setVolume(0f, 0f);
                        mp.setLooping(false);
                        mp.setVideoScalingMode(android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    } catch (Exception e) { }
                    v.setVisibility(View.VISIBLE);
                    center.setVisibility(View.GONE);
                    v.start();
                }
            });
            v.setVideoURI(u);
        } catch (Exception e) { }
    }
}
