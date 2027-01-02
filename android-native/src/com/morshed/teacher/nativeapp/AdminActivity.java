package com.morshed.teacher.nativeapp;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * لوحة التحكم — نفس شاشة الإدارة في الموقع (account.html):
 * المشتركين (بحث، تفعيل ترم، إيقاف، تصفير كلمة السر)، الأكواد، والمدفوعات.
 * محمية على السيرفر بـam_i_admin — أي حد غير أدمن بيشوف «مش مسموح».
 */
public class AdminActivity extends BaseActivity {
    private static final String TERM = "الترم الثاني 2026/2027";
    private static final int DAYS = 120;

    private float d;
    private LinearLayout box;
    private LinearLayout tabsRow;
    private JSONArray teachers = new JSONArray();
    private int tab = 0;
    private boolean admin = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        d = getResources().getDisplayMetrics().density;
        ((TextView) findViewById(R.id.pageTitle)).setText("لوحة التحكم");
        ((TextView) findViewById(R.id.pageSub)).setText("للإدارة");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new android.content.Intent(AdminActivity.this, SettingsActivity.class));
            }
        });
        box = (LinearLayout) findViewById(R.id.listBox);
        gate();
    }

    /** سطر تشخيص صغير — بيبان في الشاشة عشان أي سكرين شوت يوضّح السبب */
    private String diag(String raw) {
        String email = "";
        try { email = Prefs.p(this).getString("sb_email", ""); } catch (Exception e) { }
        String em = (email == null || email.length() == 0 || "null".equals(email)) ? "—" : email;
        return "تشخيص: داخل=" + (Sync.signedIn(this) ? "أيوه" : "لأ")
                + " • الحساب=" + em
                + " • " + Sync.tokenState(this)
                + " • رد السيرفر=" + raw;
    }

    private View loginButton() {
        TextView b = new TextView(this);
        b.setText("تسجيل الدخول");
        b.setTextSize(14);
        b.setGravity(android.view.Gravity.CENTER);
        b.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        b.setTextColor(0xFFFFFFFF);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setColor(0xFF12A594);
        g.setCornerRadius(14 * getResources().getDisplayMetrics().density);
        b.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (46 * getResources().getDisplayMetrics().density));
        lp.topMargin = (int) (10 * getResources().getDisplayMetrics().density);
        b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new android.content.Intent(AdminActivity.this, LoginActivity.class));
            }
        });
        return b;
    }

    private View retryButton() {
        TextView b = new TextView(this);
        b.setText("إعادة المحاولة");
        b.setTextSize(14);
        b.setGravity(android.view.Gravity.CENTER);
        b.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        b.setTextColor(0xFFFFFFFF);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setColor(0xFF12A594);
        g.setCornerRadius(14 * getResources().getDisplayMetrics().density);
        b.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (46 * getResources().getDisplayMetrics().density));
        lp.topMargin = (int) (14 * getResources().getDisplayMetrics().density);
        b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { gate(); }
        });
        return b;
    }

    /** التحقق من صلاحية الأدمن على السيرفر قبل أي حاجة */
    private void gate() {
        box.removeAllViews();
        box.addView(center("بنتأكد من الصلاحية…"));
        new Thread(new Runnable() {
            public void run() {
                try { Sync.ensureSession(AdminActivity.this); } catch (Exception e) { }
                final Object r = Sync.rpc(AdminActivity.this, "am_i_admin", new JSONObject());
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (r == null) {
                            box.removeAllViews();
                            boolean in = Sync.signedIn(AdminActivity.this);
                            box.addView(center(in
                                    ? "مش قادر أوصل للسيرفر.\nاتأكد من النت وجرّب تاني.\n\n" + diag("null")
                                    : "الجلسة انتهت — سجّل دخول تاني.\n\n" + diag("null")));
                            box.addView(in ? retryButton() : loginButton());
                            if (in) box.addView(loginButton());
                            Ui.foot(AdminActivity.this, box);
                            return;
                        }
                        admin = toBool(r);
                        Prefs.setAdmin(AdminActivity.this, admin);
                        if (!admin) {
                            box.removeAllViews();
                            box.addView(center("الصفحة دي للإدارة بس.\nالحساب المسجل مش أدمن على السيرفر.\n\n"
                                    + diag(String.valueOf(r))));
                            box.addView(retryButton());
                            Ui.foot(AdminActivity.this, box);
                            return;
                        }
                        loadTeachers();
                    }
                });
            }
        }).start();
    }

    private boolean toBool(Object r) {
        if (r instanceof JSONObject) {
            JSONObject o = (JSONObject) r;
            return o.optBoolean("am_i_admin", o.optBoolean("value", false));
        }
        if (r instanceof Boolean) return (Boolean) r;
        return false;
    }

    private void loadTeachers() {
        box.removeAllViews();
        box.addView(center("بنجهز اللوحة…"));
        new Thread(new Runnable() {
            public void run() {
                final Object r = Sync.rpc(AdminActivity.this, "admin_list_teachers", new JSONObject());
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (r instanceof JSONArray) teachers = (JSONArray) r;
                        else teachers = new JSONArray();
                        render();
                    }
                });
            }
        }).start();
    }

    private void render() {
        box.removeAllViews();

        // أرقام سريعة
        int active = 0, soon = 0;
        long week = 7L * 86400000L;
        for (int i = 0; i < teachers.length(); i++) {
            JSONObject t = teachers.optJSONObject(i);
            if (t == null) continue;
            if ("active".equals(t.optString("status"))) {
                active++;
                String ex = t.optString("expires_at", "");
                try {
                    Date e = parse(ex);
                    if (e != null && e.getTime() - System.currentTimeMillis() < week) soon++;
                } catch (Exception x) { }
            }
        }
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statBox(ar(active), "مشترك نشط"));
        stats.addView(statBox(ar(teachers.length()), "إجمالي المعلمين"));
        stats.addView(statBox(ar(soon), "ينتهي قريب"));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = (int) (12 * d);
        box.addView(stats, slp);

        // التبويبات
        LinearLayout tabsWrap = new LinearLayout(this);
        tabsWrap.setOrientation(LinearLayout.VERTICAL);
        String[] names = {"المشتركين", "الأكواد", "المدفوعات", "إحصائيات التطبيق"};
        LinearLayout tabsRow = null;
        for (int i = 0; i < names.length; i++) {
            if (i % 2 == 0) {
                tabsRow = new LinearLayout(this);
                tabsRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) rlp.topMargin = (int) (6 * d);
                tabsWrap.addView(tabsRow, rlp);
            }
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextSize(12.5f);
            t.setGravity(Gravity.CENTER);
            t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            t.setPadding((int) (4 * d), (int) (11 * d), (int) (4 * d), (int) (11 * d));
            styleTab(t, i == tab);
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { tab = idx; render(); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 1) lp.setMarginStart((int) (6 * d));
            tabsRow.addView(t, lp);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = (int) (12 * d);
        box.addView(tabsWrap, tlp);

        if (tab == 0) subscribers();
        else if (tab == 1) codes();
        else if (tab == 2) payments();
        else stats();

        Ui.foot(this, box);
        Ui.fonts(box, this);
    }

    // ---------- المشتركين ----------

    private void subscribers() {
        final EditText q = new EditText(this);
        q.setHint("ابحث برقم الموبايل أو الاسم");
        q.setTextSize(14);
        q.setBackground(round(0xFFFFFFFF, 14, 0xFFE7F3F1, 1));
        q.setPadding((int) (12 * d), (int) (10 * d), (int) (12 * d), (int) (10 * d));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlp.bottomMargin = (int) (10 * d);
        box.addView(q, qlp);

        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        box.addView(list);
        fillList(list, "");

        q.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable e) { fillList(list, e.toString()); }
        });
    }

    private void fillList(LinearLayout list, String query) {
        list.removeAllViews();
        String qd = Sync.normNum(query);
        String ql = query == null ? "" : query.trim().toLowerCase();
        int shown = 0;
        for (int i = 0; i < teachers.length(); i++) {
            final JSONObject t = teachers.optJSONObject(i);
            if (t == null) continue;
            String phone = Sync.normNum(t.optString("phone", ""));
            String name = t.optString("full_name", "");
            if (ql.length() > 0 && !(qd.length() > 0 && phone.contains(qd))
                    && !name.toLowerCase().contains(ql)) continue;
            list.addView(row(t));
            shown++;
        }
        if (shown == 0) list.addView(center("مفيش معلم بالرقم أو الاسم ده"));
    }

    private View row(final JSONObject t) {
        boolean on = "active".equals(t.optString("status"));
        String name = t.optString("full_name", "");
        if (name.length() == 0) name = "بدون اسم";
        if (t.optBoolean("is_admin", false)) name += " · إدارة";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 16, 0xFFE7F3F1, 1));
        int p = (int) (12 * d);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        card.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView nm = new TextView(this);
        nm.setText(name);
        nm.setTextSize(14);
        nm.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        nm.setTextColor(0xFF123B3F);
        head.addView(nm, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tag = new TextView(this);
        tag.setTextSize(10.5f);
        tag.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        tag.setTextColor(on ? 0xFF1B7A45 : 0xFFA08A5E);
        tag.setBackground(round(on ? 0xFFE7F8EE : 0xFFFDF6E7, 9,
                on ? 0xFFBEE9CF : 0xFFF0E2C2, 1));
        tag.setPadding((int) (8 * d), (int) (4 * d), (int) (8 * d), (int) (4 * d));
        String ex = t.optString("expires_at", "");
        String exTxt = "";
        try {
            Date e = parse(ex);
            if (e != null) exTxt = new SimpleDateFormat("d/M/yyyy", Locale.US).format(e);
        } catch (Exception x) { }
        tag.setText(on ? ("ينتهي " + exTxt) : "مش مشترك");
        head.addView(tag);
        card.addView(head);

        TextView ph = new TextView(this);
        ph.setText(t.optString("phone", ""));
        ph.setTextSize(12);
        ph.setTypeface(Ui.typeface(this, Ui.W_MED));
        ph.setTextColor(0xFF7E9A97);
        ph.setTextDirection(View.TEXT_DIRECTION_LTR);
        ph.setPadding(0, (int) (4 * d), 0, (int) (8 * d));
        card.addView(ph);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.addView(miniBtn(on ? "إيقاف" : "تفعيل ترم", 0xFF0E9E93, !on, new View.OnClickListener() {
            public void onClick(View v) { setSub(t, on ? "stopped" : "active"); }
        }));
        btns.addView(miniBtn("تصفير كلمة السر", 0xFF7CA8A4, false, new View.OnClickListener() {
            public void onClick(View v) { resetPw(t); }
        }));
        card.addView(btns);
        return card;
    }

    private void setSub(final JSONObject t, final String status) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    JSONObject p = new JSONObject();
                    p.put("p_teacher_id", t.optString("teacher_id", t.optString("id", "")));
                    p.put("p_status", status);
                    if ("active".equals(status)) {
                        p.put("p_expires_at", isoAfterDays(DAYS));
                    }
                    final Object r = Sync.rpc(AdminActivity.this, "admin_set_subscription", p);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (r == null) Ui.toast(AdminActivity.this, "مش قادر أنفّذ — جرّب تاني");
                            else loadTeachers();
                        }
                    });
                } catch (Exception e) { }
            }
        }).start();
    }

    private void resetPw(final JSONObject t) {
        new android.app.AlertDialog.Builder(this)
                .setMessage("تعمل كلمة سر جديدة لـ " + t.optString("full_name", t.optString("phone", "")) + "؟")
                .setPositiveButton("اعمل", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface dg, int w) {
                        new Thread(new Runnable() {
                            public void run() {
                                try {
                                    JSONObject p = new JSONObject();
                                    p.put("p_teacher_id", t.optString("teacher_id", t.optString("id", "")));
                                    final Object r = Sync.rpc(AdminActivity.this, "admin_reset_password", p);
                                    final String pw = (r instanceof JSONObject)
                                            ? ((JSONObject) r).optString("password", "") : "";
                                    runOnUiThread(new Runnable() {
                                        public void run() {
                                            if (pw.length() == 0) {
                                                Ui.toast(AdminActivity.this, "مش قادر أعمل كلمة سر جديدة");
                                                return;
                                            }
                                            new android.app.AlertDialog.Builder(AdminActivity.this)
                                                    .setTitle("كلمة السر الجديدة")
                                                    .setMessage(pw + "\n\nسلّمها للمعلم — مش هتظهر تاني.")
                                                    .setPositiveButton("تمام", null)
                                                    .show();
                                        }
                                    });
                                } catch (Exception e) { }
                            }
                        }).start();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // ---------- الأكواد ----------

    private void codes() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 16, 0xFFE7F3F1, 1));
        int p = (int) (14 * d);
        card.setPadding(p, p, p, p);
        box.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView t = new TextView(this);
        t.setText("اعمل أكواد جديدة");
        t.setTextSize(15);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF123B3F);
        t.setPadding(0, 0, 0, (int) (10 * d));
        card.addView(t);

        final EditText cnt = new EditText(this);
        cnt.setText("10");
        cnt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        cnt.setGravity(Gravity.CENTER);
        cnt.setTextSize(20);
        cnt.setTextDirection(View.TEXT_DIRECTION_LTR);
        card.addView(cnt, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout out = new LinearLayout(this);
        out.setOrientation(LinearLayout.VERTICAL);
        out.setPadding(0, (int) (12 * d), 0, 0);

        TextView gen = miniBtn("اعمل الأكواد", 0xFFFFFFFF, true, new View.OnClickListener() {
            public void onClick(View v) { genCodes(cnt, out); }
        });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        glp.topMargin = (int) (10 * d);
        card.addView(gen, glp);
        card.addView(out);

        TextView note = new TextView(this);
        note.setText("الكود بيتفعّل مرة واحدة، ويفتح ترم كامل.");
        note.setTextSize(11);
        note.setTypeface(Ui.typeface(this, Ui.W_MED));
        note.setTextColor(0xFF9AB6B3);
        note.setPadding(0, (int) (12 * d), 0, 0);
        card.addView(note);
    }

    private void genCodes(EditText cnt, final LinearLayout out) {
        int n;
        try { n = Integer.parseInt(Sync.normNum(cnt.getText().toString())); }
        catch (Exception e) { n = 10; }
        if (n < 1 || n > 50) { Ui.toast(this, "من ١ لـ ٥٠ كود في المرة"); return; }
        out.removeAllViews();
        out.addView(center("بنعمل الأكواد…"));
        final int count = n;
        new Thread(new Runnable() {
            public void run() {
                try {
                    JSONObject p = new JSONObject();
                    p.put("p_count", count);
                    p.put("p_term", TERM);
                    p.put("p_duration_days", DAYS);
                    final Object r = Sync.rpc(AdminActivity.this, "admin_generate_codes", p);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            out.removeAllViews();
                            if (!(r instanceof JSONArray)) {
                                out.addView(center("مش قادر أعمل أكواد — جرّب تاني"));
                                return;
                            }
                            JSONArray a = (JSONArray) r;
                            StringBuilder sb = new StringBuilder();
                            for (int i = 0; i < a.length(); i++) {
                                Object o = a.opt(i);
                                String code = (o instanceof JSONObject)
                                        ? ((JSONObject) o).optString("code", "") : String.valueOf(o);
                                if (code.length() > 0) sb.append(code).append("   ");
                            }
                            TextView codes = new TextView(AdminActivity.this);
                            codes.setText(sb.toString().trim());
                            codes.setTextSize(15);
                            codes.setTypeface(Ui.typeface(AdminActivity.this, Ui.W_BOLD));
                            codes.setTextColor(0xFF123B3F);
                            codes.setTextDirection(View.TEXT_DIRECTION_LTR);
                            codes.setLineSpacing(6 * d, 1f);
                            out.addView(codes);
                            TextView done = new TextView(AdminActivity.this);
                            done.setText("دول " + ar(a.length()) + " كود جداد.");
                            done.setTextSize(11);
                            done.setTextColor(0xFF9AB6B3);
                            done.setPadding(0, (int) (8 * d), 0, 0);
                            out.addView(done);
                        }
                    });
                } catch (Exception e) { }
            }
        }).start();
    }

    // ---------- المدفوعات ----------

    private void payments() {
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        box.addView(list);
        list.addView(center("بنحمل المدفوعات…"));
        new Thread(new Runnable() {
            public void run() {
                JSONArray all = new JSONArray();
                String[] states = {"pending", "approved", "rejected"};
                for (int s = 0; s < states.length; s++) {
                    try {
                        JSONObject p = new JSONObject();
                        p.put("p_status", states[s]);
                        Object r = Sync.rpc(AdminActivity.this, "admin_list_proofs", p);
                        if (r instanceof JSONArray) {
                            JSONArray a = (JSONArray) r;
                            for (int i = 0; i < a.length(); i++) {
                                JSONObject o = a.optJSONObject(i);
                                if (o == null) continue;
                                o.put("_status", states[s]);
                                all.put(o);
                            }
                        }
                    } catch (Exception e) { }
                }
                final JSONArray data = all;
                runOnUiThread(new Runnable() {
                    public void run() {
                        list.removeAllViews();
                        if (data.length() == 0) { list.addView(center("مفيش مدفوعات لسه")); return; }
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject o = data.optJSONObject(i);
                            if (o != null) list.addView(proofRow(o));
                        }
                    }
                });
            }
        }).start();
    }

    private View proofRow(final JSONObject o) {
        String st = o.optString("_status", "");
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 16, 0xFFE7F3F1, 1));
        int p = (int) (12 * d);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        card.setLayoutParams(lp);

        TextView t = new TextView(this);
        String name = o.optString("full_name", o.optString("teacher_name", ""));
        String phone = o.optString("phone", o.optString("sender_number", ""));
        t.setText((name.length() > 0 ? name + " · " : "") + phone);
        t.setTextSize(13.5f);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        t.setTextColor(0xFF123B3F);
        card.addView(t);

        TextView m = new TextView(this);
        String method = o.optString("method", "");
        String amount = o.optString("amount", "");
        String when = o.optString("created_at", "");
        m.setText((method.length() > 0 ? method : "دفعة")
                + (amount.length() > 0 ? " · " + amount : "")
                + (when.length() > 4 ? " · " + when.substring(0, 10) : "")
                + " · " + ("pending".equals(st) ? "منتظر" : ("approved".equals(st) ? "مقبول" : "مرفوض")));
        m.setTextSize(11.5f);
        m.setTextColor(0xFF7E9A97);
        m.setPadding(0, (int) (4 * d), 0, (int) (8 * d));
        card.addView(m);

        if ("pending".equals(st)) {
            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            btns.addView(miniBtn("موافقة", 0xFFFFFFFF, true, new View.OnClickListener() {
                public void onClick(View v) { review(o, "approved"); }
            }));
            btns.addView(miniBtn("رفض", 0xFF7CA8A4, false, new View.OnClickListener() {
                public void onClick(View v) { review(o, "rejected"); }
            }));
            card.addView(btns);
        }
        return card;
    }

    private void review(final JSONObject o, final String status) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    JSONObject p = new JSONObject();
                    p.put("p_id", o.optString("id", o.optString("proof_id", "")));
                    p.put("p_status", status);
                    final Object r = Sync.rpc(AdminActivity.this, "admin_review_proof", p);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (r == null) Ui.toast(AdminActivity.this, "مش قادر أنفّذ — جرّب تاني");
                            else { tab = 2; render(); }
                        }
                    });
                } catch (Exception e) { }
            }
        }).start();
    }

    // ---------- إحصائيات التطبيق ----------

    private void stats() {
        final LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.VERTICAL);
        box.addView(holder);
        holder.addView(center("بنجهز الأرقام…"));
        new Thread(new Runnable() {
            public void run() {
                final Object r = Sync.rpc(AdminActivity.this, "admin_stats_auth", new JSONObject());
                runOnUiThread(new Runnable() {
                    public void run() {
                        holder.removeAllViews();
                        if (!(r instanceof JSONObject)) {
                            holder.addView(center("الإحصائيات لسه مش مفعّلة على السيرفر"));
                            return;
                        }
                        JSONObject o = (JSONObject) r;
                        LinearLayout nums = new LinearLayout(AdminActivity.this);
                        nums.setOrientation(LinearLayout.HORIZONTAL);
                        nums.addView(statBox(ar(o.optInt("opens_total", 0)), "فتح للتطبيق"));
                        nums.addView(statBox(ar(o.optInt("total_devices", 0)), "أجهزة"));
                        nums.addView(statBox(ar(o.optInt("active_30", 0)), "نشط ٣٠ يوم"));
                        holder.addView(nums);

                        LinearLayout nums2 = new LinearLayout(AdminActivity.this);
                        nums2.setOrientation(LinearLayout.HORIZONTAL);
                        nums2.addView(statBox(ar(o.optInt("installed", 0)), "تثبيت"));
                        nums2.addView(statBox(ar(o.optInt("new_7", 0)), "جديد ٧ أيام"));
                        JSONObject plat = o.optJSONObject("by_platform");
                        String ptxt = plat == null ? "—" : ("أندرويد " + ar(plat.optInt("android", 0))
                                + " · كمبيوتر " + ar(plat.optInt("desktop", 0)));
                        nums2.addView(statBox(ptxt, "المنصات"));
                        LinearLayout.LayoutParams n2lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        n2lp.topMargin = (int) (8 * d);
                        holder.addView(nums2, n2lp);

                        // رسم بياني يومي
                        JSONArray daily = o.optJSONArray("daily");
                        if (daily != null && daily.length() > 0) {
                            LinearLayout card = new LinearLayout(AdminActivity.this);
                            card.setOrientation(LinearLayout.VERTICAL);
                            card.setBackground(round(0xFFFFFFFF, 16, 0xFFE7F3F1, 1));
                            int p = (int) (12 * d);
                            card.setPadding(p, p, p, p);
                            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            clp.topMargin = (int) (12 * d);
                            holder.addView(card, clp);

                            TextView t = new TextView(AdminActivity.this);
                            t.setText("فتح التطبيق يوم بيوم");
                            t.setTextSize(13);
                            t.setTypeface(Ui.typeface(AdminActivity.this, Ui.W_BOLD));
                            t.setTextColor(0xFF123B3F);
                            t.setPadding(0, 0, 0, (int) (10 * d));
                            card.addView(t);

                            int max = 1;
                            for (int i = 0; i < daily.length(); i++) {
                                JSONObject dd = daily.optJSONObject(i);
                                if (dd != null) max = Math.max(max, dd.optInt("c", 0));
                            }
                            LinearLayout bars = new LinearLayout(AdminActivity.this);
                            bars.setOrientation(LinearLayout.HORIZONTAL);
                            bars.setGravity(Gravity.BOTTOM);
                            bars.setLayoutParams(new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, (int) (120 * d)));
                            for (int i = 0; i < daily.length(); i++) {
                                JSONObject dd = daily.optJSONObject(i);
                                if (dd == null) continue;
                                int c = dd.optInt("c", 0);
                                int h = Math.max((int) (4 * d), (int) (100 * d * c / max));
                                LinearLayout col = new LinearLayout(AdminActivity.this);
                                col.setOrientation(LinearLayout.VERTICAL);
                                col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

                                TextView num = new TextView(AdminActivity.this);
                                num.setText(c > 0 ? ar(c) : "");
                                num.setTextSize(8.5f);
                                num.setTextColor(0xFF2FA095);
                                num.setGravity(Gravity.CENTER);
                                col.addView(num);

                                View bar = new View(AdminActivity.this);
                                bar.setBackground(round(0xFF12A594, 5, 0, 0));
                                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                                        (int) (14 * d), h);
                                col.addView(bar, blp);

                                TextView lab = new TextView(AdminActivity.this);
                                lab.setText(dd.optString("d", ""));
                                lab.setTextSize(8);
                                lab.setTextColor(0xFF9AB6B3);
                                lab.setGravity(Gravity.CENTER);
                                lab.setPadding(0, (int) (3 * d), 0, 0);
                                col.addView(lab);

                                LinearLayout.LayoutParams colp = new LinearLayout.LayoutParams(0,
                                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                                bars.addView(col, colp);
                            }
                            card.addView(bars);
                        }
                    }
                });
            }
        }).start();
    }

    // ---------- أدوات ----------

    private View statBox(String num, String label) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(0xFFFFFFFF, 16, 0xFFE7F3F1, 1));
        int p = (int) (10 * d);
        b.setPadding(p, p, p, p);
        TextView n = new TextView(this);
        n.setText(num);
        n.setTextSize(20);
        n.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        n.setTextColor(0xFF0E9E93);
        b.addView(n);
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextSize(10.5f);
        l.setTypeface(Ui.typeface(this, Ui.W_MED));
        l.setTextColor(0xFF7E9A97);
        b.addView(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd((int) (8 * d));
        b.setLayoutParams(lp);
        return b;
    }

    private void styleTab(TextView t, boolean on) {
        t.setTextColor(on ? 0xFFFFFFFF : 0xFF0E7C74);
        t.setBackground(round(on ? 0xFF12A594 : 0xFFFFFFFF, 12,
                on ? 0xFF12A594 : 0xFFE1EDEB, 1));
    }

    private TextView miniBtn(String text, int color, boolean filled, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(12.5f);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        if (filled) {
            t.setTextColor(color);
            t.setBackground(round(0xFF12A594, 12, 0, 0));
        } else {
            t.setTextColor(color);
            t.setBackground(round(0xFFF1F7F6, 12, 0xFFE1EDEB, 1));
        }
        t.setPadding((int) (14 * d), (int) (9 * d), (int) (14 * d), (int) (9 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd((int) (8 * d));
        t.setLayoutParams(lp);
        t.setOnClickListener(l);
        return t;
    }

    private TextView center(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(this, Ui.W_MED));
        t.setTextColor(0xFF7E9A97);
        t.setPadding(0, (int) (24 * d), 0, (int) (24 * d));
        return t;
    }

    private GradientDrawable round(int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(radiusDp * d);
        if (strokeDp > 0) g.setStroke((int) (strokeDp * d), stroke);
        return g;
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

    private Date parse(String iso) {
        if (iso == null || iso.length() < 10) return null;
        try {
            String s = iso.replace("Z", "").replace(" ", "T");
            if (s.length() > 19) s = s.substring(0, 19);
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            return f.parse(s);
        } catch (Exception e) { return null; }
    }

    private String isoAfterDays(int days) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return f.format(new Date(System.currentTimeMillis() + days * 86400000L));
    }
}
