package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** كتب الوزارة — نفس قايمة ١٢٩٩: قارئ داخلي للعربي، وPDF خارجي لباقي المواد */
public class BooksActivity extends BaseActivity {

    /** الكتب اللي ليها قارئ داخلي (نفس BOOKS في ١٢٩٩) */
    static final String[] KEYS = {"ar4t1", "ar4t1a", "ar4t2"};
    static final int[] PAGES = {154, 74, 144};

    static final String[][] AR_T1 = {
            {"k:ar4t1", "كتاب الطالب — الترم الأول", "٢٠٢٦/٢٠٢٧ · ١٥٤ صفحة · قارئ داخلي"},
            {"k:ar4t1a", "كتاب الأداءات والتقييمات — الترم الأول", "٢٠٢٦/٢٠٢٧ · ٧٤ صفحة · قارئ داخلي"}
    };
    static final String[][] AR_T2 = {
            {"k:ar4t2", "كتاب الطالب — الترم الثاني", "٢٠٢٦/٢٠٢٧ · ١٤٤ صفحة · قارئ داخلي"},
            {"", "كتاب الأداءات والتقييمات — الترم الثاني", "لسه مش متحمّل"}
    };
    static final String B = "https://elearnningcontent.blob.core.windows.net/elearnningcontent/2026_2027/Primary/Primary4/Term1/";
    static final String[][] EXT = {
            {B + "StudentBook/English_language_prim4_t1.pdf", "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ١٢١ صفحة"},
            {B + "Book_of_Performance_and_Evaluations/English_prim4_t1_Assmt.pdf", "كتاب الأداءات والتقييمات — الترم الأول", "وزارة التربية والتعليم · ٦٦ صفحة"},
            {B + "StudentBook/Math_Ar_prim4_t1.pdf", "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ١٣٦ صفحة"},
            {B + "Book_of_Performance_and_Evaluations/Math_ar_prim4_t1_Assmt.pdf", "كتاب الأداءات والتقييمات — الترم الأول", "وزارة التربية والتعليم · ٧٤ صفحة"},
            {B + "StudentBook/Social_studies_prim4_t1.pdf", "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ١١٤ صفحة"},
            {B + "Book_of_Performance_and_Evaluations/Social_studies_prim4_t1_Assmt.pdf", "كتاب الأداءات والتقييمات — الترم الأول", "وزارة التربية والتعليم · ٦٤ صفحة"},
            {B + "StudentBook/Science_Ar_prim4_t1.pdf", "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ١٠٦ صفحة"},
            {B + "Book_of_Performance_and_Evaluations/Science_AR_prim4_t1_Assmt.pdf", "كتاب الأداءات والتقييمات — الترم الأول", "وزارة التربية والتعليم · ٦٤ صفحة"},
            {B + "StudentBook/Islamic_religion_prim4_t1.pdf", "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ٩٨ صفحة"}
    };
    static final String P3_EN = "https://elearnningcontent.blob.core.windows.net/elearnningcontent/2026_2027/Primary/Primary3/Term1/StudentBook/English_language_prim3_t1.pdf";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_books);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.books_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(BooksActivity.this, SettingsActivity.class)); }
        });

        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        int stage = Prefs.stage(this), sub = Prefs.subject(this), grade = Prefs.grade(this), term = Prefs.term(this);

        if (stage != 1) {
            soon(box, getString(R.string.books_stage2));
        } else if (grade != 3 && grade != 4) {
            soon(box, getString(R.string.books_soon));
        } else if (term == 2) {
            if (sub == 0) rows(box, AR_T2);
            else soon(box, getString(R.string.books_soon));
        } else if (grade == 3) {
            if (sub == 1) row(box, P3_EN, "كتاب الطالب — الترم الأول", "وزارة التربية والتعليم · ٢٠٢٦/٢٠٢٧");
            else soon(box, getString(R.string.books_soon));
        } else if (sub == 0) {
            rows(box, AR_T1);
        } else if (sub == 5) {
            row(box, EXT[8][0], EXT[8][1], EXT[8][2]);
        } else if (sub >= 1 && sub <= 4) {
            int i = (sub - 1) * 2;
            row(box, EXT[i][0], EXT[i][1], EXT[i][2]);
            row(box, EXT[i + 1][0], EXT[i + 1][1], EXT[i + 1][2]);
        } else {
            soon(box, getString(R.string.books_soon));
        }
        Ui.foot(this, box);
    }

    private void soon(LinearLayout box, String title) {
        View r = Rows.add(this, box, R.drawable.tb_books, title, getString(R.string.books_soon), false);
        r.setClickable(false);
    }

    private void rows(LinearLayout box, String[][] list) {
        for (String[] it : list) row(box, it[0], it[1], it[2]);
    }

    private void row(LinearLayout box, final String target, String title, String meta) {
        View r = Rows.add(this, box, R.drawable.tb_books, title, meta, target.length() > 0);
        // زي ١٢٩٩: مربع ذهبي ٤٤×٤٤ بأيقونة بيضا + سهم في دايرة فاتحة على الشمال
        int d = (int) getResources().getDisplayMetrics().density;
        android.widget.ImageView ic = (android.widget.ImageView) r.findViewById(R.id.rowIcon);
        if (ic != null) {
            ic.setLayoutParams(new LinearLayout.LayoutParams(44 * d, 44 * d));
            ic.setBackgroundResource(R.drawable.bg_gold_sq);
            ic.setPadding(11 * d, 11 * d, 11 * d, 11 * d);
            ic.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        }
        TextView nm = (TextView) r.findViewById(R.id.rowName);
        if (nm != null) nm.setMaxLines(2);
        android.widget.ImageView go = (android.widget.ImageView) r.findViewById(R.id.rowGo);
        if (go != null && target.length() > 0) {
            go.setVisibility(View.VISIBLE);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(30 * d, 30 * d);
            glp.setMarginStart(8 * d);
            go.setLayoutParams(glp);
            go.setBackgroundResource(R.drawable.bg_circle_soft2);
            go.setPadding(8 * d, 8 * d, 8 * d, 8 * d);
            go.setImageTintList(android.content.res.ColorStateList.valueOf(0xFF0E9E93));
        }
        if (target.length() == 0) return;
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (target.startsWith("k:")) {
                    Intent i = new Intent(BooksActivity.this, ReaderActivity.class);
                    i.putExtra("book", target.substring(2));
                    startActivity(i);
                } else {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(target))); }
                    catch (Exception e) { Ui.toast(BooksActivity.this, getString(R.string.soon)); }
                }
            }
        });
    }

    /** اسم الكتاب من مفتاحه (للـهيدر في القارئ) */
    static String titleOf(String key) {
        String tag = "k:" + key;
        for (String[] it : AR_T1) if (it[0].equals(tag)) return it[1];
        for (String[] it : AR_T2) if (it[0].equals(tag)) return it[1];
        return "";
    }

    static int pagesOf(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return PAGES[i];
        return 0;
    }
}
