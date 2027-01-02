package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** طلب الملزمة — نفس بيانات ١٢٩٩، والطلب بيتبعت على واتساب */
public class RequestActivity extends BaseActivity {
    /** نفس رقم واتساب التطبيق (الرقم اللي في شاشة الطلب وفي «راسلنا») */
    private static final String WA = "201212100188";
    private static final String PHONE1 = "01153678291";
    private static final String PHONE2 = "01212100188";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_request);
        Ui.fonts(findViewById(android.R.id.content), this);
        Ui.footAtEnd(this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.req_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(RequestActivity.this, SettingsActivity.class));
            }
        });

        LinearLayout info = (LinearLayout) findViewById(R.id.reqInfo);
        infoRow(info, getString(R.string.label_subject), Ui.subjectName(this));
        infoRow(info, getString(R.string.label_grade), (Lang.on(this) ? "Grade " : "الصف ") + Ui.gradeName(this) + " " + Ui.stageName(this));
        infoRow(info, getString(R.string.label_term), (Lang.on(this) ? "Term " : "الترم ") + Ui.termName(this));

        LinearLayout ch = (LinearLayout) findViewById(R.id.reqChannels);
        channelRow(ch, R.drawable.bg_sq_wa, R.drawable.ic_wa, getString(R.string.ch_wa), new View.OnClickListener() {
            public void onClick(View v) { sendWhatsapp(); }
        });
        // زي ١٢٩٩ بالظبط: القنوات دي بتقول «هيتم الربط» — مفيش لينك مخترع
        channelRow(ch, R.drawable.bg_sq_tg, R.drawable.ic_tg, getString(R.string.ch_tg), new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(RequestActivity.this, getString(R.string.tg_will_link)); }
        });
        channelRow(ch, R.drawable.bg_sq_ms, R.drawable.ic_ms, getString(R.string.ch_ms), new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(RequestActivity.this, getString(R.string.ms_will_link)); }
        });

        LinearLayout ph = (LinearLayout) findViewById(R.id.reqPhones);
        phoneRow(ph, PHONE1);
        phoneRow(ph, PHONE2);

        findViewById(R.id.reqSend).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { sendWhatsapp(); }
        });
    }

    /** صف قناة زي .ct في ١٢٩٩: مربع ٤٦ بلون القناة + الأيقونة البيضا + الاسم + سهم */
    private void channelRow(LinearLayout box, int sqBg, int icon, String label, View.OnClickListener l) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_ct);
        row.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = (int) (12 * d);
        row.setLayoutParams(rlp);

        FrameLayout sq = new FrameLayout(this);
        sq.setBackgroundResource(sqBg);
        sq.setLayoutParams(new LinearLayout.LayoutParams((int) (46 * d), (int) (46 * d)));
        ImageView ic = new ImageView(this);
        ic.setImageResource(icon);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams((int) (26 * d), (int) (26 * d));
        ilp.gravity = android.view.Gravity.CENTER;
        sq.addView(ic, ilp);
        row.addView(sq);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(15.5f);
        tv.setTextColor(0xFF0E2E36);
        tv.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginStart((int) (12 * d));
        row.addView(tv, tlp);

        ImageView go = new ImageView(this);
        go.setImageResource(R.drawable.ic_chev_left);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams((int) (18 * d), (int) (18 * d));
        row.addView(go, glp);

        row.setOnClickListener(l);
        box.addView(row);
    }

    private void tint(View row, int color) {
        try {
            ((android.widget.ImageView) row.findViewById(R.id.rowIcon)).setColorFilter(color);
        } catch (Exception e) { }
    }

    private void infoRow(LinearLayout box, String k, String v) {
        View row = LayoutInflater.from(this).inflate(R.layout.row_info, box, false);
        ((TextView) row.findViewById(R.id.infoKey)).setText(k);
        ((TextView) row.findViewById(R.id.infoVal)).setText(v);
        box.addView(row);
        Ui.fonts(row, this);
    }

    private void phoneRow(LinearLayout box, final String num) {
        View row = Rows.add(this, box, R.drawable.ic_nav_chat, num, "", true);
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try { startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + num))); }
                catch (Exception e) { }
            }
        });
    }

    private void sendWhatsapp() {
        String name = "";
        try {
            name = ((EditText) findViewById(R.id.reqName)).getText().toString().trim();
        } catch (Exception e) { }
        String msg = Lang.on(this)
                ? "Morshed booklet request\nName: " + (name.length() > 0 ? name : "—")
                  + "\nSubject: " + Ui.subjectName(this)
                  + "\nGrade: " + Ui.gradeName(this) + " " + Ui.stageName(this)
                  + "\nTerm: " + Ui.termName(this)
                : "طلب ملزمة المرشد\n"
                  + "الاسم: " + (name.length() > 0 ? name : "—") + "\n"
                  + "المادة: " + Ui.subjectName(this) + "\n"
                  + "الصف: " + Ui.gradeName(this) + " " + Ui.stageName(this) + "\n"
                  + "الترم: " + Ui.termName(this);
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + WA + "?text=" + Uri.encode(msg)));
            startActivity(i);
        } catch (Exception e) {
            Ui.toast(this, getString(R.string.soon));
        }
    }
}
