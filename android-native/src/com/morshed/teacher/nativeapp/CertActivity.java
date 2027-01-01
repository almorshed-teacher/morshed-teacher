package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;

/** شهادة التقدير — نفس صفحة ١٢٩٩ (shahada.html) جوّه التطبيق، محتاجة نت */
public class CertActivity extends BaseActivity {
    private static final String URL = "https://morshed-teacher.surge.sh/shahada.html?embed=1";

    private WebView web;
    private ProgressBar spin;
    private View stateBox;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_rasd);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.cert_title);
        ((TextView) findViewById(R.id.pageSub)).setText("اعمل شهادة تقدير لتلميذ واطبعها");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(CertActivity.this, SettingsActivity.class));
            }
        });

        web = (WebView) findViewById(R.id.web);
        spin = (ProgressBar) findViewById(R.id.loadSpin);
        stateBox = findViewById(R.id.stateBox);
        ((TextView) findViewById(R.id.stateTitle)).setText(R.string.book_offline_title);
        ((TextView) findViewById(R.id.stateMsg)).setText(R.string.cert_offline_msg);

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

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                spin.setVisibility(View.GONE);
                if (stateBox.getVisibility() != View.VISIBLE) web.setVisibility(View.VISIBLE);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req != null && req.isForMainFrame()) showOffline();
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onReceivedError(WebView v, int code, String desc, String failingUrl) {
                showOffline();
            }
        });
        findViewById(R.id.btnRetry).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { load(); }
        });
        load();
    }

    private void load() {
        if (!online()) { showOffline(); return; }
        stateBox.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        spin.setVisibility(View.VISIBLE);
        try { web.loadUrl(URL); } catch (Exception e) { showOffline(); }
    }

    private void showOffline() {
        spin.setVisibility(View.GONE);
        web.setVisibility(View.GONE);
        stateBox.setVisibility(View.VISIBLE);
    }

    private boolean online() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        } catch (Exception e) { return true; }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else finish();
    }

    @Override
    protected void onDestroy() {
        try {
            if (web != null) { web.stopLoading(); web.loadUrl("about:blank"); web.destroy(); }
        } catch (Exception e) { }
        web = null;
        super.onDestroy();
    }
}
