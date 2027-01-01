package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** الإذاعة المدرسية — قسم اللغة العربية (المحتوى لسه زي ١٢٩٩: فاضي) */
public class RadioActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.radio_title);
        ((TextView) findViewById(R.id.pageSub)).setText("قسم اللغة العربية");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(RadioActivity.this, SettingsActivity.class));
            }
        });
        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        Rows.add(this, box, R.drawable.ic_mic, "لسه فاضية", "هنضيف الإذاعة أول ما نجهزها", false);
    }
}
