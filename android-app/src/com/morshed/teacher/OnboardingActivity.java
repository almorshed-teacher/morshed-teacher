package com.morshed.teacher;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * شاشة أول فتح: بتعرض الأذونات الأربعة بالترتيب، كل واحد بنافذة أندرويد الرسمية،
 * وتقدر تتخطى أي واحد والتطبيق بيفضل شغال.
 */
public class OnboardingActivity extends Activity {
    private static final int RC_NOTIF = 1201;
    private static final int N = 4;

    private static final String[] TITLES = {
            "التنبيهات",
            "المنبهات الدقيقة",
            "البطارية بلا قيود",
            "الظهور فوق التطبيقات"
    };
    private static final String[] BODIES = {
            "عشان يوصلك تنبيه بداية الحصة على شاشة الموبايل وعلى شريط الإشعارات.",
            "عشان الرنة تجي في نفس دقيقة بداية الحصة بالظبط، مش متأخرة دقايق.",
            "عشان النظام ما يقفلش التطبيق وهو في الخلفية ويفوّت عليك رنة حصة.",
            "عشان شاشة الرنة تظهر فوق أي تطبيق تاني وانت بتستخدم الموبايل."
    };
    private static final String[] ACTIONS = {
            "السماح بالتنبيهات",
            "السماح بالمنبهات الدقيقة",
            "إلغاء قيود البطارية",
            "فتح إعدادات الظهور"
    };

    private int step = 0;
    private boolean waiting = false;

    private TextView tvCount, tvTitle, tvBody, tvStatus;
    private Button btnAllow, btnSkip;
    private LinearLayout dots;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
        show(0);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.bg_app);
        root.setPadding(dp(22), dp(34), dp(22), dp(24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView head = new TextView(this);
        head.setText("خطوات سريعة قبل ما نبدأ");
        head.setTextColor(0xFFFFFFFF);
        head.setTextSize(23);
        head.setTypeface(head.getTypeface(), android.graphics.Typeface.BOLD);
        head.setGravity(Gravity.CENTER);
        root.addView(head);

        TextView sub = new TextView(this);
        sub.setText("التطبيق محتاج ٤ أذونات عشان رنة الحصص تشتغل صح. كل واحدة هتفتح بنافذة أندرويد الرسمية، وتقدر تتخطى أي واحدة والتطبيق هيفضل شغال عادي.");
        sub.setTextColor(0xFFFFF3D6);
        sub.setTextSize(14);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(10), 0, dp(16));
        root.addView(sub);

        dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        root.addView(dots);

        tvCount = new TextView(this);
        tvCount.setTextColor(0xFF2A0E3F);
        tvCount.setTextSize(13);
        tvCount.setGravity(Gravity.CENTER);
        tvCount.setPadding(0, dp(14), 0, 0);
        root.addView(tvCount);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_setup);
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(8);
        root.addView(card, clp);

        tvTitle = new TextView(this);
        tvTitle.setTextColor(0xFFFFFFFF);
        tvTitle.setTextSize(21);
        tvTitle.setTypeface(tvTitle.getTypeface(), android.graphics.Typeface.BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        card.addView(tvTitle);

        tvBody = new TextView(this);
        tvBody.setTextColor(0xFFE9DDF3);
        tvBody.setTextSize(15);
        tvBody.setGravity(Gravity.CENTER);
        tvBody.setPadding(0, dp(10), 0, 0);
        card.addView(tvBody);

        tvStatus = new TextView(this);
        tvStatus.setTextSize(14);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, dp(12), 0, 0);
        card.addView(tvStatus);

        btnAllow = new Button(this);
        btnAllow.setTextColor(0xFFFFFFFF);
        btnAllow.setTextSize(16);
        btnAllow.setTypeface(btnAllow.getTypeface(), android.graphics.Typeface.BOLD);
        btnAllow.setBackgroundResource(R.drawable.btn_ok);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(16);
        card.addView(btnAllow, alp);
        btnAllow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (granted(step)) { advance(); return; }
                request(step);
            }
        });

        btnSkip = new Button(this);
        btnSkip.setText("تخطي");
        btnSkip.setTextColor(0xFFFFFFFF);
        btnSkip.setTextSize(15);
        btnSkip.setBackgroundResource(R.drawable.btn_round);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(12);
        slp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(btnSkip, slp);
        btnSkip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { advance(); }
        });

        Button skipAll = new Button(this);
        skipAll.setText("تخطي الباقي وابدأ");
        skipAll.setTextColor(0xFF2A0E3F);
        skipAll.setTextSize(14);
        skipAll.setBackgroundColor(0x00000000);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        klp.topMargin = dp(4);
        klp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(skipAll, klp);
        skipAll.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { done(); }
        });

        // ScrollView عشان المحتوى ما يتقطعش على الشاشات الصغيرة أو مع تكبير الخط
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_app);
        sv.setFillViewport(true);
        root.setBackgroundColor(0x00000000);
        sv.addView(root, new android.widget.ScrollView.LayoutParams(
                android.widget.ScrollView.LayoutParams.MATCH_PARENT,
                android.widget.ScrollView.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    private void show(int i) {
        step = i;
        tvCount.setText("خطوة " + (i + 1) + " من " + N);
        tvTitle.setText(TITLES[i]);
        tvBody.setText(BODIES[i]);
        boolean ok = granted(i);
        if (ok) {
            tvStatus.setText("مفعّل ✓");
            tvStatus.setTextColor(0xFF7BE3A2);
            btnAllow.setText("التالي");
            btnSkip.setVisibility(View.GONE);
        } else {
            tvStatus.setText("مش مفعّل");
            tvStatus.setTextColor(0xFFFFC24B);
            btnAllow.setText(ACTIONS[i]);
            btnSkip.setText(i + 1 >= N ? "تخطي وابدأ" : "تخطي");
            btnSkip.setVisibility(View.VISIBLE);
        }
        dots.removeAllViews();
        for (int d = 0; d < N; d++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(d == i ? 22 : 8), dp(8));
            lp.setMargins(dp(3), 0, dp(3), 0);
            dot.setLayoutParams(lp);
            dot.setBackgroundColor(d == i ? 0xFFFFFFFF : 0x66FFFFFF);
            dots.addView(dot);
        }
    }

    private boolean granted(int i) {
        switch (i) {
            case 0: return Perms.notifGranted(this);
            case 1: return Perms.exact(this);
            case 2: return Perms.battery(this);
            case 3: return Perms.overlay(this);
        }
        return true;
    }

    private void request(int i) {
        waiting = true;
        switch (i) {
            case 0:
                if (Build.VERSION.SDK_INT >= 33) Perms.requestNotif(this, RC_NOTIF);
                else Perms.openNotif(this);
                break;
            case 1: Perms.openExact(this); break;
            case 2: Perms.openBattery(this); break;
            case 3: Perms.openOverlay(this); break;
        }
    }

    private void advance() {
        if (step + 1 >= N) { done(); return; }
        show(step + 1);
    }

    private void done() {
        Prefs.setOnboarded(this);
        try { startActivity(new Intent(this, MainActivity.class)); } catch (Exception e) { }
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == RC_NOTIF) {
            waiting = false;
            if (granted(0)) { Toast.makeText(this, "تم تفعيل التنبيهات", Toast.LENGTH_SHORT).show(); advance(); }
            else show(0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!waiting) return;
        waiting = false;
        if (granted(step)) advance();
        else show(step);
    }

    @Override
    public void onBackPressed() {
        done();
    }
}
