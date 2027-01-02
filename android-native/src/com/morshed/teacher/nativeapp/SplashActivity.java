package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class SplashActivity extends BaseActivity {
    private final Handler h = new Handler();
    private final Runnable go = new Runnable() {
        public void run() {
            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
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

        h.postDelayed(go, 1600);
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
