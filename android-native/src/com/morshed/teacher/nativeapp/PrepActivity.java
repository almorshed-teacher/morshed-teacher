package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** التحضير اليومي — نفس تبويبات ١٢٩٩ (المحتوى بيتحمّل من السيرفر ولسه مش موصول) */
public class PrepActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_prep);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.prep_tab_day);
        ((TextView) findViewById(R.id.pageSub)).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.weekLabel)).setText(R.string.week_one);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PrepActivity.this, SettingsActivity.class));
            }
        });
        View.OnClickListener tab = new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(PrepActivity.this, getString(R.string.soon)); }
        };
        findViewById(R.id.tabPrepDay).setOnClickListener(tab);
        findViewById(R.id.tabPrepNotebook).setOnClickListener(tab);
        findViewById(R.id.tabPrepCover).setOnClickListener(tab);
    }
}
