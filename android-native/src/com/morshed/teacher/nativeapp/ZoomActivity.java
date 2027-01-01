package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.ImageView;

/** تكبير صورة الشاشة */
public class ZoomActivity extends Activity {
    public static final String EXTRA_URL = "url";
    private float scale = 1f;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String url = getIntent().getStringExtra(EXTRA_URL);
        ImageView iv = new ImageView(this);
        iv.setBackgroundColor(0xFF0B1A18);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        setContentView(iv);
        Bitmap cached = url == null ? null : Img.fromCache(url);
        if (cached != null) iv.setImageBitmap(cached); else if (url != null) Img.load(iv, url);

        final ScaleGestureDetector sd = new ScaleGestureDetector(this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    public boolean onScale(ScaleGestureDetector d) {
                        scale *= d.getScaleFactor();
                        if (scale < 1f) scale = 1f;
                        if (scale > 4f) scale = 4f;
                        return true;
                    }
                });
        iv.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                sd.onTouchEvent(e);
                v.setScaleX(scale);
                v.setScaleY(scale);
                return true;
            }
        });
        iv.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
    }
}
