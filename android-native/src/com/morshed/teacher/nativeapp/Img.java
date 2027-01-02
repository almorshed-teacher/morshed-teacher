package com.morshed.teacher.nativeapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * تحميل صور الشاشات من السيرفر.
 * كاش محدود (٨ صور) + تصغير عند فك الترميز عشان الذاكرة متتملاش على الأجهزة الضعيفة.
 */
public class Img {
    public static final String BASE = "https://morshed-teacher.surge.sh/";
    private static final int MAX_ITEMS = 8;
    private static final int MAX_WIDTH_PX = 1100;

    public interface Cb { void done(boolean ok); }

    private static final LinkedHashMap<String, Bitmap> CACHE =
            new LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, Bitmap> e) {
                    return size() > MAX_ITEMS;
                }
            };

    public static Bitmap cached(String url) {
        synchronized (CACHE) { return CACHE.get(url); }
    }

    public static void prefetch(final String url) {
        if (url == null) return;
        synchronized (CACHE) { if (CACHE.get(url) != null) return; }
        new Thread(new Runnable() {
            public void run() { Bitmap b = fetch(url); if (b != null) put(url, b); }
        }).start();
    }

    public static void load(final ImageView v, final String url) {
        load(v, url, true, null);
    }

    public static void load(final ImageView v, final String url, final boolean fitView, final Cb cb) {
        if (url == null) { if (cb != null) cb.done(false); return; }
        Bitmap b = cached(url);
        if (b != null) { show(v, b, fitView); if (cb != null) cb.done(true); return; }
        new Thread(new Runnable() {
            public void run() {
                final Bitmap bmp = fetch(url);
                if (bmp != null) put(url, bmp);
                v.post(new Runnable() {
                    public void run() {
                        if (bmp != null) show(v, bmp, fitView);
                        if (cb != null) cb.done(bmp != null);
                    }
                });
            }
        }).start();
    }

    private static void put(String url, Bitmap b) {
        synchronized (CACHE) { CACHE.put(url, b); }
    }

    private static void show(ImageView v, Bitmap b, boolean fitView) {
        v.setImageBitmap(b);
        if (!fitView) return;
        try {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            int w = v.getWidth() > 0 ? v.getWidth() : v.getResources().getDisplayMetrics().widthPixels;
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = (int) ((float) w * b.getHeight() / b.getWidth());
            v.setLayoutParams(lp);
        } catch (Exception e) { }
    }

    private static Bitmap fetch(String url) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(25000);
            c.setInstanceFollowRedirects(true);
            c.connect();
            if (c.getResponseCode() / 100 != 2) return null;
            InputStream in = c.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream(196608);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            byte[] data = bos.toByteArray();

            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, o);
            int sample = 1;
            int w = o.outWidth > 0 ? o.outWidth : MAX_WIDTH_PX;
            while (w / sample > MAX_WIDTH_PX) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            o2.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeByteArray(data, 0, data.length, o2);
        } catch (Exception e) {
            return null;
        } catch (OutOfMemoryError e) {
            synchronized (CACHE) { CACHE.clear(); }
            return null;
        } finally {
            try { if (c != null) c.disconnect(); } catch (Exception e) { }
        }
    }

    /** يحمّل صورة من داخل التطبيق (assets) ولو مش موجودة يجيبها من السيرفر */
    public static void loadAsset(final ImageView v, final String path, final String url) {
        try {
            InputStream in = v.getContext().getAssets().open(path);
            final Bitmap bm = BitmapFactory.decodeStream(in);
            in.close();
            if (bm != null) {
                v.post(new Runnable() {
                    public void run() { v.setImageBitmap(bm); }
                });
                return;
            }
        } catch (Exception e) { }
        load(v, url);
    }

    /** يحمّل الصورة من داخل التطبيق الأول، ولو مش موجودة يجيبها من السيرفر */
    public static void loadBundled(final ImageView v, final String fileName, final String url) {
        try {
            java.io.InputStream in = v.getContext().getAssets().open("screens/" + fileName);
            final Bitmap bm = BitmapFactory.decodeStream(in);
            in.close();
            if (bm != null) {
                v.post(new Runnable() {
                    public void run() { v.setImageBitmap(bm); }
                });
                return;
            }
        } catch (Exception e) { }
        load(v, url);
    }
}
