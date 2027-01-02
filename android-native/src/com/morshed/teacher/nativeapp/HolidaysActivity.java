package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** الإجازات والعطلات الرسمية — نفس قايمة ١٢٩٩ للعام الدراسي ٢٠٢٦ / ٢٠٢٧ */
public class HolidaysActivity extends BaseActivity {
    private static final String[][] HOL = {
            {"عيد الميلاد المجيد", "٧ يناير · الخميس", ""},
            {"ثورة ٢٥ يناير وعيد الشرطة", "٢٥ يناير · الاثنين", ""},
            {"عيد الفطر المبارك", "٩ مارس · الثلاثاء", "هجري"},
            {"عيد تحرير سيناء", "٢٥ أبريل · الأحد", ""},
            {"عيد العمال", "١ مايو · السبت", ""},
            {"عيد شم النسيم", "٣ مايو · الاثنين", ""},
            {"وقفة عيد الأضحى", "١٥ مايو · السبت", "هجري"},
            {"عيد الأضحى المبارك", "١٦ مايو · الأحد", "هجري"},
            {"رأس السنة الهجرية ١٤٤٩هـ", "٦ يونيو · الأحد", "هجري"},
            {"ثورة ٣٠ يونيو", "٣٠ يونيو · الأربعاء", ""},
            {"ثورة ٢٣ يوليو ١٩٥٢", "٢٣ يوليو · الجمعة", ""},
            {"المولد النبوي الشريف", "١٤ أغسطس · السبت", "هجري"},
            {"عيد القوات المسلحة", "٦ أكتوبر · الأربعاء", ""}
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.holidays_title);
        ((TextView) findViewById(R.id.pageSub)).setText("العام الدراسي ٢٠٢٦ / ٢٠٢٧");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(HolidaysActivity.this, SettingsActivity.class));
            }
        });
        TextView bar = (TextView) findViewById(R.id.yearBar);
        bar.setVisibility(View.VISIBLE);
        bar.setText("إجازات سنة ٢٠٢٧ · متوقعة لحد ما تنزل رسميًا");

        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        for (String[] h : HOL) {
            View row = getLayoutInflater().inflate(R.layout.row_holiday, box, false);
            ((TextView) row.findViewById(R.id.rowName)).setText(h[0]);
            ((TextView) row.findViewById(R.id.rowMeta)).setText(h[1]);
            if (h[2].length() > 0) row.findViewById(R.id.rowPill).setVisibility(View.VISIBLE);
            box.addView(row);
            Ui.fonts(row, this);
        }
        Ui.foot(this, box);
    }
}
