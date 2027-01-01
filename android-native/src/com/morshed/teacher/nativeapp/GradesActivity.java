package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** اختيار الصف — زي ١٢٩٩ */
public class GradesActivity extends Activity {
    private static final String[] AR = {"", "١", "٢", "٣", "٤", "٥", "٦"};
    private static final String[] NAME = {"", "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_grades);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(Ui.subjectName(this));
        ((TextView) findViewById(R.id.pageSub)).setText("المرحلة " + Ui.stageName(this) + " · اختر الصف");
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
            ((TextView) row.findViewById(R.id.gTile)).setText(AR[g]);
            ((TextView) row.findViewById(R.id.gName)).setText("الصف " + NAME[g]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
            row.setLayoutParams(lp);
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Prefs.setGrade(GradesActivity.this, grade);
                    Prefs.addClass(GradesActivity.this, Prefs.stage(GradesActivity.this),
                            Prefs.subject(GradesActivity.this), grade);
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
