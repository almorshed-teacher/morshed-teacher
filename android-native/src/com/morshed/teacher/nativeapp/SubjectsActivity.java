package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** اختيار المادة — زي ١٢٩٩ */
public class SubjectsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText("المرحلة " + Ui.stageName(this));
        ((TextView) findViewById(R.id.pageSub)).setText(R.string.pick_subject_sub);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SubjectsActivity.this, SettingsActivity.class));
            }
        });

        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        for (int i = 0; i < Ui.SUBJECTS.length; i++) {
            final int idx = i;
            boolean mine = i == 0 || i == 5;
            View r = Rows.add(this, box, R.drawable.ic_book_green, Ui.SUBJECTS[i],
                    mine ? "تخصصك" : "", true);
            r.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Prefs.setSubject(SubjectsActivity.this, idx);
                    startActivity(new Intent(SubjectsActivity.this, GradesActivity.class));
                }
            });
        }
    }
}
