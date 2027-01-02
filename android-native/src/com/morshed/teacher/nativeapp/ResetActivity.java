package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * «نسيت كلمة السر» — شاشة جوه التطبيق (مش لينك واتساب):
 * بندخل الرقم، بنتأكد إنه مسجل على السيرفر، وبعدها بنوضّح الخطوة اللي بعدها
 * وبنبعت طلب إعادة التعيين للإدارة بضغطة واحدة.
 */
public class ResetActivity extends BaseActivity {

    private float d;
    private EditText phone;
    private TextView state, action;
    private String checked = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        build();
    }

    private int col(int id) { return getResources().getColor(id); }

    private GradientDrawable round(int fill, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(r * d);
        if (stroke != 0) g.setStroke((int) (sw * d), stroke);
        return g;
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(col(R.color.bg));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * d);
        root.setPadding(pad, (int) (20 * d), pad, (int) (20 * d));
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView h = new TextView(this);
        h.setText("نسيت كلمة السر");
        h.setTextSize(20);
        h.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        h.setTextColor(col(R.color.ink));
        h.setGravity(Gravity.CENTER);
        root.addView(h);

        TextView sub = new TextView(this);
        sub.setText("اكتب رقم الموبايل اللي سجلت بيه وهنوضّحلك الخطوة الجاية");
        sub.setTextSize(12.5f);
        sub.setTypeface(Ui.typeface(this, Ui.W_MED));
        sub.setTextColor(0xFF7E9A97);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = (int) (6 * d);
        slp.bottomMargin = (int) (16 * d);
        root.addView(sub, slp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 20, 0xFFE7F3F1, 1));
        int p = (int) (16 * d);
        card.setPadding(p, p, p, p);
        root.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView lab = new TextView(this);
        lab.setText("رقم الموبايل");
        lab.setTextSize(11.5f);
        lab.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        lab.setTextColor(0xFF7E9A97);
        card.addView(lab);

        phone = new EditText(this);
        phone.setTextSize(14);
        phone.setTypeface(Ui.typeface(this, Ui.W_MED));
        phone.setTextColor(0xFF1F2A2E);
        phone.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        phone.setBackgroundResource(R.drawable.bg_field);
        phone.setInputType(InputType.TYPE_CLASS_PHONE);
        phone.setSingleLine(true);
        phone.setPadding((int) (14 * d), 0, (int) (14 * d), 0);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        elp.topMargin = (int) (6 * d);
        card.addView(phone, elp);

        state = new TextView(this);
        state.setTextSize(12.5f);
        state.setTypeface(Ui.typeface(this, Ui.W_MED));
        state.setTextColor(0xFF5C7A77);
        state.setVisibility(View.GONE);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = (int) (12 * d);
        card.addView(state, stlp);

        action = new TextView(this);
        action.setText("تحقق من الرقم");
        action.setTextSize(15);
        action.setGravity(Gravity.CENTER);
        action.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        action.setTextColor(0xFFFFFFFF);
        action.setBackground(round(0xFF12A594, 14, 0, 0));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (48 * d));
        alp.topMargin = (int) (16 * d);
        card.addView(action, alp);
        action.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { check(); }
        });

        TextView back = new TextView(this);
        back.setText("رجوع لتسجيل الدخول");
        back.setTextSize(13);
        back.setGravity(Gravity.CENTER);
        back.setTypeface(Ui.typeface(this, Ui.W_MED));
        back.setTextColor(0xFF7E9A97);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = (int) (14 * d);
        root.addView(back, blp);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });

        setContentView(sv);
        Ui.fonts(sv, this);
    }

    private void check() {
        final String num = Sync.normNum(phone.getText().toString());
        if (num.length() < 10) {
            Ui.toast(this, "اكتب رقم موبايل صحيح");
            return;
        }
        state.setVisibility(View.VISIBLE);
        state.setText("بنتأكد من الرقم…");
        new Thread(new Runnable() {
            public void run() {
                org.json.JSONObject body = new org.json.JSONObject();
                final boolean found;
                try {
                    body.put("p_phone", num);
                } catch (Exception e) { }
                Object r = Sync.rpcPublic(ResetActivity.this, "phone_registered", body);
                found = r instanceof org.json.JSONObject
                        && (((org.json.JSONObject) r).optBoolean("value", false)
                        || ((org.json.JSONObject) r).optBoolean("phone_registered", false));
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (found) {
                            checked = num;
                            state.setText("الرقم مسجل عندنا ✓\n"
                                    + "إعادة التعيين بتتم من الإدارة: بتتعيّن لك كلمة سر جديدة وتوصلك على واتساب.\n"
                                    + "اضغط «ابعت طلب إعادة التعيين» وهنفتحلك رسالة جاهزة فيها رقمك.");
                            action.setText("ابعت طلب إعادة التعيين");
                            action.setOnClickListener(new View.OnClickListener() {
                                public void onClick(View v) { sendRequest(); }
                            });
                        } else {
                            state.setText("الرقم ده مش مسجل عندنا.\n"
                                    + "لو أول مرة ليك، ارجع واعمل «إنشاء حساب لأول مرة».");
                        }
                    }
                });
            }
        }).start();
    }

    private void sendRequest() {
        String txt = "طلب إعادة تعيين كلمة سر — مرشد المعلم\nالرقم: " + checked;
        try {
            Intent wa = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(
                    "https://wa.me/201212100188?text=" + android.net.Uri.encode(txt)));
            wa.setPackage("com.whatsapp");
            startActivity(wa);
            return;
        } catch (Exception e) { }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(
                    "https://wa.me/201212100188?text=" + android.net.Uri.encode(txt))));
        } catch (Exception e2) {
            Ui.toast(this, "مش قادر أفتح واتساب");
        }
    }
}
