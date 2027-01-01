package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** اختيار المادة — شبكة أزرار .clsg زي ١٢٩٩ */
public class SubjectsActivity extends BaseActivity {
    /** نفس SUBSHORT بتاع ١٢٩٩ */
    private static final String[] SHORT = {"عربي", "إنجليزي", "رياضيات", "دراسات", "علوم", "دين",
            "فنية", "تكنولوجيا", "مجالات", "موسيقية", "بدنية", "توكاتسو"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(Ui.subjectName(this));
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
        Grid.buttons(this, box, SHORT, Prefs.subject(this), new Grid.OnPick() {
            public void onPick(int i) {
                Prefs.setSubject(SubjectsActivity.this, i);
                startActivity(new Intent(SubjectsActivity.this, GradesActivity.class));
            }
        });
    }
}
