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
        // زي ١٢٩٩: صفوف كاملة بكارت لكل مادة (مش شبكة أزرار)
        float d = getResources().getDisplayMetrics().density;
        String[] letters = {"ض", "A", "ح", "ج", "ع", "د", "ف", "ت", "م", "م", "ب", "ت"};
        for (int i = 0; i < SHORT.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.bg_card_mint);
            int pad = (int) (12 * d);
            row.setPadding(pad, pad, pad, pad);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = (int) (10 * d);
            row.setLayoutParams(rlp);

            // مربع ذهبي بحرف المادة (يمين)
            android.widget.FrameLayout gold = new android.widget.FrameLayout(this);
            gold.setBackgroundResource(R.drawable.bg_gold_sq);
            gold.setLayoutParams(new LinearLayout.LayoutParams((int) (44 * d), (int) (44 * d)));
            TextView letter = new TextView(this);
            letter.setText(letters[Math.min(letters.length - 1, i)]);
            letter.setTextSize(18);
            letter.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            letter.setTextColor(0xFFFFFFFF);
            android.widget.FrameLayout.LayoutParams llp = new android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
            llp.gravity = android.view.Gravity.CENTER;
            letter.setLayoutParams(llp);
            gold.addView(letter);
            row.addView(gold);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMarginStart((int) (12 * d));
            col.setLayoutParams(clp);
            TextView nm = new TextView(this);
            nm.setText(SHORT[i]);
            nm.setTextSize(17);
            nm.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            nm.setTextColor(0xFF103330);
            col.addView(nm);
            TextView sp = new TextView(this);
            sp.setText("تخصص");
            sp.setTextSize(11.5f);
            sp.setTypeface(Ui.typeface(this, Ui.W_MED));
            sp.setTextColor(0xFF7E9A97);
            col.addView(sp);
            row.addView(col);

            android.widget.FrameLayout chev = new android.widget.FrameLayout(this);
            chev.setBackgroundResource(R.drawable.bg_circle_soft2);
            chev.setLayoutParams(new LinearLayout.LayoutParams((int) (28 * d), (int) (28 * d)));
            android.widget.ImageView ci = new android.widget.ImageView(this);
            ci.setImageResource(R.drawable.ic_chev_left);
            ci.setImageTintList(android.content.res.ColorStateList.valueOf(0xFF0E9E93));
            android.widget.FrameLayout.LayoutParams cip = new android.widget.FrameLayout.LayoutParams(
                    (int) (14 * d), (int) (14 * d));
            cip.gravity = android.view.Gravity.CENTER;
            ci.setLayoutParams(cip);
            chev.addView(ci);
            row.addView(chev);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Prefs.setSubject(SubjectsActivity.this, idx);
                    startActivity(new Intent(SubjectsActivity.this, GradesActivity.class));
                }
            });
            box.addView(row);
        }
    }
}
