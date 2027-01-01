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

/** سجلات الرصد — أداة الرصد بتفتح جوّه التطبيق، ومعاها حالة «مفيش نت» واضحة */
public class RasdActivity extends BaseActivity {
    private static final String URL = "https://morshed-rasd.surge.sh/rasd.html";

    private WebView web;
    private ProgressBar spin;
    private View stateBox;
    private TextView stateTitle, stateMsg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_rasd);
        findViewById(R.id.headerBox).setVisibility(View.GONE);
        Ui.fonts(findViewById(android.R.id.content), this);

        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.rasd_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(RasdActivity.this, SettingsActivity.class));
            }
        });

        web = (WebView) findViewById(R.id.web);
        spin = (ProgressBar) findViewById(R.id.loadSpin);
        stateBox = findViewById(R.id.stateBox);
        stateTitle = (TextView) findViewById(R.id.stateTitle);
        stateMsg = (TextView) findViewById(R.id.stateMsg);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setBuiltInZoomControls(false);
        s.setSupportZoom(false);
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
                if (req != null && req.isForMainFrame()) showOffline(getString(R.string.rasd_offline_title),
                        getString(R.string.rasd_offline_msg));
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onReceivedError(WebView v, int code, String desc, String failingUrl) {
                showOffline(getString(R.string.rasd_offline_title), getString(R.string.rasd_offline_msg));
            }
        });

        findViewById(R.id.btnRetry).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { load(); }
        });

        load();
    }

    private void load() {
        if (!online()) {
            showOffline(getString(R.string.rasd_offline_title), getString(R.string.rasd_offline_msg));
            return;
        }
        stateBox.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        spin.setVisibility(View.VISIBLE);
        try {
            web.loadUrl(URL);
        } catch (Exception e) {
            showOffline(getString(R.string.rasd_offline_title), getString(R.string.rasd_offline_msg));
        }
    }

    private void showOffline(String title, String msg) {
        spin.setVisibility(View.GONE);
        web.setVisibility(View.GONE);
        stateBox.setVisibility(View.VISIBLE);
        stateTitle.setText(title);
        stateMsg.setText(msg);
    }

    private boolean online() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else finish();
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
        super.onDestroy();
    }
}
