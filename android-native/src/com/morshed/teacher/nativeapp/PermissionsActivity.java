package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * أذونات أول تشغيل — خطوة واحدة في كل مرة، بشريط تقدّم وأيقونة وشرح سطر واحد،
 * وكل خطوة ليها «سماح» و«مش دلوقتي». التطبيق شغال من غير أي إذن.
 */
public class PermissionsActivity extends BaseActivity {
    private static final int RC_NOTIF = 4201;

    private static final String[] TITLES = {
            "خلّي التنبيهات توصلك",
            "خلّي التنبيه في دقيقته",
            "خلّي التنبيه يصحى معاك",
            "رنة الحصة تسمعك",
            "ملفاتك وصورتك"};
    private static final String[] DESCS = {
            "محتاجين إذن الإشعارات عشان تنبيه الحصة يظهر على الشاشة.",
            "إذن التنبيهات الدقيقة بيخلي التنبيه ييجي في دقيقة الحصة بالظبط.",
            "استثناء البطارية بيمنع النظام إنه يوقف التنبيهات لما الموبايل ينام.",
            "رنة الحصص بتشتغل على قناة المنبه، فبتسمع بصوت عالي حتى لو الإشعارات ساكتة.",
            "بنفتح منتقي النظام لتنزيل الملزمة والنماذج واختيار صورتك — من غير وصول لكل ملفاتك."};
    private static final int[] ICONS = {
            R.drawable.ic_bell, R.drawable.ic_calendar, R.drawable.ic_battery,
            R.drawable.ic_speaker, R.drawable.ic_pic};

    private float d;
    private int step = 0;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        d = getResources().getDisplayMetrics().density;
        ((TextView) findViewById(R.id.pageTitle)).setText("أذونات التطبيق");
        ((TextView) findViewById(R.id.pageSub)).setText("دقيقة واحدة وتكون جاهز");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { skipAll(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PermissionsActivity.this, SettingsActivity.class));
            }
        });
        root = (LinearLayout) findViewById(R.id.listBox);
        render();
    }

    private void render() {
        root.removeAllViews();

        // شريط التقدّم
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = (int) (18 * d);
        root.addView(top, tlp);

        TextView cnt = new TextView(this);
        cnt.setText("خطوة " + ar(step + 1) + " من " + ar(TITLES.length));
        cnt.setTextSize(11.5f);
        cnt.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        cnt.setTextColor(0xFF7E9A97);
        top.addView(cnt);

        FrameLayout track = new FrameLayout(this);
        track.setBackground(round(0xFFE3F1EF, 4, 0, 0));
        LinearLayout.LayoutParams trlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (6 * d));
        trlp.topMargin = (int) (7 * d);
        top.addView(track, trlp);

        View fill = new View(this);
        fill.setBackground(round(0xFF12A594, 4, 0, 0));
        int w = getResources().getDisplayMetrics().widthPixels - (int) (72 * d);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                (int) (w * (step + 1f) / TITLES.length), (int) (6 * d));
        flp.gravity = Gravity.START;
        track.addView(fill, flp);

        // الكارت
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(round(0xFFFFFFFF, 20, 0xFFE7F3F1, 1));
        card.setElevation(2 * d);
        int p = (int) (20 * d);
        card.setPadding(p, p, p, p);
        root.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout icWrap = new FrameLayout(this);
        icWrap.setBackground(round(0xFFE7F8F6, 30, 0, 0));
        ImageView ic = new ImageView(this);
        ic.setImageResource(ICONS[step]);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams((int) (30 * d), (int) (30 * d));
        ilp.gravity = Gravity.CENTER;
        icWrap.addView(ic, ilp);
        LinearLayout.LayoutParams iwlp = new LinearLayout.LayoutParams((int) (60 * d), (int) (60 * d));
        iwlp.bottomMargin = (int) (14 * d);
        card.addView(icWrap, iwlp);

        TextView title = new TextView(this);
        title.setText(TITLES[step]);
        title.setTextSize(18);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        title.setTextColor(0xFF123B3F);
        card.addView(title);

        TextView desc = new TextView(this);
        desc.setText(DESCS[step]);
        desc.setTextSize(13);
        desc.setGravity(Gravity.CENTER);
        desc.setLineSpacing(4 * d, 1f);
        desc.setTypeface(Ui.typeface(this, Ui.W_MED));
        desc.setTextColor(0xFF7E9A97);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = (int) (8 * d);
        dlp.bottomMargin = (int) (18 * d);
        card.addView(desc, dlp);

        boolean granted = granted(step);
        if (granted) {
            TextView ok = new TextView(this);
            ok.setText("مفعّل ✓");
            ok.setTextSize(11.5f);
            ok.setGravity(Gravity.CENTER);
            ok.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            ok.setTextColor(0xFF1B7A45);
            ok.setBackground(round(0xFFE7F8EE, 10, 0xFFBEE9CF, 1));
            ok.setPadding((int) (12 * d), (int) (6 * d), (int) (12 * d), (int) (6 * d));
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.bottomMargin = (int) (10 * d);
            card.addView(ok, glp);
        }

        TextView allow = new TextView(this);
        allow.setText(granted ? "تمام" : "سماح");
        allow.setTextSize(15);
        allow.setGravity(Gravity.CENTER);
        allow.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        allow.setTextColor(0xFFFFFFFF);
        allow.setBackground(round(0xFF12A594, 14, 0, 0));
        allow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (granted(step)) { next(); return; }
                ask(step);
            }
        });
        card.addView(allow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * d)));

        TextView later = new TextView(this);
        later.setText(step == TITLES.length - 1 ? "تمام، ابدأ" : "مش دلوقتي");
        later.setTextSize(13.5f);
        later.setGravity(Gravity.CENTER);
        later.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        later.setTextColor(0xFF7CA8A4);
        later.setPadding(0, (int) (12 * d), 0, 0);
        later.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { next(); }
        });
        card.addView(later);

        Ui.foot(this, root);
        Ui.fonts(root, this);
    }

    private boolean granted(int s) {
        if (s == 0) return Perms.notifGranted(this);
        if (s == 1) return Perms.exact(this);
        if (s == 2) return Perms.battery(this);
        return true; // الصوت والملفات مش محتاجين إذن نظام
    }

    private void ask(int s) {
        if (s == 0) Perms.requestNotif(this, RC_NOTIF);
        else if (s == 1) { Perms.openExact(this); next(); }
        else if (s == 2) { Perms.openBattery(this); next(); }
        else next();
    }

    private void next() {
        if (step >= TITLES.length - 1) { finishAll(); return; }
        step++;
        render();
    }

    private void skipAll() { finishAll(); }

    private void finishAll() {
        Prefs.setPermOnboarded(this, true);
        boolean needSetup = !Prefs.setupDone(this);
        startActivity(new Intent(this, needSetup ? SetupActivity.class : HomeActivity.class));
        finish();
    }

    private String ar(int n) {
        if (Lang.on(this)) return String.valueOf(n);
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : String.valueOf(n).toCharArray()) {
            b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        }
        return b.toString();
    }

    private GradientDrawable round(int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(radiusDp * d);
        if (strokeDp > 0) g.setStroke((int) (strokeDp * d), stroke);
        return g;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (root != null) render();
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] p, int[] res) {
        super.onRequestPermissionsResult(rc, p, res);
        if (rc == RC_NOTIF) {
            if (Perms.notifGranted(this)) next();
            else { step++; render(); }
        }
    }

    @Override
    public void onBackPressed() { skipAll(); }
}
