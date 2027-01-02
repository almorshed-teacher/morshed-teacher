package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** الأداءات اليومية */
public class PerfActivity extends BaseActivity {
    private static final String[] PLAIN = { "perf-w1-p1.jpg", "perf-w1-p2.jpg", "perf-w1-p3.jpg" };
    private static final String[] SOLVED = { "perf-w1-solved-p1.jpg", "perf-w1-solved-p2.jpg", "perf-w1-solved-p3.jpg" };
    private boolean solved = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_perf);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.t_perf);
        ((TextView) findViewById(R.id.pageSub)).setText(R.string.perf_sub);
        ((TextView) findViewById(R.id.weekLabel)).setText(R.string.week_one);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PerfActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.subjArabic).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickSubject(true); }
        });
        findViewById(R.id.subjReligion).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickSubject(false); }
        });
        ((TextView) findViewById(R.id.btnSolve)).getPaint().setUnderlineText(true);
        findViewById(R.id.btnSolve).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                solved = !solved;
                ((TextView) findViewById(R.id.btnSolve)).setText(
                        solved ? R.string.solve_perf_back : R.string.solve_perf);
                render();
            }
        });
        render();
    }

    private void pickSubject(boolean arabic) {
        ((TextView) findViewById(R.id.txtArabic)).setTextColor(arabic ? 0xFF0E5E58 : 0xFF7E9A97);
        ((TextView) findViewById(R.id.txtReligion)).setTextColor(arabic ? 0xFF7E9A97 : 0xFF0E5E58);
        findViewById(R.id.underArabic).setVisibility(arabic ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.underReligion).setVisibility(arabic ? View.INVISIBLE : View.VISIBLE);
    }

    private void render() {
        LinearLayout box = (LinearLayout) findViewById(R.id.images);
        box.removeAllViews();
        String[] list = solved ? SOLVED : PLAIN;
        for (int i = 0; i < list.length; i++) {
            final String url = Img.BASE + list[i];
            ImageView iv = new ImageView(this);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = (int) (8 * getResources().getDisplayMetrics().density);
            iv.setLayoutParams(lp);
            iv.setBackgroundColor(0xFFFFFFFF);
            iv.setScaleType(ImageView.ScaleType.FIT_START);
            iv.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(PerfActivity.this, ZoomActivity.class);
                    i.putExtra(ZoomActivity.EXTRA_URL, url);
                    startActivity(i);
                }
            });
            box.addView(iv);
            Img.loadBundled(iv, list[i], url);
        }
    }
}
