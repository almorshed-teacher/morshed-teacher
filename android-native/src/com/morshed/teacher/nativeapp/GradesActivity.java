package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** اختيار الصف — شبكة أزرار .clsg زي ١٢٩٩ */
public class GradesActivity extends BaseActivity {
    private static final String[] NAME = {"الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(Ui.subjectName(this));
        ((TextView) findViewById(R.id.pageSub)).setText(Lang.on(this)
                ? Ui.stageName(this) + " · pick the grade"
                : "المرحلة " + Ui.stageName(this) + " · اختر الصف");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(GradesActivity.this, SettingsActivity.class));
            }
        });

        int max = Prefs.stage(this) == 2 ? 3 : 6;
        final String[] labels = new String[max];
        for (int i = 0; i < max; i++) labels[i] = Lang.t(this, NAME[i]);
        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        int sel = Prefs.grade(this) - 1;
        Grid.buttons(this, box, labels, sel, new Grid.OnPick() {
            public void onPick(int i) {
                int grade = i + 1;
                Prefs.setGrade(GradesActivity.this, grade);
                int edit = Prefs.editClass(GradesActivity.this);
                if (edit >= 0) {
                    Prefs.replaceClass(GradesActivity.this, edit,
                            Prefs.stage(GradesActivity.this),
                            Prefs.subject(GradesActivity.this), grade);
                    Prefs.setEditClass(GradesActivity.this, -1);
                } else {
                    Prefs.addClass(GradesActivity.this, Prefs.stage(GradesActivity.this),
                            Prefs.subject(GradesActivity.this), grade);
                }
                Sync.background(GradesActivity.this);
                Intent i2 = new Intent(GradesActivity.this, HomeActivity.class);
                i2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i2);
                finish();
            }
        });
    }
}
