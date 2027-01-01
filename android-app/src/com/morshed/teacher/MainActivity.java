package com.morshed.teacher;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    /**
     * نفس الفكرة اللي بيعملها WebViewAssetLoader: الأصل الثابت
     * https://appassets.androidplatform.net يخدم ملفات assets.
     * مكتوبة هنا بإيدنا بدل مكتبة androidx لأن المشروع بيتبني من غير Gradle.
     */
    public static final String ASSET_HOST = "appassets.androidplatform.net";
    public static final String HOME = "https://" + ASSET_HOST + "/assets/web/index.html";
    /** كتب الوزارة مش جوه الـAPK: بتتجاب من الموقع وقت النت وبتتخزن محليًا. */
    public static final String BOOKS_HOST = "https://morshed-teacher.surge.sh/";
    public static final String APP_UA = "MorshedTeacherApp/1.3";

    private WebView web;
    private ImageButton gear;
    private FrameLayout rootView;
    private android.webkit.ValueCallback<Uri[]> filePathCallback;
    private static final int RC_FILE = 1401;
    public static boolean foreground = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        rootView = root;

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(true);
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
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return serveAsset(r.getUrl() == null ? "" : r.getUrl().toString());
            }
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, String url) {
                return serveAsset(url);
            }
            @Override
            public void onPageFinished(WebView v, String url) { inject(); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                try {
                    final WebView probe = new WebView(MainActivity.this);
                    probe.getSettings().setJavaScriptEnabled(true);
                    probe.setWebViewClient(new WebViewClient() {
                        @Override
                        public boolean shouldOverrideUrlLoading(WebView v, String url) { openNewWindow(url); return true; }
                        @Override
                        public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                            openNewWindow(r.getUrl() == null ? "" : r.getUrl().toString());
                            return true;
                        }
                    });
                    try {
                        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(1, 1);
                        if (rootView != null) rootView.addView(probe, plp);
                    } catch (Exception e2) { }
                    WebView.WebViewTransport tr = (WebView.WebViewTransport) resultMsg.obj;
                    tr.setWebView(probe);
                    resultMsg.sendToTarget();
                    return true;
                } catch (Exception e) { return false; }
            }

            /** اختيار صورة/ملف من الموبايل (صورة البروفايل، صور الشات، إثبات الدفع) */
            @Override
            public boolean onShowFileChooser(WebView v, android.webkit.ValueCallback<Uri[]> cb,
                                             FileChooserParams params) {
                try {
                    if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                    filePathCallback = cb;
                    Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    String[] acc = params != null ? params.getAcceptTypes() : null;
                    java.util.ArrayList<String> types = new java.util.ArrayList<String>();
                    if (acc != null) {
                        for (int k = 0; k < acc.length; k++) {
                            if (acc[k] != null && acc[k].length() > 0) types.add(acc[k]);
                        }
                    }
                    if (types.size() == 0) {
                        i.setType("*/*");
                    } else if (types.size() == 1) {
                        i.setType(types.get(0));
                    } else {
                        i.setType("*/*");
                        i.putExtra(Intent.EXTRA_MIME_TYPES, types.toArray(new String[0]));
                    }
                    startActivityForResult(Intent.createChooser(i, "اختيار ملف"), RC_FILE);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });
        // طلبات الـ Service Worker مبتعديش على shouldInterceptRequest، فبنخدمها من هنا كمان
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                android.webkit.ServiceWorkerController.getInstance().setServiceWorkerClient(
                        new android.webkit.ServiceWorkerClient() {
                            @Override
                            public WebResourceResponse shouldInterceptRequest(WebResourceRequest request) {
                                return serveAsset(request == null || request.getUrl() == null
                                        ? "" : request.getUrl().toString());
                            }
                        });
            } catch (Exception e) { }
        }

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

    /* ---------- خدمة ملفات assets على أصل https ---------- */

    private WebResourceResponse serveAsset(String url) {
        if (url == null || url.length() == 0) return null;
        Uri u;
        try { u = Uri.parse(url); } catch (Exception e) { return null; }
        if (!ASSET_HOST.equals(u.getHost())) return null;
        String path = u.getPath();
        if (path == null || path.length() == 0) return null;
        if (path.startsWith("/")) path = path.substring(1);
        if (path.length() == 0) path = "assets/web/index.html";
        if (path.endsWith("/")) path = path + "index.html";
        // AssetManager بتفتح المسار نسبةً لمجلد assets، فاللينك /assets/web/x.html
        // يقابله assets/web/x.html جوه الـAPK و"web/x.html" عند الفتح.
        String assetPath = path.startsWith("assets/") ? path.substring("assets/".length()) : path;
        try {
            InputStream is;
            try {
                is = getAssets().open(assetPath);
            } catch (IOException e1) {
                is = getAssets().open(path);   // احتياطي لو المسار مختلف
            }
            return ok(mimeOf(path), is);
        } catch (IOException e) {
            WebResourceResponse book = serveBook(assetPath, mimeOf(path));
            if (book != null) return book;
            Map<String, String> h = new HashMap<String, String>();
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", h,
                    new ByteArrayInputStream(new byte[0]));
        }
    }

    private WebResourceResponse ok(String mime, InputStream is) {
        Map<String, String> h = new HashMap<String, String>();
        h.put("Access-Control-Allow-Origin", "*");
        h.put("Cache-Control", "no-store");
        String enc = (mime.startsWith("text/") || mime.indexOf("json") >= 0
                || mime.indexOf("javascript") >= 0 || mime.indexOf("svg") >= 0) ? "UTF-8" : null;
        return new WebResourceResponse(mime, enc, 200, "OK", h, is);
    }

    /**
     * أي مسار تحت books/ (صفحات كتب الوزارة) مش موجود جوه الـAPK:
     * بنجيبها من الموقع وقت ما يكون فيه نت، وبنخزنها في cache التطبيق عشان تفتح أوفلاين بعد كده.
     * لو مفيش نت أو الصفحة مش موجودة، بنرجّع صورة فيها رسالة واضحة بدل أيقونة مكسورة.
     */
    private WebResourceResponse serveBook(String assetPath, String mime) {
        if (assetPath == null || !assetPath.startsWith("web/books/")) return null;
        String rest = assetPath.substring("web/".length());          // books/...
        String flat = rest.replace('/', '_').replace('?', '_');
        File cache = new File(new File(getCacheDir(), "books"), flat);
        if (cache.isFile() && cache.length() > 0) {
            try { return ok(mime, new FileInputStream(cache)); } catch (Exception e) { }
        }
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(BOOKS_HOST + rest).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(20000);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", APP_UA);
            if (c.getResponseCode() / 100 != 2) return bookNotice();
            byte[] data = readAll(c.getInputStream());
            if (data.length == 0) return bookNotice();
            try {
                File dir = cache.getParentFile();
                if (dir != null && !dir.isDirectory()) dir.mkdirs();
                FileOutputStream fo = new FileOutputStream(cache);
                try { fo.write(data); } finally { fo.close(); }
            } catch (Exception e) { }
            return ok(mime, new ByteArrayInputStream(data));
        } catch (Exception e) {
            return bookNotice();
        } finally {
            if (c != null) try { c.disconnect(); } catch (Exception e) { }
        }
    }

    private static byte[] readAll(InputStream is) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        is.close();
        return bo.toByteArray();
    }

    /** رسالة واضحة بدل صفحة كتاب مكسورة لما مفيش نت. */
    private WebResourceResponse bookNotice() {
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' width='720' height='1000' viewBox='0 0 720 1000'>"
                + "<rect width='720' height='1000' fill='#F5F6FA'/>"
                + "<rect x='40' y='40' width='640' height='920' rx='26' fill='#FFFFFF' stroke='#E3E4EE'/>"
                + "<text x='360' y='430' text-anchor='middle' font-family='sans-serif' font-size='40' fill='#5B3E9B' direction='rtl'>محتاج اتصال بالنت</text>"
                + "<text x='360' y='495' text-anchor='middle' font-family='sans-serif' font-size='28' fill='#6E6E80' direction='rtl'>لعرض صفحات كتاب الوزارة</text>"
                + "<text x='360' y='555' text-anchor='middle' font-family='sans-serif' font-size='23' fill='#9B9BAC' direction='rtl'>اتصل بالنت وافتح الصفحة تاني</text>"
                + "</svg>";
        try {
            return ok("image/svg+xml", new ByteArrayInputStream(svg.getBytes("UTF-8")));
        } catch (Exception e) {
            return null;
        }
    }

    private static String mimeOf(String path) {
        String p = path.toLowerCase();
        int dot = p.lastIndexOf('.');
        String ext = dot >= 0 ? p.substring(dot + 1) : "";
        if (ext.equals("html") || ext.equals("htm")) return "text/html";
        if (ext.equals("js") || ext.equals("mjs")) return "text/javascript";
        if (ext.equals("css")) return "text/css";
        if (ext.equals("json") || ext.equals("webmanifest")) return "application/json";
        if (ext.equals("woff2")) return "font/woff2";
        if (ext.equals("woff")) return "font/woff";
        if (ext.equals("ttf")) return "font/ttf";
        if (ext.equals("svg")) return "image/svg+xml";
        if (ext.equals("png")) return "image/png";
        if (ext.equals("jpg") || ext.equals("jpeg")) return "image/jpeg";
        if (ext.equals("gif")) return "image/gif";
        if (ext.equals("webp")) return "image/webp";
        if (ext.equals("ico")) return "image/x-icon";
        if (ext.equals("mp4")) return "video/mp4";
        if (ext.equals("webm")) return "video/webm";
        if (ext.equals("mp3")) return "audio/mpeg";
        if (ext.equals("m4a")) return "audio/mp4";
        if (ext.equals("wav")) return "audio/wav";
        if (ext.equals("pdf")) return "application/pdf";
        if (ext.equals("wasm")) return "application/wasm";
        String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return m != null ? m : "application/octet-stream";
    }

    /* ---------- التنقل ---------- */

    private boolean handleUrl(String url) {
        if (url == null) return false;
        if (url.indexOf(ASSET_HOST) >= 0) return false;              // داخلي: يفتح جوه التطبيق
        if (url.startsWith("intent:") || url.startsWith("tel:") || url.startsWith("mailto:")
                || url.startsWith("whatsapp:") || url.startsWith("sms:") || url.startsWith("market:")) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
            return true;
        }
        return false;                                               // أي لينك تاني: زي الأول جوه WebView
    }

    private void openNewWindow(String url) {
        try {
            if (rootView != null && rootView.getChildCount() > 1) {
                View last = rootView.getChildAt(rootView.getChildCount() - 1);
                if (last instanceof WebView && last != web) {
                    rootView.removeView(last);
                    ((WebView) last).destroy();
                }
            }
        } catch (Exception e) { }
        if (url == null || url.length() == 0) return;
        if (url.indexOf(ASSET_HOST) >= 0) {
            try { web.loadUrl(url); } catch (Exception e) { }
            return;
        }
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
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

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == RC_FILE) {
            if (filePathCallback == null) return;
            Uri[] out = null;
            try {
                if (res == RESULT_OK && data != null) {
                    if (data.getData() != null) {
                        out = new Uri[]{ data.getData() };
                    } else if (data.getClipData() != null) {
                        int n = data.getClipData().getItemCount();
                        out = new Uri[n];
                        for (int k = 0; k < n; k++) out[k] = data.getClipData().getItemAt(k).getUri();
                    }
                }
            } catch (Exception e) { out = null; }
            filePathCallback.onReceiveValue(out);
            filePathCallback = null;
            return;
        }
        super.onActivityResult(req, res, data);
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
                .setItems(new CharSequence[]{ "الإعدادات: الأذونات ونغمة الرنة", "إعادة تحميل", "خروج" },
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
                    public void run() { refreshGear(); }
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
