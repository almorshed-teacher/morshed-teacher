package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * قارئ كتب الوزارة — نفس قارئ الويب (pdf.js + pdfv.js) من ملفات جوّه التطبيق.
 * لو الكتاب مش مدمج في التطبيق، بيتحمّل أول مرة من السيرفر ويتحفظ، وبعد كده بيفتح من غير نت.
 */
public class ReaderWebActivity extends Activity {
    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_TITLE = "title";

    private static final String BASE = "https://morshed-teacher.surge.sh/books/";

    private LocalServer server;
    private WebView web;
    private View dlBox;
    private ProgressBar dlBar;
    private TextView dlTitle, dlMsg, dlPct, dlRetry;
    private final Handler ui = new Handler(Looper.getMainLooper());

    private String asset = "ar4-t1-student.pdf";
    private volatile boolean downloading = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (getIntent().getStringExtra(EXTRA_ASSET) != null) asset = getIntent().getStringExtra(EXTRA_ASSET);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title == null) title = getString(R.string.book_student_title);

        setContentView(R.layout.activity_reader_web);
        web = (WebView) findViewById(R.id.web);
        dlBox = findViewById(R.id.dlBox);
        dlBar = (ProgressBar) findViewById(R.id.dlBar);
        dlTitle = (TextView) findViewById(R.id.dlTitle);
        dlMsg = (TextView) findViewById(R.id.dlMsg);
        dlPct = (TextView) findViewById(R.id.dlPct);
        dlRetry = (TextView) findViewById(R.id.dlRetry);
        Ui.fonts(findViewById(android.R.id.content), this);

        dlTitle.setText(title);
        dlRetry.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { start(); }
        });
        findViewById(R.id.dlBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setLoadWithOverviewMode(false);
        s.setUseWideViewPort(false);
        s.setTextZoom(100);
        web.setBackgroundColor(0xFFE9EEF3);
        web.addJavascriptInterface(new Bridge(), "Android");

        start();
    }

    /** الكتاب موجود على الجهاز؟ يفتح على طول. مش موجود؟ بيتحمّل أول مرة. */
    private void start() {
        File f = new File(new File(getFilesDir(), "books"), asset);
        if (f.exists() && f.length() > 100000) {
            openReader();
            return;
        }
        download();
    }

    private void download() {
        if (downloading) return;
        downloading = true;
        dlBox.setVisibility(View.VISIBLE);
        web.setVisibility(View.GONE);
        dlRetry.setVisibility(View.GONE);
        dlTitle.setText(getString(R.string.book_dl_title));
        dlMsg.setText(R.string.book_dl_msg);
        dlBar.setVisibility(View.VISIBLE);
        dlPct.setVisibility(View.VISIBLE);
        dlBar.setProgress(0);
        dlPct.setText(Ui.ar("0") + "٪");

        new Thread(new Runnable() {
            public void run() {
                File dir = new File(getFilesDir(), "books");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, asset);
                File tmp = new File(dir, asset + ".part");
                HttpURLConnection c = null;
                InputStream in = null;
                FileOutputStream fos = null;
                try {
                    URL u = new URL(BASE + asset);
                    c = (HttpURLConnection) u.openConnection();
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(60000);
                    c.setInstanceFollowRedirects(true);
                    c.connect();
                    int code = c.getResponseCode();
                    if (code != 200 && code != 206) throw new Exception("http " + code);
                    long total = c.getContentLength();
                    in = c.getInputStream();
                    fos = new FileOutputStream(tmp);
                    byte[] buf = new byte[1 << 16];
                    int n;
                    long done = 0;
                    int last = -1;
                    while ((n = in.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                        done += n;
                        if (total > 0) {
                            final int pct = (int) (done * 100 / total);
                            if (pct != last) {
                                last = pct;
                                ui.post(new Runnable() {
                                    public void run() {
                                        dlBar.setProgress(pct);
                                        dlPct.setText(Ui.ar("" + pct) + "٪");
                                    }
                                });
                            }
                        }
                    }
                    fos.flush();
                    fos.close();
                    fos = null;
                    in.close();
                    in = null;
                    if (out.exists()) out.delete();
                    if (!tmp.renameTo(out)) throw new Exception("rename");
                    downloading = false;
                    ui.post(new Runnable() {
                        public void run() {
                            dlBox.setVisibility(View.GONE);
                            openReader();
                        }
                    });
                } catch (Exception e) {
                    downloading = false;
                    try { if (fos != null) fos.close(); } catch (Exception e2) { }
                    try { if (in != null) in.close(); } catch (Exception e2) { }
                    try { if (c != null) c.disconnect(); } catch (Exception e2) { }
                    tmp.delete();
                    ui.post(new Runnable() {
                        public void run() { failed(); }
                    });
                }
            }
        }).start();
    }

    private void failed() {
        dlTitle.setText(getString(R.string.book_dl_fail_title));
        dlMsg.setText(getString(R.string.book_dl_fail_msg));
        dlBar.setVisibility(View.GONE);
        dlPct.setVisibility(View.GONE);
        dlRetry.setVisibility(View.VISIBLE);
    }

    private void openReader() {
        if (server == null) {
            try {
                server = new LocalServer(this);
            } catch (Exception e) {
                dlTitle.setText(getString(R.string.book_dl_fail_title));
                dlMsg.setText(getString(R.string.book_dl_fail_msg));
                dlRetry.setVisibility(View.VISIBLE);
                return;
            }
        }
        dlBox.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title == null) title = getString(R.string.book_student_title);
        String url = "http://127.0.0.1:" + server.port() + "/reader.html?pdf="
                + Uri.encode("book/" + asset) + "&title=" + Uri.encode(title);
        web.loadUrl(url);
    }

    public class Bridge {
        @JavascriptInterface
        public void close() {
            runOnUiThread(new Runnable() {
                public void run() { finish(); }
            });
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    @Override
    protected void onDestroy() {
        try {
            if (web != null) {
                web.stopLoading();
                web.loadUrl("about:blank");
                web.destroy();
            }
        } catch (Exception e) { }
        web = null;
        if (server != null) server.stop();
        super.onDestroy();
    }
}
