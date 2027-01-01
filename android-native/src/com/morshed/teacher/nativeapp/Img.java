package com.morshed.teacher.nativeapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

/** تحميل صور الشاشات من السيرفر (نفس مسار الصور اللي في الويب) */
public class Img {
    public static final String BASE = "https://morshed-teacher.surge.sh/";
    private static final HashMap<String, Bitmap> CACHE = new HashMap<String, Bitmap>();

    public static Bitmap fromCache(String url) {
        return CACHE.get(url);
    }

    public static void load(final ImageView v, final String url) {
        Bitmap b = CACHE.get(url);
        if (b != null) { show(v, b); return; }
        new Thread(new Runnable() {
            public void run() {
                final Bitmap bmp = fetch(url);
                if (bmp == null) return;
                CACHE.put(url, bmp);
                v.post(new Runnable() {
                    public void run() { show(v, bmp); }
                });
            }
        }).start();
    }

    private static void show(ImageView v, Bitmap b) {
        v.setImageBitmap(b);
        try {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            int w = v.getWidth() > 0 ? v.getWidth() : v.getResources().getDisplayMetrics().widthPixels;
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = (int) ((float) w * b.getHeight() / b.getWidth());
            v.setLayoutParams(lp);
        } catch (Exception e) { }
    }

    private static Bitmap fetch(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(20000);
            c.setReadTimeout(30000);
            c.setInstanceFollowRedirects(true);
            c.connect();
            InputStream in = c.getInputStream();
            Bitmap b = BitmapFactory.decodeStream(in);
            in.close();
            c.disconnect();
            return b;
        } catch (Exception e) { return null; }
        catch (OutOfMemoryError e) { return null; }
    }
}
