package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/** قارئ كتب الوزارة — صفحة صفحة زي النسخة الحية */
public class ReaderActivity extends Activity {
    public static final String EXTRA_DIR = "dir";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_PAGES = "pages";

    private String dir = "ar4t1";
    private int pages = 154;
    private int page = 1;
    private ImageView img;
    private TextView counter;
    private TextView btnPrev;
    private TextView btnNext;
    private View progFill;
    private FrameLayout track;
    private TextView loading;
    private TextView error;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_reader);
        Ui.fonts(findViewById(android.R.id.content), this);

        Intent in = getIntent();
        dir = in.getStringExtra(EXTRA_DIR) == null ? dir : in.getStringExtra(EXTRA_DIR);
        pages = in.getIntExtra(EXTRA_PAGES, pages);
        String title = in.getStringExtra(EXTRA_TITLE);
        if (title == null) title = getString(R.string.book_student_title);
        ((TextView) findViewById(R.id.pageTitle)).setText(title);

        img = (ImageView) findViewById(R.id.pageImage);
        counter = (TextView) findViewById(R.id.pageCounter);
        btnPrev = (TextView) findViewById(R.id.btnPrev);
        btnNext = (TextView) findViewById(R.id.btnNext);
        progFill = findViewById(R.id.progFill);
        track = (FrameLayout) findViewById(R.id.progTrack);
        loading = (TextView) findViewById(R.id.pageLoading);
        error = (TextView) findViewById(R.id.pageError);
        error.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(page); }
        });

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ReaderActivity.this, SettingsActivity.class));
            }
        });
        btnPrev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(page - 1); }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(page + 1); }
        });
        img.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(ReaderActivity.this, ZoomActivity.class);
                i.putExtra(ZoomActivity.EXTRA_URL, url(page));
                startActivity(i);
            }
        });

        go(1);
    }

    private static String pg3(int n) {
        return (n < 10 ? "00" : n < 100 ? "0" : "") + n;
    }

    private String url(int n) {
        return Img.BASE + "books/" + dir + "/" + pg3(n) + ".jpg";
    }

    private void go(int n) {
        if (n < 1) n = 1;
        if (n > pages) n = pages;
        page = n;
        img.setImageBitmap(null);
        error.setVisibility(View.GONE);
        loading.setVisibility(View.VISIBLE);
        final int asked = page;
        Img.load(img, url(page), true, new Img.Cb() {
            public void done(boolean ok) {
                if (asked != page) return;
                loading.setVisibility(View.GONE);
                error.setVisibility(ok ? View.GONE : View.VISIBLE);
            }
        });
        if (page < pages) Img.prefetch(url(page + 1));
        update();
    }

    private void update() {
        counter.setText(getString(R.string.page_of, Ui.ar("" + page), Ui.ar("" + pages)));
        btnPrev.setAlpha(page <= 1 ? 0.42f : 1f);
        btnNext.setAlpha(page >= pages ? 0.42f : 1f);
        final int pct = Math.max(2, Math.round(page * 100f / pages));
        track.post(new Runnable() {
            public void run() {
                int w = track.getWidth();
                progFill.getLayoutParams().width = (int) (w * pct / 100f);
                progFill.requestLayout();
            }
        });
    }
}
