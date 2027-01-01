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
public class ZoomActivity extends Activity {
    public static final String EXTRA_URL = "url";
    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_PAGE = "page";

    private float scale = 1f;
    private float dx = 0f, dy = 0f;
    private float lastX, lastY, downX, downY;
    private long downAt;
    private boolean dragging = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String url = getIntent().getStringExtra(EXTRA_URL);
        final String asset = getIntent().getStringExtra(EXTRA_ASSET);
        final int pageNo = getIntent().getIntExtra(EXTRA_PAGE, 1);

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
            final ImageView target = iv;
            final TextView hintRef = hint;
            hint.setText(R.string.loading);
            new Thread(new Runnable() {
                public void run() {
                    int w = getResources().getDisplayMetrics().widthPixels * 2;
                    if (w > 1600) w = 1600;
                    final PdfBook bk = PdfBook.open(ZoomActivity.this, asset);
                    final Bitmap page = bk == null ? null : bk.render(pageNo - 1, w);
                    if (bk != null) bk.close();
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (page != null) {
                                target.setImageBitmap(page);
                                hintRef.setText(R.string.zoom_close_hint);
                            } else {
                                hintRef.setText(R.string.load_failed);
                            }
                        }
                    });
                }
            }).start();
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
