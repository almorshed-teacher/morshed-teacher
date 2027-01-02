package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * أذونات التطبيق — شاشة واحدة:
 * زر «سماح للكل» بيطلب اللي ينفع يتطلب بالترتيب (إشعارات → تنبيهات دقيقة → بطارية)،
 * وتحته قايمة كل إذن بحالته وزرار لوحده. التطبيق شغال من غير أي إذن،
 * والحالة دايمًا ظاهرة في «ضبط → أذونات التطبيق».
 */
public class PermissionsActivity extends BaseActivity {
    private static final int RC_NOTIF = 4201;

    private static final String[] TITLES = {
            "التنبيهات",
            "التنبيه في دقيقته",
            "التنبيه يصحى معاك",
            "رنة الحصة",
            "ملفاتك وصورتك",
            "التنبيه يظهر فوق التطبيقات"};
    private static final String[] DESCS = {
            "محتاجين إذن الإشعارات عشان تنبيه الحصة يظهر على الشاشة.",
            "إذن التنبيهات الدقيقة بيخلي التنبيه ييجي في دقيقة الحصة بالظبط (بيفتح إعدادات النظام).",
            "استثناء البطارية بيمنع النظام إنه يوقف التنبيهات لما الموبايل ينام (بيفتح إعدادات النظام).",
            "رنة الحصص بتشتغل على قناة المنبه — مش محتاجة إذن.",
            "بنفتح منتقي النظام لاختيار صورتك — من غير وصول لكل ملفاتك.",
            "ده اللي بيخلي شاشة التنبيه تفتح فوق أي تطبيق تاني — اختياري بس بيسهّل كتير."};
    private static final int[] ICONS = {
            R.drawable.ic_bell, R.drawable.ic_calendar, R.drawable.ic_battery,
            R.drawable.ic_speaker, R.drawable.ic_pic, R.drawable.ic_calendar};

