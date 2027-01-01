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
