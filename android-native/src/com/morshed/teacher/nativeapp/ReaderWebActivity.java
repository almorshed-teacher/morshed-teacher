package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

/** قارئ كتب الوزارة — نفس قارئ الويب (pdf.js + pdfv.js) بس من ملفات جوّه التطبيق، من غير نت */
public class ReaderWebActivity extends Activity {
    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_TITLE = "title";

    private LocalServer server;
    private WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String asset = getIntent().getStringExtra(EXTRA_ASSET);
        if (asset == null) asset = "ar4-t1-student.pdf";
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title == null) title = getString(R.string.book_student_title);

        try {
            server = new LocalServer(this);
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أفتح القارئ");
            finish();
            return;
        }

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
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
        setContentView(web);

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
