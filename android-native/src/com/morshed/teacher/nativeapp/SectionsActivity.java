package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** «الكل» — أقسام المادة زي شاشة ١٢٩٩: اختيار الترم + عنوان الأقسام + الأقسام + الإجازات */
public class SectionsActivity extends BaseActivity {
    private LinearLayout box;
    private TextView t1, t2;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(Ui.subjectName(this));
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SectionsActivity.this, SettingsActivity.class));
            }
        });
        box = (LinearLayout) findViewById(R.id.listBox);
        build();
    }

    private void build() {
        box.removeAllViews();
        float d = getResources().getDisplayMetrics().density;

        LinearLayout terms = new LinearLayout(this);
        terms.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = (int) (26 * d);
        terms.setLayoutParams(tlp);
        t1 = termBtn(getString(R.string.term_first), 1);
        t2 = termBtn(getString(R.string.term_second), 2);
        terms.addView(t1);
        terms.addView(t2);
        box.addView(terms);
        paintTerms();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, (int) (10 * d));
        TextView ht = new TextView(this);
        ht.setText(R.string.sec_sections);
        ht.setTextSize(15);
        ht.setTextColor(0xFF0E2E36);
        ht.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        head.addView(ht, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView hc = new TextView(this);
        hc.setText(Lang.on(this) ? "7 sections" : Ui.ar("7") + " أقسام");
        hc.setTextSize(11.5f);
        hc.setTextColor(0xFF3F6E72);
        head.addView(hc);
        box.addView(head);

        row(R.drawable.tb_dist, getString(R.string.t_dist), getString(R.string.sec_dist_meta), DistActivity.class);
        row(R.drawable.tb_prep, getString(R.string.t_prep), getString(R.string.sec_prep_meta), PrepActivity.class);
        row(R.drawable.tb_perf, getString(R.string.t_perf), getString(R.string.sec_perf_meta), PerfActivity.class);
        row(R.drawable.tb_assess, getString(R.string.t_assess), getString(R.string.sec_assess_meta), AssessActivity.class);
        row(R.drawable.tb_rasd, getString(R.string.t_rasd), getString(R.string.sec_rasd_meta), RasdActivity.class);
        row(R.drawable.tb_molzma, getString(R.string.packet_title), "", PacketActivity.class);
        row(R.drawable.tb_holidays, getString(R.string.holidays_title), getString(R.string.year_2627), HolidaysActivity.class);

        Ui.fonts(box, this);
        refreshLang(box);
    }

    private TextView termBtn(String label, final int term) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(13.5f);
        t.setGravity(Gravity.CENTER);
        int pad = (int) (10 * getResources().getDisplayMetrics().density);
        t.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd((int) (10 * getResources().getDisplayMetrics().density));
        t.setLayoutParams(lp);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setTerm(SectionsActivity.this, term);
                paintTerms();
            }
        });
        return t;
    }

    private void paintTerms() {
        int cur = Prefs.term(this);
        style(t1, cur == 1);
        style(t2, cur == 2);
    }

    private void style(TextView t, boolean on) {
        if (t == null) return;
        t.setBackgroundResource(on ? R.drawable.bg_chip_ok : R.drawable.bg_chip_off);
        t.setTextColor(on ? 0xFFFFFFFF : 0xFF3F6E72);
    }

    private void row(int icon, String name, String meta, final Class<?> target) {
        View r = Rows.add(this, box, icon, name, meta, true);
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SectionsActivity.this, target)); }
        });
    }
}
