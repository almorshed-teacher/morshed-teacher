package com.morshed.teacher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

/** شاشة البداية: شعار + اسم التطبيق، وبعدها الأذونات (أول مرة) أو التطبيق */
public class SplashActivity extends Activity {
    private final Handler h = new Handler();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        h.postDelayed(new Runnable() {
            public void run() {
                try {
                    Intent next;
                    if (!Prefs.onboarded(SplashActivity.this)) {
                        next = new Intent(SplashActivity.this, OnboardingActivity.class);
                    } else {
                        next = new Intent(SplashActivity.this, MainActivity.class);
                    }
                    startActivity(next);
                } catch (Exception e) { }
                finish();
            }
        }, 1200L);
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
