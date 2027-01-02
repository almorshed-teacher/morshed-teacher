package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/** تكبير صورة: زوم بالإصبع وسحب، والضغطة الخفيفة بترجع */
public class ZoomActivity extends BaseActivity {
    public static final String EXTRA_URL = "url";
    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_ROTATE = "rotate";

    private float scale = 1f;
    private float dx = 0f, dy = 0f;
    private float lastX, lastY, downX, downY;
    private long downAt;
    private boolean dragging = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String url = getIntent().getStringExtra(EXTRA_URL);
        String asset = getIntent().getStringExtra(EXTRA_ASSET);
        boolean rot = getIntent().getBooleanExtra(EXTRA_ROTATE, false);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0B1A18);
        final ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(iv, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        final TextView hint = new TextView(this);
        hint.setText(R.string.zoom_close_hint);
        hint.setTextColor(0x99FFFFFF);
        hint.setTextSize(12f);
        hint.setTypeface(Ui.typeface(this, false));
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        hp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL;
        hp.bottomMargin = 40;
        root.addView(hint, hp);
        setContentView(root);

        if (asset != null) {
            Bitmap bmp = null;
            try {
                java.io.InputStream in = getAssets().open(asset);
                bmp = android.graphics.BitmapFactory.decodeStream(in);
                in.close();
            } catch (Exception e) { }
            if (bmp != null) {
                if (rot) {
                    android.graphics.Matrix m = new android.graphics.Matrix();
                    m.postRotate(90);
                    try {
                        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                    } catch (Exception e) { }
                }
                iv.setImageBitmap(bmp);
            } else if (url != null) {
                Img.load(iv, url, false, new Img.Cb() {
                    public void done(boolean ok) {
                        if (!ok) hint.setText(R.string.load_failed);
                    }
                });
            }
        } else if (url != null) {
            Bitmap cached = Img.cached(url);
            if (cached != null) iv.setImageBitmap(cached);
            else Img.load(iv, url, false, new Img.Cb() {
                public void done(boolean ok) {
                    if (!ok) hint.setText(R.string.load_failed);
                }
            });
        }

        final ScaleGestureDetector sd = new ScaleGestureDetector(this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    public boolean onScale(ScaleGestureDetector d) {
                        scale *= d.getScaleFactor();
                        if (scale < 1f) scale = 1f;
                        if (scale > 4f) scale = 4f;
                        apply(iv);
                        return true;
                    }
                });

        root.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                sd.onTouchEvent(e);
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = lastX = e.getX();
                        downY = lastY = e.getY();
                        downAt = System.currentTimeMillis();
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (e.getPointerCount() == 1 && scale > 1f) {
                            dx += e.getX() - lastX;
                            dy += e.getY() - lastY;
                            if (Math.abs(e.getX() - downX) > 8 || Math.abs(e.getY() - downY) > 8) dragging = true;
                            apply(iv);
                        }
                        lastX = e.getX();
                        lastY = e.getY();
                        return true;
                    case MotionEvent.ACTION_UP:
                        boolean tap = !dragging && (System.currentTimeMillis() - downAt) < 350
                                && Math.abs(e.getX() - downX) < 12 && Math.abs(e.getY() - downY) < 12;
                        if (tap) finish();
                        return true;
                }
                return true;
            }
        });
    }

    /** الزوم بيستخدم تحويلات الـView نفسها، فمش بيتأثر بنوع الـscaleType ولا بيغيّر أي تخطيط */
    private void apply(ImageView iv) {
        iv.setScaleX(scale);
        iv.setScaleY(scale);
        iv.setTranslationX(clamp(dx, iv.getWidth()));
        iv.setTranslationY(clamp(dy, iv.getHeight()));
    }

    private float clamp(float v, float size) {
        float limit = size * (scale - 1f) / 2f;
        if (limit < 0) limit = 0;
        if (v > limit) return limit;
        if (v < -limit) return -limit;
        return v;
    }
}
