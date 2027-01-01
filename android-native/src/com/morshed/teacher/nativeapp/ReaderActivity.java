package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** قارئ كتب الوزارة من ملف PDF مدمج جوه التطبيق — من غير نت */
public class ReaderActivity extends Activity {
    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_PAGES = "pages";

    private String asset = "ar4-t1-student.pdf";
    private int pages = 154;
    private int page = 1;
    private int gen = 0;
    private int renderWidth = 900;

    private PdfBook book;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Map<Integer, Bitmap> cache = new HashMap<Integer, Bitmap>();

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
        if (in.getStringExtra(EXTRA_ASSET) != null) asset = in.getStringExtra(EXTRA_ASSET);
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

        int dp34 = (int) (34 * getResources().getDisplayMetrics().density);
        renderWidth = Math.min(Math.max(320, getResources().getDisplayMetrics().widthPixels - dp34), 900);

        loading.setText(R.string.reader_preparing);
        error.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openBook(); }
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
                Bitmap cur = cache.get(page);
                if (cur == null) return;
                Intent i = new Intent(ReaderActivity.this, ZoomActivity.class);
                i.putExtra(ZoomActivity.EXTRA_ASSET, asset);
                i.putExtra(ZoomActivity.EXTRA_PAGE, page);
                startActivity(i);
            }
        });

        update();
        openBook();
    }

    /** يفتح الـPDF من assets في الخلفية (أول مرة بينسخه لملف داخلي) */
    private void openBook() {
        error.setVisibility(View.GONE);
        loading.setVisibility(View.VISIBLE);
        loading.setText(R.string.reader_preparing);
        worker.execute(new Runnable() {
            public void run() {
                final PdfBook bk = PdfBook.open(ReaderActivity.this, asset);
                ui.post(new Runnable() {
                    public void run() {
                        if (isFinishing()) {
                            if (bk != null) bk.close();
                            return;
                        }
                        if (bk == null) {
                            loading.setVisibility(View.GONE);
                            error.setVisibility(View.VISIBLE);
                            return;
                        }
                        book = bk;
                        if (bk.pages() > 0) pages = bk.pages();
                        update();
                        go(1);
                    }
                });
            }
        });
    }

    private void go(int n) {
        if (n < 1) n = 1;
        if (n > pages) n = pages;
        page = n;
        final int asked = ++gen;
        final int target = page;
        update();

        Bitmap hit = cache.get(page);
        if (hit != null) {
            img.setImageBitmap(hit);
            loading.setVisibility(View.GONE);
            error.setVisibility(View.GONE);
            prefetch();
            return;
        }

        img.setImageBitmap(null);
        error.setVisibility(View.GONE);
        loading.setText(R.string.loading);
        loading.setVisibility(View.VISIBLE);

        worker.execute(new Runnable() {
            public void run() {
                if (book == null) return;
                final Bitmap bmp = book.render(target - 1, renderWidth);
                ui.post(new Runnable() {
                    public void run() {
                        if (asked != gen || isFinishing()) {
                            if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                            return;
                        }
                        loading.setVisibility(View.GONE);
                        if (bmp == null) {
                            error.setVisibility(View.VISIBLE);
                            return;
                        }
                        cache.put(page, bmp);
                        trimCache();
                        img.setImageBitmap(bmp);
                        prefetch();
                    }
                });
            }
        });
    }

    private void prefetch() {
        final int next = page + 1;
        if (next > pages || cache.containsKey(next)) return;
        final int at = gen;
        worker.execute(new Runnable() {
            public void run() {
                if (book == null) return;
                final Bitmap bmp = book.render(next - 1, renderWidth);
                ui.post(new Runnable() {
                    public void run() {
                        if (at != gen || bmp == null || cache.containsKey(next) || isFinishing()) {
                            if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                            return;
                        }
                        cache.put(next, bmp);
                        trimCache();
                    }
                });
            }
        });
    }

    private void trimCache() {
        List<Integer> drop = new ArrayList<Integer>();
        Iterator<Integer> it = cache.keySet().iterator();
        while (it.hasNext()) {
            int k = it.next();
            if (k < page - 1 || k > page + 1) drop.add(k);
        }
        for (int k : drop) {
            Bitmap b = cache.remove(k);
            if (b != null && !b.isRecycled()) b.recycle();
        }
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

    @Override
    protected void onDestroy() {
        gen++;
        worker.shutdownNow();
        final PdfBook bk = book;
        book = null;
        if (bk != null) {
            new Thread(new Runnable() {
                public void run() { bk.close(); }
            }).start();
        }
        for (Bitmap b : cache.values()) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
        cache.clear();
        super.onDestroy();
    }
}
