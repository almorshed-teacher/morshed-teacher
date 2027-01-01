package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** اختيار الصف — زي ١٢٩٩ */
public class GradesActivity extends BaseActivity {
    private static final String[] AR = {"", "١", "٢", "٣", "٤", "٥", "٦"};
    private static final String[] NAME = {"", "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_grades);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(Ui.subjectName(this));
        ((TextView) findViewById(R.id.pageSub)).setText(Lang.on(this) ? Ui.stageName(this) + " · pick the grade" : "المرحلة " + Ui.stageName(this) + " · اختر الصف");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(GradesActivity.this, SettingsActivity.class));
            }
        });

        LinearLayout box = (LinearLayout) findViewById(R.id.gridBox);
        int max = Prefs.stage(this) == 2 ? 3 : 6;
        for (int g = 1; g <= max; g++) {
            final int grade = g;
            View row = LayoutInflater.from(this).inflate(R.layout.row_grade, box, false);
            ((TextView) row.findViewById(R.id.gTile)).setText(Lang.on(GradesActivity.this) ? String.valueOf(g) : AR[g]);
            ((TextView) row.findViewById(R.id.gName)).setText(Lang.on(GradesActivity.this) ? "Grade " + Lang.t(GradesActivity.this, NAME[g]) : "الصف " + NAME[g]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            row.setLayoutParams(lp);
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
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
                    Intent i = new Intent(GradesActivity.this, HomeActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(i);
                    finish();
                }
            });
            box.addView(row);
            Ui.fonts(row, this);
        }
    }
}
