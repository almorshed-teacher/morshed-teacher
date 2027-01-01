package com.morshed.teacher;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    public static final String HOME = "https://morshed-teacher.surge.sh/";
    private WebView web;
    private ImageButton gear;
    private boolean setupOpenedThisRun = false;
    public static boolean foreground = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setAllowFileAccess(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        if (Build.VERSION.SDK_INT >= 21) s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setBackgroundColor(0xFF0BC8DE);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) { return handleUrl(url); }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return handleUrl(r.getUrl() == null ? "" : r.getUrl().toString());
            }
            @Override
            public void onPageFinished(WebView v, String url) { inject(); }
        });
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "MrNative");
        web.loadUrl(HOME);

        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        gear = new ImageButton(this);
        gear.setImageResource(R.drawable.ic_bell);
        gear.setBackgroundResource(R.drawable.btn_round);
        gear.setAlpha(0.9f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(46), dp(46));
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.setMargins(dp(10), dp(10), 0, 0);
        root.addView(gear, lp);
        gear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openSetup(); }
        });

        setContentView(root);
        AlarmScheduler.reschedule(this);
        refreshGear();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private boolean handleUrl(String url) {
        if (url == null) return false;
        if (url.startsWith("https://morshed-teacher.surge.sh") || url.startsWith("http://morshed-teacher.surge.sh")) return false;
        if (url.startsWith("intent:") || url.startsWith("tel:") || url.startsWith("mailto:")
                || url.startsWith("whatsapp:") || url.startsWith("sms:")) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
            return true;
        }
        if (url.startsWith("https://") || url.startsWith("http://")) return false;
        return false;
    }

    private void inject() {
        try {
            InputStream is = getAssets().open("inject.js");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            is.close();
            String js = new String(bo.toByteArray(), "UTF-8");
            if (Build.VERSION.SDK_INT >= 19) web.evaluateJavascript(js, null);
            else web.loadUrl("javascript:" + js);
        } catch (Exception e) { }
    }

    private void refreshGear() {
        if (gear == null) return;
        boolean ok = Perms.critical(this);
        gear.setVisibility(ok ? View.GONE : View.VISIBLE);
    }

    private void openSetup() {
        try { startActivity(new Intent(this, SetupActivity.class)); } catch (Exception e) { }
    }

    private void maybeOpenSetup() {
        try {
            if (setupOpenedThisRun) return;
            if (!ScheduleStore.bellOn(this)) return;
            if (Perms.critical(this)) return;
            setupOpenedThisRun = true;
            openSetup();
        } catch (Exception e) { }
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        inject();
        AlarmScheduler.reschedule(this);
        refreshGear();
    }

    @Override
    protected void onPause() {
        foreground = false;
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) { web.goBack(); return; }
        new AlertDialog.Builder(this)
                .setTitle("مرشد المعلم")
                .setItems(new CharSequence[]{ "إعدادات رنة الحصص", "إعادة تحميل", "خروج" },
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int which) {
                                if (which == 0) openSetup();
                                else if (which == 1) { if (web != null) web.reload(); }
                                else finish();
                            }
                        })
                .show();
    }

    public class Bridge {
        @JavascriptInterface
        public void sync(String json) {
            try {
                boolean changed = ScheduleStore.saveJson(MainActivity.this, json);
                if (changed) AlarmScheduler.reschedule(MainActivity.this);
                runOnUiThread(new Runnable() {
                    public void run() { refreshGear(); maybeOpenSetup(); }
                });
            } catch (Exception e) { }
        }

        @JavascriptInterface
        public String status() {
            return "{\"overlay\":" + Perms.overlay(MainActivity.this)
                    + ",\"exact\":" + Perms.exact(MainActivity.this)
                    + ",\"battery\":" + Perms.battery(MainActivity.this)
                    + ",\"notif\":" + Perms.notif(MainActivity.this) + "}";
        }

        @JavascriptInterface
        public void openSetup() {
            runOnUiThread(new Runnable() {
                public void run() { MainActivity.this.openSetup(); }
            });
        }

        @JavascriptInterface
        public void toast(final String msg) {
            runOnUiThread(new Runnable() {
                public void run() { Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show(); }
            });
        }
    }
}