    private float d;
    private LinearLayout root;
    private final Handler h = new Handler();
    /** 0 = مفيش تدفق شغال، 1 = مستني إذن الإشعارات، 2 = مستني رجوع من التنبيهات الدقيقة، 3 = مستني رجوع من البطارية */
    private int phase = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        d = getResources().getDisplayMetrics().density;
        ((TextView) findViewById(R.id.pageTitle)).setText("أذونات التطبيق");
        ((TextView) findViewById(R.id.pageSub)).setText("دقيقة واحدة وتكون جاهز");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finishAll(); }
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

        // عنوان مختصر
        TextView head = new TextView(this);
        head.setText("أربع أذونات وتكون جاهز");
        head.setTextSize(16);
        head.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        head.setTextColor(0xFF123B3F);
        head.setGravity(Gravity.CENTER);
        root.addView(head);

        TextView sub = new TextView(this);
        sub.setText("محتاجينهم عشان تنبيه الحصة يرن في ميعاده — حتى والتطبيق مقفول.\nبعد كده مش هنسألك تاني، وتقدر تعدّلها من «ضبط».");
        sub.setTextSize(11.5f);
        sub.setTypeface(Ui.typeface(this, Ui.W_MED));
        sub.setTextColor(0xFF7E9A97);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = (int) (5 * d);
        slp.bottomMargin = (int) (16 * d);
        root.addView(sub, slp);

        root.addView(simpleRow(0));   // الإشعارات
        root.addView(simpleRow(1));   // المنبهات الدقيقة
        root.addView(simpleRow(2));   // البطارية
        root.addView(simpleRow(5));   // الظهور فوق التطبيقات
        root.addView(simpleRow(3));   // رنة الحصة (تلقائي)

        // زر «سماح للكل»
        TextView all = new TextView(this);
        all.setText("سماح للكل");
        all.setTextSize(16);
        all.setGravity(Gravity.CENTER);
        all.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        all.setTextColor(0xFFFFFFFF);
        all.setBackground(round(0xFF12A594, 16, 0, 0));
        all.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { allowAll(); }
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (52 * d));
        alp.topMargin = (int) (18 * d);
        root.addView(all, alp);

        TextView later = new TextView(this);
        later.setText("تخطي");
        later.setTextSize(14);
        later.setGravity(Gravity.CENTER);
        later.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        later.setTextColor(0xFF7CA8A4);
        later.setPadding(0, (int) (16 * d), 0, (int) (10 * d));
        later.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finishAll(); }
        });
        root.addView(later);

        // الباقي من ضبط
        TextView rest = new TextView(this);
        rest.setText("تقدر تعدّل أي إذن في أي وقت\nمن «ضبط → أذونات التطبيق»");
        rest.setTextSize(11.5f);
        rest.setTypeface(Ui.typeface(this, Ui.W_MED));
        rest.setTextColor(0xFF8AA8A4);
        rest.setGravity(Gravity.CENTER);
        rest.setLineSpacing(4 * d, 1f);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = (int) (10 * d);
        root.addView(rest, rlp);

        // إرشاد المصنّعين اللي بيقفلوا التنبيهات (شاومي/ريدمي وغيرهم)
        String mf = (android.os.Build.MANUFACTURER == null ? "" : android.os.Build.MANUFACTURER).toLowerCase();
        if (mf.contains("xiaomi") || mf.contains("redmi") || mf.contains("poco")
                || mf.contains("oppo") || mf.contains("vivo") || mf.contains("realme")
                || mf.contains("huawei") || mf.contains("honor") || mf.contains("infinix")
                || mf.contains("tecno")) {
            TextView guide = new TextView(this);
            guide.setText("خطوة زيادة على " + android.os.Build.MANUFACTURER + ":\n"
                    + "الإعدادات → التطبيقات → مرشد المعلم → التوفير التلقائي للطاقة: «بدون قيود»\n"
                    + "وكمان: السماح بالتشغيل التلقائي + قفل التطبيق في قائمة التشغيل الحديث.");
            guide.setTextSize(11.5f);
            guide.setTypeface(Ui.typeface(this, Ui.W_MED));
            guide.setTextColor(0xFF9A6A2E);
            guide.setBackground(round(0xFFFDF3E6, 14, 0xFFF2D9B0, 1));
            int gp = (int) (12 * d);
            guide.setPadding(gp, gp, gp, gp);
            guide.setLineSpacing(4 * d, 1f);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = (int) (14 * d);
            root.addView(guide, glp);
        }

        Ui.foot(this, root);
        Ui.fonts(root, this);
    }

    /** صف بسيط: أيقونة + عنوان + سطر + حالة/زرار */
    private View simpleRow(final int i) {
        boolean ok = granted(i);
        boolean real = (i < 3 || i == 5);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(round(0xFFFFFF, 18, 0xFFE7F3F1, 1));
        card.setElevation(1 * d);
        int p = (int) (14 * d);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = (int) (12 * d);
        card.setLayoutParams(clp);

        FrameLayout ic = new FrameLayout(this);
        ic.setBackground(round(0xFFE7F8F6, 22, 0, 0));
        ImageView im = new ImageView(this);
        im.setImageResource(ICONS[i]);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams((int) (20 * d), (int) (20 * d));
        ilp.gravity = Gravity.CENTER;
        ic.addView(im, ilp);
        LinearLayout.LayoutParams iclp = new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d));
        iclp.leftMargin = (int) (2 * d);
        card.addView(ic, iclp);

        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = (int) (10 * d);
        card.addView(txt, tlp);

        TextView t = new TextView(this);
        t.setText(TITLES[i]);
        t.setTextSize(14);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF123B3F);
        txt.addView(t);

        TextView dsc = new TextView(this);
        dsc.setText(DESCS[i]);
        dsc.setTextSize(11);
        dsc.setTypeface(Ui.typeface(this, Ui.W_MED));
        dsc.setTextColor(0xFF7E9A97);
        txt.addView(dsc);

        if (!real) {
            TextView chip = new TextView(this);
            chip.setText("تلقائي");
            chip.setTextSize(10.5f);
            chip.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            chip.setTextColor(0xFF7E9A97);
            chip.setBackground(round(0xFFF1F4F4, 10, 0xFFE0E8EA, 1));
            chip.setPadding((int) (9 * d), (int) (4 * d), (int) (9 * d), (int) (4 * d));
            card.addView(chip);
        } else if (ok) {
            TextView chip = new TextView(this);
            chip.setText("مفعّل ✓");
            chip.setTextSize(10.5f);
            chip.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            chip.setTextColor(0xFF1B7A45);
            chip.setBackground(round(0xFFE7F8EE, 10, 0xFFBEE9CF, 1));
            chip.setPadding((int) (9 * d), (int) (4 * d), (int) (9 * d), (int) (4 * d));
            card.addView(chip);
        } else {
            TextView btn = new TextView(this);
            btn.setText("سماح");
            btn.setTextSize(12.5f);
            btn.setGravity(Gravity.CENTER);
            btn.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            btn.setTextColor(0xFF0E9E93);
            btn.setBackground(round(0xFFEAF7F5, 12, 0, 0));
            btn.setPadding((int) (14 * d), (int) (7 * d), (int) (14 * d), (int) (7 * d));
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { ask(i); }
            });
            card.addView(btn);
        }
        return card;
    }

    /**
     * «سماح للكل» بيمشي على الخمسة بالترتيب:
     * ١ الإشعارات (نافذة) → ٢ التنبيهات الدقيقة (إعدادات) → ٣ استثناء البطارية (إعدادات)
     * → ٤ رنة الحصة (قناة المنبه — تتظبط لوحدها) → ٥ الصور (منتقي النظام — مفيش إذن).
     */
    private void allowAll() {
        if (!Perms.notifGranted(this)) {
            phase = 1;
            Perms.requestNotif(this, RC_NOTIF);
            return;
        }
        openExactThenBattery();
    }

    /** بعد البطارية: قناة الرنة ثم رسالة الصور ثم نكمل */
    private void finishRingerAndPhotos() {
        try { AlarmScheduler.ensureChannel(this); } catch (Exception e) { }
        phase = 0;
        render();
        Ui.toast(this, "الرنة اتظبطت على قناة المنبه، والصور بتتختار من منتقي النظام من غير إذن");
    }

    private void openExactThenBattery() {
        if (!Perms.exact(this)) {
            phase = 2;
            Perms.openExact(this);
            // لو النظام ما فتحش شاشة (بيرجع فورًا)، نكمّل بعد لحظة
            h.postDelayed(new Runnable() {
                public void run() {
                    if (phase == 2) openBattery();
                }
            }, 1500);
        } else {
            openBattery();
        }
    }

    private void openBattery() {
        if (!Perms.battery(this)) {
            phase = 3;
            Perms.openBattery(this);
            h.postDelayed(new Runnable() {
                public void run() {
                    if (phase == 3) finishRingerAndPhotos();
                }
            }, 1500);
        } else {
            openOverlayStep();
        }
    }

    /** آخر خطوة في «سماح للكل»: الظهور فوق التطبيقات */
    private void openOverlayStep() {
        if (!Perms.overlay(this)) {
            phase = 4;
            Perms.openOverlay(this);
            h.postDelayed(new Runnable() {
                public void run() {
                    if (phase == 4) { phase = 0; finishRingerAndPhotos(); }
                }
            }, 1500);
        } else {
            finishRingerAndPhotos();
        }
    }

    private boolean granted(int s) {
        if (s == 0) return Perms.notifGranted(this);
        if (s == 1) return Perms.exact(this);
        if (s == 2) return Perms.battery(this);
        if (s == 5) return Perms.overlay(this);
        return true; // الصوت والملفات مش محتاجين إذن نظام
    }

    private void ask(int s) {
        if (s == 0) { phase = 1; Perms.requestNotif(this, RC_NOTIF); }
        else if (s == 1) { phase = 2; Perms.openExact(this); }
        else if (s == 2) { phase = 3; Perms.openBattery(this); }
        else if (s == 5) { phase = 0; Perms.openOverlay(this); }
        else render();
    }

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
        if (root == null) return;
        render();
        if (phase == 2) {
            // رجعنا من إعدادات التنبيهات الدقيقة → نكمّل للبطارية
            h.postDelayed(new Runnable() {
                public void run() {
                    if (phase == 2) openBattery();
                }
            }, 600);
        } else if (phase == 3) {
            phase = 0;
            h.postDelayed(new Runnable() {
                public void run() { render(); }
            }, 400);
        }
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] p, int[] res) {
        super.onRequestPermissionsResult(rc, p, res);
        if (rc == RC_NOTIF) {
            phase = 0;
            render();
            if (!Perms.notifGranted(this)) return;   // المستخدم رفض — منكمّلش تلقائي
            h.postDelayed(new Runnable() {
                public void run() { openExactThenBattery(); }
            }, 500);
        }
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onBackPressed() { finishAll(); }
}
