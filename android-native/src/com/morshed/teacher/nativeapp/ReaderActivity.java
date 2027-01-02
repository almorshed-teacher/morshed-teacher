package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/** قارئ كتب الوزارة — صفحة صفحة زي ١٢٩٩: صور من السيرفر + السابق/التالي + شريط تقدم */
public class ReaderActivity extends BaseActivity {
    private String book = "ar4t1";
    private int pages = 154, page = 1;
    private ImageView img;
    private TextView label;
    private View prog;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_reader);
        Ui.fonts(findViewById(android.R.id.content), this);

        book = getIntent().getStringExtra("book");
        if (book == null) book = "ar4t1";
        pages = BooksActivity.pagesOf(book);
        if (pages <= 0) { pages = 1; }

        img = (ImageView) findViewById(R.id.pageImg);
        label = (TextView) findViewById(R.id.pageLabel);
        prog = findViewById(R.id.prog);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(ReaderActivity.this, SettingsActivity.class)); }
        });
        findViewById(R.id.btnPrev).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(-1); }
        });
        findViewById(R.id.btnNext).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(1); }
        });
        img.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(ReaderActivity.this, ZoomActivity.class);
                i.putExtra("url", url(page));
                startActivity(i);
            }
        });
        show();
    }

    private String url(int n) {
        return Img.BASE + "books/" + book + "/" + (n < 10 ? "00" : n < 100 ? "0" : "") + n + ".jpg";
    }

    private void go(int d) {
        int n = page + d;
        if (n < 1 || n > pages) return;
        page = n;
        show();
    }

    private void show() {
        TextView title = (TextView) findViewById(R.id.pageTitle);
        TextView sub = (TextView) findViewById(R.id.pageSub);
        // زي ١٢٩٩: اسم الكتاب في الهيدر + «الصفحة ١ من ١٥٤» تحته
        String name = BooksActivity.titleOf(book);
        if (name.length() == 0) name = getString(R.string.books_title);
        title.setText(name + " ٢٠٢٦/٢٠٢٧");
        sub.setText(getString(R.string.reader_page_of, ar(page), ar(pages)));
        label.setText(getString(R.string.reader_page_of, ar(page), ar(pages)));

        final String cur = url(page);
        Img.load(img, cur);
        if (page < pages) Img.prefetch(url(page + 1));

        try {
            int w = getResources().getDisplayMetrics().widthPixels - dp(24);
            float pct = Math.max(0.02f, (float) page / (float) pages);
            prog.getLayoutParams().width = Math.max(dp(10), Math.round(w * pct));
            prog.requestLayout();
        } catch (Exception e) { }

        findViewById(R.id.btnPrev).setEnabled(page > 1);
        findViewById(R.id.btnNext).setEnabled(page < pages);
        findViewById(R.id.btnPrev).setAlpha(page > 1 ? 1f : 0.45f);
        findViewById(R.id.btnNext).setAlpha(page < pages ? 1f : 0.45f);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** أرقام عربية-هندية زي ١٢٩٩ */
    static String ar(int n) {
        String s = String.valueOf(n);
        StringBuilder o = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            o.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        }
        return o.toString();
    }
}
