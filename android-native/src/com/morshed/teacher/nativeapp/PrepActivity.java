package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * التحضير — زي ١٢٩٩ بالحرف:
 * ١) التحضير اليومي: شرائح الأيام + لينك «تحضير عرضي/طولي» + صورة كشكول التحضير + «ملء الشاشة/تدوير الشاشة».
 * ٢) نماذج كشكول التحضير للطباعة: لينك «نماذج طولية/عرضية» + كاروسيل ٣ نماذج، وكل نموذج معاه معاينة/تنزيل/طباعة.
 * ٣) نماذج غلاف التحضير للطباعة: كاروسيل ٩ أغلفة بنفس الأزرار.
 */
public class PrepActivity extends BaseActivity {
    private static final String BASE = "https://morshed-teacher.surge.sh/";

    private static final String[][] FORMS_L = {
            {"prep-day-04-landscape", "تحضير يوم واحد"},
            {"prep-day-05-landscape", "تحضير يوم واحد"},
            {"prep-day-06-landscape", "تحضير يوم واحد"}};
    private static final String[][] FORMS_P = {
            {"prep-day-01-portrait", "تحضير يوم واحد"},
            {"prep-day-02-portrait", "تحضير يوم واحد"},
            {"prep-day-03-portrait", "تحضير يوم واحد"}};
    private static final String[][] COVERS = {
            {"cover-01-classic", "غلاف كلاسيك"},
            {"cover-02-arch", "غلاف محراب"},
            {"cover-03-light", "غلاف فاتح"},
            {"cover-04-circle", "غلاف دائري"},
            {"ar-1-dad", "غلاف حرف الضاد"},
            {"ar-2-lughat", "غلاف لغة الضاد"},
            {"ar-3-mushaf", "غلاف مصحف"},
            {"ar-4-medallion", "غلاف نجمة ثمانية"},
            {"sc-1-flask", "غلاف العلوم"}};

