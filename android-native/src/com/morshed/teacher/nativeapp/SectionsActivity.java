package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** «الكل» — أقسام المادة زي شاشة ١٢٩٩ */
public class SectionsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.sections_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SectionsActivity.this, SettingsActivity.class));
            }
        });

        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        row(box, R.drawable.tb_dist, "توزيعة المنهج", "توزيعة الوزارة وتوزيعة المرشد", DistActivity.class);
        row(box, R.drawable.tb_prep, "التحضير", "التحضير اليومي ونماذج الدفتر", PrepActivity.class);
        row(box, R.drawable.tb_perf, "الأداءات اليومية", "أداءات الأسبوع وحلولها", PerfActivity.class);
        row(box, R.drawable.tb_assess, "التقييم الأسبوعي", "تقييم الأسبوع وحلوله", AssessActivity.class);
        row(box, R.drawable.tb_rasd, "سجلات الرصد", "الدرجات والمواظبة", RasdActivity.class);

        View packet = Rows.add(this, box, R.drawable.ic_book, "ملزمة المرشد", "ملزمة الترم — طلب على واتساب", true);
        packet.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SectionsActivity.this, PacketActivity.class));
            }
        });
        View radio = Rows.add(this, box, R.drawable.ic_mic, "الإذاعة المدرسية", "قسم اللغة العربية", true);
        radio.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SectionsActivity.this, RadioActivity.class)); }
        });
    }

    private void row(LinearLayout box, int icon, String name, String meta, final Class<?> target) {
        View r = Rows.add(this, box, icon, name, meta, true);
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SectionsActivity.this, target)); }
        });
    }
}
