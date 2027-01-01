package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** التحضير اليومي — نفس تبويبات ١٢٩٩ (المحتوى بيتحمّل من السيرفر ولسه مش موصول) */
public class PrepActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_prep);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.prep_tab_day);
        View sub = findViewById(R.id.pageSub);
        if (sub != null) sub.setVisibility(View.GONE);
        ((TextView) findViewById(R.id.weekLabel)).setText(R.string.week_one);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PrepActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.tabPrepDay).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(0); }
        });
        findViewById(R.id.tabPrepNotebook).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(1); }
        });
        findViewById(R.id.tabPrepCover).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(2); }
        });
        select(0);
    }

    /** التبويبات بتشتغل: كل تبويب بيعرض محتواه (زي ١٢٩٩ — المحتوى لسه فاضي) */
    private void select(int which) {
        findViewById(R.id.tabPrepDay).setBackgroundResource(
                which == 0 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        findViewById(R.id.tabPrepNotebook).setBackgroundResource(
                which == 1 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        findViewById(R.id.tabPrepCover).setBackgroundResource(
                which == 2 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        ((TextView) findViewById(R.id.tabPrepDay)).setTextColor(which == 0 ? 0xFFFFFFFF : 0xFF3F6E72);
        ((TextView) findViewById(R.id.tabPrepNotebook)).setTextColor(which == 1 ? 0xFFFFFFFF : 0xFF3F6E72);
        ((TextView) findViewById(R.id.tabPrepCover)).setTextColor(which == 2 ? 0xFFFFFFFF : 0xFF3F6E72);

        android.widget.LinearLayout host = (android.widget.LinearLayout) findViewById(R.id.prepHost);
        host.removeAllViews();
        float dd = getResources().getDisplayMetrics().density;

        // صف أيام الأسبوع — اليوم النشط بخلفية وردية زي ١٢٩٩
        android.widget.LinearLayout days = new android.widget.LinearLayout(this);
        days.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        days.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
        int today = Days.todayIndex(this);
        String[] dn = Days.names(this);
        for (int i = 0; i < dn.length; i++) {
            TextView c = new TextView(this);
            c.setText(Days.name(this, i));
            c.setTextSize(12.5f);
            c.setTypeface(Ui.typeface(this, i == today ? Ui.W_BOLD : Ui.W_MED));
            c.setGravity(android.view.Gravity.CENTER);
            c.setPadding((int) (4 * dd), (int) (9 * dd), (int) (4 * dd), (int) (9 * dd));
            c.setBackgroundResource(i == today ? R.drawable.bg_day_on : R.drawable.bg_day_off);
            c.setTextColor(i == today ? 0xFFC0392B : 0xFF3F6E72);
            android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                    0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.setMarginStart((int) (6 * dd));
            c.setLayoutParams(lp);
            days.addView(c);
        }
        host.addView(days);

        // لينك «تحضير يوم ...»
        TextView link = new TextView(this);
        link.setText(Lang.on(this) ? "Preparation for " + Days.name(this, today < 0 ? 0 : today)
                : "تحضير يوم " + Days.name(this, today < 0 ? 0 : today));
        link.setTextSize(12.5f);
        link.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        link.setTextColor(0xFF2D6BD6);
        link.setPaintFlags(link.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        link.setPadding(0, (int) (12 * dd), 0, (int) (10 * dd));
        host.addView(link);
        String t, m;
        int icon;
        if (which == 0) {
            t = "مفيش تحضير لليوم ده";
            m = "هنضيفه أول ما نجهزه";
            icon = R.drawable.tb_prep;
        } else if (which == 1) {
            t = "نماذج كشكول التحضير للطباعة";
            m = "هنضيفها أول ما نجهزها";
            icon = R.drawable.tb_prep;
        } else {
            t = "نماذج أغلفة دفتر التحضير";
            m = "هنضيفها أول ما نجهزها";
            icon = R.drawable.tb_prep;
        }
        Rows.add(this, host, icon, t, m, false);
        Ui.fonts(host, this);
    }
}