    private LinearLayout host;
    private float d;
    private int tab = 0;
    private int dayIdx = -2;      // -٢ = لسه ما اتحددش (افتراضي: النهارده)
    private boolean land = false; // اتجاه ورقة التحضير اليومي
    private boolean mLand = false;// نماذج: false = عرضية (زي ١٢٩٩) / true = طولية

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_prep);
        Ui.fonts(findViewById(android.R.id.content), this);
        d = getResources().getDisplayMetrics().density;
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.prep_tab_day);
        View sub = findViewById(R.id.pageSub);
        if (sub != null) sub.setVisibility(View.GONE);
        ((TextView) findViewById(R.id.weekLabel)).setText(R.string.week_one);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PrepActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.tabPrepDay).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(0); }
        });
        findViewById(R.id.tabPrepNotebook).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(1); }
        });
        findViewById(R.id.tabPrepCover).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { select(2); }
        });
        host = (LinearLayout) findViewById(R.id.prepHost);
        select(0);
    }

    private void select(int which) {
        tab = which;
        ((TextView) findViewById(R.id.pageTitle)).setText(
                which == 0 ? R.string.prep_tab_day : R.string.prep_title);
        TextView sub2 = (TextView) findViewById(R.id.weekLabel);
        if (sub2 != null) {
            if (which == 0) sub2.setText(R.string.week_one);
            else sub2.setText(R.string.perf_sub);
        }
        findViewById(R.id.tabPrepDay).setBackgroundResource(
                which == 0 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        findViewById(R.id.tabPrepNotebook).setBackgroundResource(
                which == 1 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        findViewById(R.id.tabPrepCover).setBackgroundResource(
                which == 2 ? R.drawable.bg_tab_on : R.drawable.bg_tab_off);
        ((TextView) findViewById(R.id.tabPrepDay)).setTextColor(which == 0 ? 0xFFFFFFFF : 0xFF3F6E72);
        ((TextView) findViewById(R.id.tabPrepNotebook)).setTextColor(which == 1 ? 0xFFFFFFFF : 0xFF3F6E72);
        ((TextView) findViewById(R.id.tabPrepCover)).setTextColor(which == 2 ? 0xFFFFFFFF : 0xFF3F6E72);

        host.removeAllViews();
        if (which == 0) daily();
        else if (which == 1) models();
        else covers();
        Ui.fonts(host, this);
    }

    // ---------- ١) التحضير اليومي ----------

    private void daily() {
        if (dayIdx == -2) {
            int t = Days.todayIndex(this);
            dayIdx = t < 0 ? 0 : t;
        }
        // شرائح الأيام — زي .daycell: #EDFAF9 / #E6F5F3 / #22A89B، والنهارده #FEF3F4 / #FBE6E7 / #E5484D
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int n = Days.count(this);
        for (int i = 0; i < n; i++) {
            TextView c = new TextView(this);
            c.setText(Days.name(this, i));
            c.setTextSize(12);
            c.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            c.setGravity(Gravity.CENTER);
            c.setSingleLine(true);
            boolean on = i == dayIdx;
            c.setBackground(round(on ? 0xFFFEF3F4 : 0xFFEDFAF9, 12,
                    on ? 0xFFFBE6E7 : 0xFFE6F5F3, 1));
            c.setTextColor(on ? 0xFFE5484D : 0xFF22A89B);
            c.setPadding((int) (4 * d), 0, (int) (4 * d), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (34 * d), 1f);
            if (i > 0) lp.setMarginStart((int) (6 * d));
            final int ii = i;
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { dayIdx = ii; select(0); }
            });
            row.addView(c, lp);
        }
        host.addView(row);

        // لينك «تحضير عرضي / طولي» — أزرق بخط تحت، على الشمال زي ١٢٩٩
        TextView link = blueLink(land ? "تحضير طولي" : "تحضير عرضي");
        link.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { land = !land; select(0); }
        });
        LinearLayout linkRow = new LinearLayout(this);
        linkRow.setOrientation(LinearLayout.HORIZONTAL);
        linkRow.setGravity(Gravity.CENTER_VERTICAL);
        linkRow.setPadding((int) (48 * d), (int) (20 * d), 0, (int) (10 * d));
        linkRow.addView(link);
        host.addView(linkRow);

        // صورة كشكول التحضير
        final String f = "prep-w1-" + (land ? "l" : "p") + (dayIdx + 1) + ".jpg";
        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(false);
        sc.setBackgroundColor(0xFFFFFFFF);
        ImageView iv = new ImageView(this);
        iv.setAdjustViewBounds(true);
        iv.setScaleType(ImageView.ScaleType.FIT_START);
        Img.loadAsset(iv, "prep/" + f, BASE + f);
        sc.addView(iv, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = (int) (2 * d);
        host.addView(sc, slp);

        // زرار «ملء الشاشة / تدوير الشاشة»
        TextView big = new TextView(this);
        big.setText(land ? "تدوير الشاشة" : "ملء الشاشة");
        big.setTextSize(14);
        big.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        big.setTextColor(0xFF22282A);
        big.setGravity(Gravity.CENTER);
        big.setBackground(round(0xFFE3E6E5, 14, 0, 0));
        big.setCompoundDrawablePadding((int) (7 * d));
        big.setCompoundDrawablesWithIntrinsicBounds(0, 0,
                land ? R.drawable.ic_rotate : R.drawable.ic_zoom, 0);
        big.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(PrepActivity.this, ZoomActivity.class);
                i.putExtra(ZoomActivity.EXTRA_ASSET, "prep/" + f);
                i.putExtra(ZoomActivity.EXTRA_URL, BASE + f);
                i.putExtra(ZoomActivity.EXTRA_ROTATE, land);
                startActivity(i);
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (44 * d));
        blp.topMargin = (int) (10 * d);
        blp.bottomMargin = (int) (8 * d);
        host.addView(big, blp);
    }

    // ---------- ٢) نماذج الكشكول ----------

    private void models() {
        TextView link = blueLink(mLand ? "نماذج عرضية" : "نماذج طولية");
        link.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mLand = !mLand; select(1); }
        });
        LinearLayout linkRow = new LinearLayout(this);
        linkRow.setOrientation(LinearLayout.HORIZONTAL);
        linkRow.setGravity(Gravity.CENTER_VERTICAL);
        linkRow.setPadding(0, (int) (12 * d), 0, 0);
        linkRow.addView(link);
        host.addView(linkRow);

        carousel(mLand ? FORMS_P : FORMS_L);
    }

    // ---------- ٣) الأغلفة ----------

    private void covers() {
        carousel(COVERS);
    }

    /** كاروسيل صور مع صف أزرار معاينة / تنزيل / طباعة تحت كل صورة */
    private void carousel(String[][] items) {
        int w = getResources().getDisplayMetrics().widthPixels - (int) (64 * d);

        ScrollView outer = new ScrollView(this);
        outer.setFillViewport(false);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding((int) (12 * d), (int) (14 * d), (int) (12 * d), (int) (6 * d));

        for (int i = 0; i < items.length; i++) {
            final String f = items[i][0];
            LinearLayout slide = new LinearLayout(this);
            slide.setOrientation(LinearLayout.VERTICAL);

            ImageView img = new ImageView(this);
            img.setAdjustViewBounds(true);
            img.setScaleType(ImageView.ScaleType.FIT_START);
            img.setBackground(round(0xFFFFFFFF, 12, 0xFFE6F5F3, 1));
            Img.loadAsset(img, "prep/" + f + ".jpg", BASE + f + ".jpg");
            slide.addView(img, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // صف: تلميح التقليب + ٣ أزرار
            LinearLayout act = new LinearLayout(this);
            act.setOrientation(LinearLayout.HORIZONTAL);
            act.setGravity(Gravity.CENTER_VERTICAL);
            act.setPadding(0, (int) (8 * d), 0, 0);

            TextView hint = new TextView(this);
            hint.setText("مرر يمينًا ويسارًا للتقليب");
            hint.setTextSize(9.5f);
            hint.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            hint.setTextColor(0xFF9AA7AB);
            hint.setSingleLine(true);
            act.addView(hint, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            act.addView(iconBtn(R.drawable.ic_eye, new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(PrepActivity.this, ZoomActivity.class);
                    i.putExtra(ZoomActivity.EXTRA_ASSET, "prep/" + f + ".jpg");
                    i.putExtra(ZoomActivity.EXTRA_URL, BASE + f + ".jpg");
                    startActivity(i);
                }
            }));
            act.addView(iconBtn(R.drawable.ic_dl, new View.OnClickListener() {
                public void onClick(View v) { download(f); }
            }));
            slide.addView(act, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(w,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) slp.setMarginStart((int) (12 * d));
            strip.addView(slide, slp);
        }

        hs.addView(strip, new HorizontalScrollView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        outer.addView(hs, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(outer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    // ---------- أدوات ----------

    private TextView blueLink(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(12);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF4285F4);
        t.setPaintFlags(t.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        t.setPadding(0, 0, 0, (int) (2 * d));
        return t;
    }

    private FrameLayout iconBtn(int icon, View.OnClickListener l) {
        FrameLayout b = new FrameLayout(this);
        b.setBackground(round(0xFFD7F2ED, 12, 0, 0));
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams((int) (20 * d), (int) (20 * d));
        ip.gravity = Gravity.CENTER;
        b.addView(iv, ip);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (36 * d), (int) (36 * d));
        lp.setMarginStart((int) (6 * d));
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable round(int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(radiusDp * d);
        if (strokeDp > 0) g.setStroke((int) (strokeDp * d), stroke);
        return g;
    }

    /** تنزيل النموذج PDF من غير ما نفتح المتصفح ولا الموقع */
    private void download(String name) {
        try {
            android.app.DownloadManager dm =
                    (android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            android.app.DownloadManager.Request r =
                    new android.app.DownloadManager.Request(Uri.parse(BASE + name + ".pdf"));
            r.setTitle(name + ".pdf");
            r.setDescription("نموذج من مرشد المعلم");
            r.setNotificationVisibility(
                    android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                r.setDestinationInExternalPublicDir(
                        android.os.Environment.DIRECTORY_DOWNLOADS, name + ".pdf");
            } else {
                r.setDestinationInExternalFilesDir(PrepActivity.this,
                        android.os.Environment.DIRECTORY_DOWNLOADS, name + ".pdf");
            }
            dm.enqueue(r);
            Ui.toast(this, "بننزّل الملف… هتلاقيه في مجلد التنزيلات");
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أنزّل الملف دلوقتي");
        }
    }

}
