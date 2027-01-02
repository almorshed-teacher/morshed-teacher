package com.morshed.teacher.nativeapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.Locale;

/** جدولك — شبكة ٧ حصص × أيام العمل زي ١٢٩٩ */
public class ScheduleActivity extends BaseActivity {
    public static final int PERIODS = 7;
    private static final String[] AR = {"", "١", "٢", "٣", "٤", "٥", "٦", "٧"};

    private LinearLayout box;
    private float d;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        d = getResources().getDisplayMetrics().density;
        Ui.fonts(findViewById(android.R.id.content), this);
        // زي ١٢٩٩: مفيش هيدر «جدولك» جوه اللوحة
        findViewById(R.id.pageTitle).setVisibility(View.GONE);
        findViewById(R.id.pageSub).setVisibility(View.GONE);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ScheduleActivity.this, SettingsActivity.class));
            }
        });
        box = (LinearLayout) findViewById(R.id.listBox);
        build();
    }

    private JSONObject data() {
        try { return new JSONObject(Prefs.p(this).getString("schedule", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }

    private void save(JSONObject o) {
        Prefs.p(this).edit().putString("schedule", o.toString()).apply();
        Sync.background(this);
    }

    private int lesson(String dayAr, int period) {
        JSONObject o = data();
        int v = o.optInt(dayAr + ":" + period, Integer.MIN_VALUE);
        if (v != Integer.MIN_VALUE) return v;
        int idx = dayAr.equals("الأحد") ? 0 : dayAr.equals("الاثنين") ? 1 : dayAr.equals("الثلاثاء") ? 2
                : dayAr.equals("الأربعاء") ? 3 : dayAr.equals("الخميس") ? 4 : -1;
        return idx >= 0 ? o.optInt(idx + ":" + period, -1) : -1;
    }

    private void put(String dayAr, int period, int sub) {
        JSONObject o = data();
        try {
            if (sub < 0) o.remove(dayAr + ":" + period);
            else o.put(dayAr + ":" + period, sub);
        } catch (Exception e) { }
        save(o);
    }

    // ===== لوحة «جدولك» — مطابقة لـ١٢٩٩: عرض/تعديل + تفريغ/حفظ + اعتبارًا من + النسخ السابقة =====
    private static boolean editMode = false;
    private static boolean dirty = false;
    private static final String[] PSHORT = {
            "الأولى", "التانية", "التالتة", "الرابعة", "الخامسة", "السادسة", "السابعة"};

    public static void buildInline(final android.app.Activity a, final LinearLayout host) {
        final float d = a.getResources().getDisplayMetrics().density;
        host.removeAllViews();
        host.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout optrow = new LinearLayout(a);
        optrow.setOrientation(LinearLayout.HORIZONTAL);
        optrow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        olp.bottomMargin = (int) (8 * d);
        optrow.setLayoutParams(olp);

        if (editMode) {
            // زي ١٢٩٩: في وضع التعديل زرار واحد عريض «عرض الجدول»
            TextView bBack = pill(a, a.getString(R.string.view_schedule), R.drawable.ic_pencil, true, d);
            bBack.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            bBack.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editMode = false; dirty = false; buildInline(a, host); }
            });
            optrow.addView(bBack);
        } else {
            // زي ١٢٩٩: في وضع العرض مفيش زراير فوق الجدول — بس «ضبط» صغيرة تحته
            optrow.setVisibility(View.GONE);
        }
        host.addView(optrow);

        host.addView(grid(a, host, d));

        if (editMode) {
            host.addView(savebar(a, host, d));
            host.addView(timesCard(a, host, d));
        }
        else {
            host.addView(underrow(a, host, d));

            // زرار «ضبط» الصغير (زي ١٢٩٩) — بيفتح وضع التعديل
            LinearLayout er = new LinearLayout(a);
            er.setOrientation(LinearLayout.HORIZONTAL);
            er.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams erp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            erp.topMargin = (int) (6 * d);
            erp.setMarginStart((int) (10 * d));
            er.setLayoutParams(erp);
            TextView editPill = pill(a, "ضبط", R.drawable.ic_pencil, false, d);
            LinearLayout.LayoutParams eplp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            editPill.setLayoutParams(eplp);
            editPill.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editMode = true; dirty = false; buildInline(a, host); }
            });
            er.addView(editPill);
            host.addView(er);

            host.addView(togglerow(a, host, d));
        }
    }

    private static TextView pill(android.app.Activity a, String txt, int icon, boolean on, float d) {
        TextView t = new TextView(a);
        t.setText(txt);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        t.setTextColor(on ? 0xFFFFFFFF : 0xFF00A99D);
        t.setBackgroundResource(on ? R.drawable.bg_opt_on : R.drawable.bg_opt_off);
        t.setPadding((int) (8 * d), (int) (9 * d), (int) (8 * d), (int) (9 * d));
        if (icon != 0) {
            t.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
            t.setCompoundDrawablePadding((int) (5 * d));
        }
        return t;
    }

    private static TextView td(android.app.Activity a, String txt, float size, int color, int bg, float d) {
        TextView t = new TextView(a);
        t.setText(txt);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        t.setTextColor(color);
        t.setBackgroundResource(bg);
        t.setPadding((int) (1 * d), (int) (6 * d), (int) (1 * d), (int) (6 * d));
        return t;
    }

    private static LinearLayout grid(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        wrap.setBackgroundResource(R.drawable.bg_tblwrap);
        wrap.setClipToOutline(true);

        int hh = (int) (58 * d), dh = (int) (59 * d);

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.addView(corner(a, d, hh));
        for (int p = 0; p < PERIODS; p++) {
            // رأس الجدول: اسم الحصة + وقت بدايتها (لو المواعيد متظبطة)
            String label = PSHORT[p];
            String tf0 = ScheduleStore.timeFor(a, p);
            if (tf0 != null) label = label + "\n" + f12(tf0);
            TextView c = td(a, label, 10, 0xFF333333, R.drawable.bg_th_head, d);
            c.setLayoutParams(new LinearLayout.LayoutParams(0, hh, 1f));
            head.addView(c);
        }
        wrap.addView(head);

        final String[] names = Days.names(a);
        for (int day = 0; day < names.length; day++) {
            final String dayAr = names[day];
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView dn = td(a, Days.name(a, day), 9.5f, 0xFF333333, R.drawable.bg_th_day, d);
            dn.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), dh));
            row.addView(dn);
            // كل صف: بندمج الخانات المتتالية اللي ليها نفس المادة ونفس الفصل (زي ١٢٩٩)
            int p = 1;
            while (p <= PERIODS) {
                final int pp = p;
                int sub = lessonOf(a, dayAr, p);
                String cls = cellClass(a, dayAr, p);
                int run = 1;
                if (sub >= 0 && sub < Ui.SUBJECTS.length) {
                    while (p + run <= PERIODS && lessonOf(a, dayAr, p + run) == sub
                            && eq(cls, cellClass(a, dayAr, p + run))) run++;
                }
                boolean filled = sub >= 0 && sub < Ui.SUBJECTS.length;
                int bg = (day % 2 == 1) ? R.drawable.bg_td_alt : R.drawable.bg_td;
                android.widget.FrameLayout box = new android.widget.FrameLayout(a);
                box.setBackgroundResource(bg);
                box.setLayoutParams(new LinearLayout.LayoutParams(0, dh, (float) run));
                if (filled) {
                    String label = Lang.t(a, Ui.SUBJECTS[sub]);
                    if (cls != null && cls.length() > 0) label = label + "\n" + cls;
                    TextView tv = td(a, label, 10.5f, 0xFF103330, 0, d);
                    tv.setBackgroundColor(0x00000000);
                    android.widget.FrameLayout.LayoutParams tlp =
                            new android.widget.FrameLayout.LayoutParams(
                                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
                    tlp.gravity = Gravity.CENTER;
                    box.addView(tv, tlp);
                } else {
                    View dash = new View(a);
                    dash.setBackgroundColor(0xFFC9C9C9);
                    android.widget.FrameLayout.LayoutParams dlp =
                            new android.widget.FrameLayout.LayoutParams(
                                    (int) (14 * d), Math.max(1, (int) (1.5 * d)));
                    dlp.gravity = Gravity.CENTER;
                    box.addView(dash, dlp);
                }
                if (editMode) {
                    box.setOnClickListener(new View.OnClickListener() {
                        public void onClick(View v) { pickCell(a, dayAr, pp, host); }
                    });
                }
                row.addView(box);
                p += run;
            }
            wrap.addView(row);
        }
        return wrap;
    }

    private static android.widget.FrameLayout corner(android.app.Activity a, float d, int h) {
        android.widget.FrameLayout f = new android.widget.FrameLayout(a);
        f.setBackgroundResource(R.drawable.bg_corner);
        f.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), h));
        TextView t = new TextView(a);
        t.setText("الحصة / اليوم");
        t.setTextSize(7.5f);
        t.setTypeface(android.graphics.Typeface.create(Ui.typeface(a, Ui.W_BOLD),
                android.graphics.Typeface.ITALIC));
        t.setTextColor(0xFF333333);
        t.setRotation(-45);
        android.widget.FrameLayout.LayoutParams tlp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        tlp.gravity = Gravity.CENTER;
        t.setLayoutParams(tlp);
        f.addView(t);
        return f;
    }

    private static LinearLayout savebar(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = (int) (10 * d);
        blp.setMarginStart((int) (5 * d));
        blp.setMarginEnd((int) (5 * d));
        bar.setLayoutParams(blp);

        TextView clear = new TextView(a);
        clear.setText(a.getString(R.string.clear_all));
        clear.setTextSize(11.5f);
        clear.setGravity(Gravity.CENTER);
        clear.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        clear.setTextColor(0xFFB42318);
        clear.setBackgroundResource(R.drawable.bg_clear);
        clear.setPadding((int) (4 * d), (int) (9 * d), (int) (4 * d), (int) (9 * d));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 31f);
        clp.setMarginEnd((int) (4 * d));
        clear.setLayoutParams(clp);
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                setGrid(a, new JSONObject());
                syncLessons(a);
                dirty = true;
                buildInline(a, host);
            }
        });

        TextView save = new TextView(a);
        save.setText(a.getString(R.string.save));
        save.setTextSize(12.5f);
        save.setGravity(Gravity.CENTER);
        save.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        save.setTextColor(0xFFFFFFFF);
        save.setBackgroundResource(dirty ? R.drawable.bg_save_on : R.drawable.bg_save_off);
        save.setPadding((int) (4 * d), (int) (9 * d), (int) (4 * d), (int) (9 * d));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 31f);
        slp.setMarginStart((int) (4 * d));
        save.setLayoutParams(slp);
        save.setEnabled(dirty);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!dirty) return;
                pushHistory(a);
                syncLessons(a);
                editMode = false;
                dirty = false;
                AlarmScheduler.reschedule(a);
                buildInline(a, host);
            }
        });

        View gap = new View(a);
        gap.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 38f));
        bar.addView(clear);
        bar.addView(gap);
        bar.addView(save);
        return bar;
    }

    private static LinearLayout underrow(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = (int) (14 * d);
        rlp.setMarginStart((int) (10 * d));
        rlp.setMarginEnd((int) (10 * d));
        row.setLayoutParams(rlp);

        LinearLayout eff = new LinearLayout(a);
        eff.setOrientation(LinearLayout.HORIZONTAL);
        eff.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        eff.setGravity(Gravity.CENTER_VERTICAL);
        TextView lbl = new TextView(a);
        lbl.setText(a.getString(R.string.eff_from));
        lbl.setTextSize(11);
        lbl.setTextColor(0xFF00A99D);
        TextView date = new TextView(a);
        date.setText(effDate(a));
        date.setTextSize(11);
        date.setTextColor(0xFF00A99D);
        date.setPadding((int) (5 * d), 0, 0, 0);
        eff.addView(lbl);
        eff.addView(date);
        row.addView(eff);

        View gap = new View(a);
        gap.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        row.addView(gap);

        TextView hist = new TextView(a);
        hist.setText(a.getString(R.string.prev_copies));
        hist.setTextSize(11);
        hist.setTextColor(0xFF54706D);
        hist.setPadding(0, (int) (3 * d), 0, (int) (3 * d));
        hist.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_chev_down, 0, 0, 0);
        hist.setCompoundDrawablePadding((int) (4 * d));
        hist.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { history(a, host); }
        });
        row.addView(hist);
        return row;
    }

    private static LinearLayout togglerow(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = (int) (8 * d);
        col.setLayoutParams(clp);

        View line = new View(a);
        line.setBackgroundColor(0xFFEBFAF8);
        line.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
        col.addView(line);

        final boolean on = ScheduleStore.bellOn(a);
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (6 * d), 0, (int) (2 * d));

        LinearLayout txt = new LinearLayout(a);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(a);
        title.setText(R.string.bell_title);
        title.setTextSize(12);
        title.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        title.setTextColor(0xFF00A99D);
        TextView state = new TextView(a);
        state.setText(on ? R.string.bell_on : R.string.bell_off);
        state.setTextSize(9.5f);
        state.setTypeface(Ui.typeface(a, Ui.W_MED));
        state.setTextColor(0xFF63807D);
        txt.addView(title);
        txt.addView(state);
        row.addView(txt, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        android.widget.ImageView bell = new android.widget.ImageView(a);
        bell.setImageResource(R.drawable.ic_bell);
        bell.setBackgroundResource(on ? R.drawable.bg_bell_on : R.drawable.bg_bell_off);
        bell.setPadding((int) (10 * d), (int) (10 * d), (int) (10 * d), (int) (10 * d));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams((int) (54 * d), (int) (54 * d));
        blp.setMarginStart((int) (10 * d));
        bell.setLayoutParams(blp);
        bell.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean now = !ScheduleStore.bellOn(a);
                ScheduleStore.p(a).edit().putString("bell", now ? "1" : "0").apply();
                AlarmScheduler.reschedule(a);
                // لما يشغّل التنبيه: نطلب إذن الإشعارات فورًا وإلا التنبيه مش هيظهر
                if (now && !Perms.notifGranted(a)) Perms.requestNotif(a, 4110);
                buildInline(a, host);
            }
        });
        row.addView(bell);
        col.addView(row);

        LinearLayout times = new LinearLayout(a);
        times.setOrientation(LinearLayout.HORIZONTAL);
        times.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        times.setGravity(Gravity.CENTER_VERTICAL);
        times.setPadding(0, (int) (8 * d), 0, 0);
        TextView tl = new TextView(a);
        tl.setText(R.string.times_title);
        tl.setTextSize(12);
        tl.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        tl.setTextColor(0xFF00A99D);
        times.addView(tl, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView tv = new TextView(a);
        tv.setText(timesState(a));
        tv.setTextSize(10.5f);
        tv.setTypeface(Ui.typeface(a, Ui.W_MED));
        tv.setTextColor(0xFF63807D);
        times.addView(tv);
        col.addView(times);
        return col;
    }

    private static String todayStr() {
        return new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
                .format(new java.util.Date());
    }

    private static String effDate(android.app.Activity a) {
        String s = Prefs.p(a).getString("schedule_eff", "");
        if (s.length() == 0) return "—";
        StringBuilder b = new StringBuilder();
        String dg = "٠١٢٣٤٥٦٧٨٩";
        for (char ch : s.toCharArray()) b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        return b.toString();
    }

    /** نسخة كاملة من الجدول بالشكل اللي ١٢٩٩ بيحفظه: {d,t,k} — بتتضاف في الأول، وبحد أقصى ٤٠ */
    private static void pushHistory(android.app.Activity a) {
        try {
            org.json.JSONArray old = new org.json.JSONArray(
                    Prefs.p(a).getString("gadwali_hist_v1", Prefs.p(a).getString("schedule_hist", "[]")));
            JSONObject grid = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
            java.text.SimpleDateFormat dd = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            java.text.SimpleDateFormat tt = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US);
            java.util.Date now = new java.util.Date();
            String d = dd.format(now), t = tt.format(now);

            org.json.JSONArray out = new org.json.JSONArray();
            boolean same = old.length() > 0
                    && old.optJSONObject(0) != null
                    && grid.toString().equals(old.optJSONObject(0).optJSONObject("k") == null
                        ? "{}" : old.optJSONObject(0).optJSONObject("k").toString());
            if (same) {
                org.json.JSONObject first = old.optJSONObject(0);
                first.put("d", d);
                first.put("t", t);
                out.put(first);
                for (int i = 1; i < old.length() && out.length() < 40; i++) out.put(old.opt(i));
            } else {
                org.json.JSONObject it = new org.json.JSONObject();
                it.put("d", d);
                it.put("t", t);
                it.put("k", grid);
                out.put(it);
                for (int i = 0; i < old.length() && out.length() < 40; i++) out.put(old.opt(i));
            }
            Prefs.p(a).edit()
                    .putString("gadwali_hist_v1", out.toString())
                    .putString("schedule_eff", todayStr())
                    .apply();
        } catch (Exception e) { }
    }

    /** رسم صورة الجدول من الـJSON (زي drawSnap في ١٢٩٩): أسماء الأيام + الحصص + المادة والفصل */
    private static android.graphics.Bitmap drawSnap(android.app.Activity a, JSONObject k, JSONObject times) {
        final String[] days = {"الأحد", "الاتنين", "التلات", "الأربع", "الخميس"};
        final String[] periods = {"الأولى", "التانية", "التالتة", "الرابعة", "الخامسة", "السادسة", "السابعة"};
        int dayCol = 130, cw = 130, rh = 86, head = 70, title = 56, foot = 46;
        int w = dayCol + periods.length * cw;
        int h = title + head + days.length * rh + foot;
        android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(w, h,
                android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas cv = new android.graphics.Canvas(bm);
        cv.drawColor(0xFFFFFFFF);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setTextAlign(android.graphics.Paint.Align.CENTER);

        // العنوان
        p.setColor(0xFFE9F6F4);
        cv.drawRect(0, 0, w, title, p);
        p.setColor(0xFF1B7A71);
        p.setTextSize(26);
        cv.drawText("مرشد المعلم — جدولي", w / 2f, title - 18, p);

        // رأس الحصص
        p.setColor(0xFFF2F8F7);
        cv.drawRect(0, title, w, title + head, p);
        p.setColor(0xFF333333);
        p.setTextSize(20);
        cv.drawText("اليوم", w - dayCol / 2f, title + head / 2f + 7, p);
        for (int c = 0; c < periods.length; c++) {
            float cx = w - dayCol - c * cw - cw / 2f;
            cv.drawText(periods[c], cx, title + head / 2f - 4, p);
            String tm = null;
            try {
                JSONObject x = times == null ? null : times.optJSONObject(String.valueOf(c));
                if (x != null) tm = x.optString("f", "");
            } catch (Exception e) { }
            if (tm != null && tm.length() >= 4) {
                p.setColor(0xFF7E9A97);
                p.setTextSize(15);
                cv.drawText(tm, cx, title + head / 2f + 20, p);
                p.setColor(0xFF333333);
                p.setTextSize(20);
            }
        }

        // الصفوف
        for (int r = 0; r < days.length; r++) {
            float y0 = title + head + r * rh;
            p.setColor(r % 2 == 0 ? 0xFFFFFFFF : 0xFFFBFDFD);
            cv.drawRect(0, y0, w, y0 + rh, p);
            p.setColor(0xFFF2F8F7);
            cv.drawRect(w - dayCol, y0, w, y0 + rh, p);
            p.setColor(0xFF333333);
            p.setTextSize(18);
            cv.drawText(days[r], w - dayCol / 2f, y0 + rh / 2f + 6, p);
            for (int c = 0; c < periods.length; c++) {
                String key = days[r] + ":" + (c + 1);
                JSONObject cell = k.optJSONObject(key);
                if (cell == null) continue;
                String sub = cell.optString("s", "");
                String cls = cell.optString("c", "");
                if (sub.length() == 0) continue;
                float cx = w - dayCol - c * cw - cw / 2f;
                p.setColor(0xFF103330);
                p.setTextSize(19);
                cv.drawText(sub, cx, y0 + rh / 2f - 4, p);
                if (cls.length() > 0) {
                    p.setColor(0xFF5E7A78);
                    p.setTextSize(15);
                    cv.drawText(cls, cx, y0 + rh / 2f + 20, p);
                }
            }
        }

        // الخطوط
        p.setColor(0xFFE7F3F1);
        p.setStrokeWidth(2);
        cv.drawLine(0, title + head, w, title + head, p);
        for (int c = 0; c <= periods.length; c++) {
            float x = w - dayCol - c * cw;
            cv.drawLine(x, title, x, title + head + days.length * rh, p);
        }
        cv.drawLine(w - dayCol, title, w - dayCol, title + head + days.length * rh, p);
        for (int r = 0; r <= days.length; r++) {
            float y = title + head + r * rh;
            cv.drawLine(0, y, w, y, p);
        }

        p.setColor(0xFF9AB6B3);
        p.setTextSize(15);
        cv.drawText("مرشد المعلم", w / 2f, h - 16, p);
        return bm;
    }

    /** تنزيل صورة الجدول في مجلد التنزيلات باسم جدولي-YYYY-MM-DD.png */
    private static void downloadSnap(android.app.Activity a, android.graphics.Bitmap bm, String date) {
        try {
            String name = "جدولي-" + (date == null || date.length() == 0 ? todayStr() : date) + ".png";
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_DOWNLOADS);
                android.net.Uri uri = a.getContentResolver()
                        .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri != null) {
                    java.io.OutputStream os = a.getContentResolver().openOutputStream(uri);
                    bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, os);
                    if (os != null) os.close();
                    Ui.toast(a, "اتنزلت في التنزيلات: " + name);
                    return;
                }
            }
            java.io.File dir = android.os.Environment
                    .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
            if (!dir.exists()) dir.mkdirs();
            java.io.File f = new java.io.File(dir, name);
            java.io.FileOutputStream fo = new java.io.FileOutputStream(f);
            bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fo);
            fo.close();
            Ui.toast(a, "اتنزلت في التنزيلات: " + name);
        } catch (Exception e) {
            Ui.toast(a, "مش قادر أنزّل الصورة");
        }
    }

    /** «النسخ السابقة»: قايمة (تاريخ + وقت) ← مودال صورة الجدول + تنزيل PNG — مفيش استرجاع */
    private static void history(final android.app.Activity a, final LinearLayout host) {
        try {
            final org.json.JSONArray arr = new org.json.JSONArray(
                    Prefs.p(a).getString("gadwali_hist_v1", Prefs.p(a).getString("schedule_hist", "[]")));
            if (arr.length() == 0) {
                new AlertDialog.Builder(a).setMessage(R.string.no_prev_copies)
                        .setPositiveButton(R.string.ok, null).show();
                return;
            }
            final String[] items = new String[arr.length()];
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject it = arr.optJSONObject(i);
                String d = it == null ? "" : it.optString("d", "");
                String t = it == null ? "" : it.optString("t", "");
                items[i] = (d + (t.length() > 0 ? "  ·  " + t : ""));
            }
            new AlertDialog.Builder(a).setTitle(R.string.prev_copies)
                    .setItems(items, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dlg, int which) {
                            try {
                                org.json.JSONObject it = arr.getJSONObject(which);
                                JSONObject k = it.optJSONObject("k") == null ? new JSONObject() : it.getJSONObject("k");
                                final android.graphics.Bitmap bm = drawSnap(a, k, curTimes(a));
                                final String date = it.optString("d", "");
                                android.widget.ImageView iv = new android.widget.ImageView(a);
                                iv.setImageBitmap(bm);
                                iv.setAdjustViewBounds(true);
                                android.widget.ScrollView sv = new android.widget.ScrollView(a);
                                sv.addView(iv);
                                new AlertDialog.Builder(a)
                                        .setTitle(date)
                                        .setView(sv)
                                        .setPositiveButton("تنزيل", new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface x, int w) {
                                                downloadSnap(a, bm, date);
                                            }
                                        })
                                        .setNegativeButton("✕", null)
                                        .show();
                            } catch (Exception e) { }
                        }
                    }).show();
        } catch (Exception e) { }
    }

    private static void setGrid(android.app.Activity a, JSONObject o) {
        Prefs.p(a).edit().putString("schedule", o.toString()).apply();
        Sync.background(a);
    }

    // ===== توقيت الحصص: ٤ أرقام بس والباقي يتحسب لوحده (زي ١٢٩٩) =====
    private static final String TF_KEY = "schedule_tf";

    private static JSONObject tf(android.app.Activity a) {
        JSONObject o;
        try { o = new JSONObject(Prefs.p(a).getString(TF_KEY, "{}")); }
        catch (Exception e) { o = new JSONObject(); }
        try {
            if (!o.has("start")) {
                o.put("start", "07:45");
                o.put("dur", 45);
                o.put("brk", 0);
                o.put("big", 20);
                o.put("bigAfter", 2);
            }
        } catch (Exception e) { }
        return o;
    }

    private static void saveTf(android.app.Activity a, JSONObject o) {
        Prefs.p(a).edit().putString(TF_KEY, o.toString()).apply();
    }

    private static int toMin(String hhmm) {
        try {
            String[] p = hhmm.split(":");
            return Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim());
        } catch (Exception e) { return 7 * 60 + 45; }
    }

    private static String hhmm(int m) {
        m = ((m % 1440) + 1440) % 1440;
        return String.format(Locale.US, "%02d:%02d", m / 60, m % 60);
    }

    /** ٧:٤٥ ص */
    private static String f12(String v) {
        if (v == null || v.length() == 0) return "—";
        String[] a = v.split(":");
        int h = 7, m = 45;
        try { h = Integer.parseInt(a[0].trim()); m = Integer.parseInt(a[1].trim()); } catch (Exception e) { }
        String suf = h < 12 ? "ص" : "م";
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        String mm = m < 10 ? "0" + m : String.valueOf(m);
        return arDigits(h12 + ":" + mm) + " " + suf;
    }

    private static String arDigits(String s) {
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        return b.toString();
    }

    /** بيحسب مواعيد الحصص السبع ويكتبها في ScheduleStore (AlarmScheduler بيقراها) */
    public static void applyTimes(android.app.Activity a) {
        JSONObject o = tf(a);
        int t = toMin(o.optString("start", "07:45"));
        int dur = o.optInt("dur", 45), brk = o.optInt("brk", 0);
        int big = o.optInt("big", 20), bigAfter = o.optInt("bigAfter", 2);
        try {
            JSONObject times = new JSONObject();
            for (int i = 0; i < PERIODS; i++) {
                if (i > 0) t += (i == bigAfter + 1) ? big : brk;
                JSONObject x = new JSONObject();
                x.put("f", hhmm(t));
                x.put("t", hhmm(t + dur));
                times.put(String.valueOf(i), x);
                t += dur;
            }
            ScheduleStore.p(a).edit().putString("times", times.toString()).apply();
            AlarmScheduler.reschedule(a);
        } catch (Exception e) { }
    }

    /** بينقل شبكة الجدول لـScheduleStore بالشكل اللي التنبيهات بتقراه */
    public static void syncLessons(android.app.Activity a) {
        try {
            JSONObject grid = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
            JSONObject L = new JSONObject();
            String[] names = Days.names(a);
            for (int d = 0; d < names.length; d++) {
                for (int p = 0; p < PERIODS; p++) {
                    int v = grid.optInt(names[d] + ":" + (p + 1), Integer.MIN_VALUE);
                    if (v == Integer.MIN_VALUE) v = grid.optInt(d + ":" + (p + 1), -1);
                    if (v >= 0 && v < Ui.SUBJECTS.length) {
                        JSONObject x = new JSONObject();
                        x.put("s", Ui.SUBJECTS[v]);
                        x.put("c", "");
                        L.put(d + "|" + p, x);
                    }
                }
            }
            ScheduleStore.p(a).edit().putString("lessons", L.toString()).apply();
            AlarmScheduler.reschedule(a);
        } catch (Exception e) { }
    }

    private static String timesState(android.app.Activity a) {
        try {
            JSONObject t = new JSONObject(ScheduleStore.p(a).getString("times", "{}"));
            if (t.length() == 0) return a.getString(R.string.times_none);
            JSONObject first = t.optJSONObject("0");
            if (first == null) return a.getString(R.string.times_none);
            return String.format(a.getString(R.string.times_ok), f12(first.optString("f", "")));
        } catch (Exception e) { return a.getString(R.string.times_none); }
    }

    private static LinearLayout timesCard(final android.app.Activity a, final LinearLayout host, final float d) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackgroundResource(R.drawable.bg_tf_card);
        int pad = (int) (12 * d);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = (int) (10 * d);
        card.setLayoutParams(clp);

        TextView title = new TextView(a);
        title.setText(R.string.tf_title);
        title.setTextSize(13.5f);
        title.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        title.setTextColor(0xFF1B7A71);
        card.addView(title);

        TextView sub = new TextView(a);
        sub.setText(R.string.tf_sub);
        sub.setTextSize(10.5f);
        sub.setTypeface(Ui.typeface(a, Ui.W_MED));
        sub.setTextColor(0xFF7FA09D);
        sub.setPadding(0, (int) (2 * d), 0, (int) (8 * d));
        card.addView(sub);

        // زي ١٢٩٩: ٣ أرقام بس — بداية اليوم، مدة الحصة، استراحة قصيرة — والباقي يتحسب
        final JSONObject o = tf(a);
        addTfRow(a, card, host, d, o, "start", R.string.tf_start, f12(o.optString("start", "07:45")), 5, true);
        addTfRow(a, card, host, d, o, "dur", R.string.tf_dur,
                arDigits(String.valueOf(o.optInt("dur", 45))) + " " + a.getString(R.string.tf_min), 5, false);
        addTfRow(a, card, host, d, o, "brk", R.string.tf_brk,
                arDigits(String.valueOf(o.optInt("brk", 0))) + " " + a.getString(R.string.tf_mins), 5, false);

        // تعديل حصة بعينها بالساعة (اختياري)
        final LinearLayout perPeriod = new LinearLayout(a);
        perPeriod.setOrientation(LinearLayout.VERTICAL);
        perPeriod.setVisibility(View.GONE);
        final JSONObject times = curTimes(a);
        for (int i = 0; i < PERIODS; i++) perPeriod.addView(periodRow(a, host, d, times, i));
        card.addView(perPeriod);

        TextView adv = new TextView(a);
        adv.setText("تعديل حصة بعينها بالساعة");
        adv.setTextSize(11.5f);
        adv.setGravity(Gravity.CENTER);
        adv.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        adv.setTextColor(0xFF00A99D);
        adv.setPadding(0, (int) (9 * d), 0, (int) (9 * d));
        adv.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                perPeriod.setVisibility(perPeriod.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        card.addView(adv);

        // «كمّل الباقي تلقائيًا»
        TextView fill = new TextView(a);
        fill.setText("كمّل الباقي تلقائيًا");
        fill.setTextSize(13);
        fill.setGravity(Gravity.CENTER);
        fill.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        fill.setTextColor(0xFFFFFFFF);
        fill.setBackgroundResource(R.drawable.bg_tf_go);
        fill.setPadding(0, (int) (11 * d), 0, (int) (11 * d));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        flp.topMargin = (int) (10 * d);
        fill.setLayoutParams(flp);
        fill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                saveTf(a, tf(a));
                applyTimes(a);
                Ui.toast(a, "اتحسبت مواعيد السبع حصص من الأرقام دي");
                buildInline(a, host);
            }
        });
        card.addView(fill);

        // «حفظ»
        TextView save = new TextView(a);
        save.setText("حفظ المواعيد");
        save.setTextSize(13);
        save.setGravity(Gravity.CENTER);
        save.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        save.setTextColor(0xFF00A99D);
        save.setBackgroundResource(R.drawable.bg_tf_def);
        save.setPadding(0, (int) (10 * d), 0, (int) (10 * d));
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        svlp.topMargin = (int) (8 * d);
        save.setLayoutParams(svlp);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                saveTf(a, tf(a));
                applyTimes(a);
                Ui.toast(a, "المواعيد اتحفظت — تنبيه الحصص هيشتغل على المواعيد دي");
                buildInline(a, host);
            }
        });
        card.addView(save);

        // «افتراضي»
        TextView def = new TextView(a);
        def.setText(R.string.tf_reset);
        def.setTextSize(11.5f);
        def.setGravity(Gravity.CENTER);
        def.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        def.setTextColor(0xFF00A99D);
        def.setBackgroundResource(R.drawable.bg_tf_def);
        def.setPadding(0, (int) (9 * d), 0, (int) (9 * d));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = (int) (6 * d);
        def.setLayoutParams(dlp);
        def.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                JSONObject d0 = defaultTimes();
                saveTimes(a, d0);
                buildInline(a, host);
            }
        });
        card.addView(def);
        return card;
    }

    // ===== ٧ حصص: من / إلى =====

    private static JSONObject defaultTimes() {
        JSONObject t = new JSONObject();
        int start = 7 * 60 + 45, dur = 45;
        for (int i = 0; i < PERIODS; i++) {
            try {
                JSONObject x = new JSONObject();
                x.put("f", hhmm(start));
                x.put("t", hhmm(start + dur));
                t.put(String.valueOf(i), x);
                start += dur;
            } catch (Exception e) { }
        }
        return t;
    }

    /** المواعيد المحفوظة، ولو فاضية نبنيها من الافتراضي */
    private static JSONObject curTimes(android.app.Activity a) {
        try {
            JSONObject t = new JSONObject(ScheduleStore.p(a).getString("times", "{}"));
            if (t.length() > 0) return t;
        } catch (Exception e) { }
        return defaultTimes();
    }

    private static void saveTimes(android.app.Activity a, JSONObject t) {
        ScheduleStore.p(a).edit().putString("times", t.toString()).apply();
        try { AlarmScheduler.reschedule(a); } catch (Exception e) { }
        Sync.background(a);
    }

    /** بيكمّل أي حصة فاضية من نهاية اللي قبلها + مدة ٤٥ دقيقة */
    private static void autoFill(JSONObject t) {
        int dur = 45;
        String lastEnd = null;
        for (int i = 0; i < PERIODS; i++) {
            try {
                JSONObject x = t.optJSONObject(String.valueOf(i));
                String f = x == null ? "" : x.optString("f", "");
                String to = x == null ? "" : x.optString("t", "");
                if (f.length() < 4) {
                    int startMin = lastEnd != null ? toMin(lastEnd) : 7 * 60 + 45;
                    f = hhmm(startMin);
                    if (to.length() < 4) to = hhmm(startMin + dur);
                    if (x == null) { x = new JSONObject(); t.put(String.valueOf(i), x); }
                    x.put("f", f);
                    x.put("t", to);
                } else if (to.length() < 4) {
                    to = hhmm(toMin(f) + dur);
                    x.put("t", to);
                }
                lastEnd = to;
            } catch (Exception e) { }
        }
    }

    private static View periodRow(final android.app.Activity a, final LinearLayout host,
                                 final float d, final JSONObject times, final int i) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (5 * d), 0, (int) (5 * d));

        TextView name = new TextView(a);
        name.setText("الحصة " + AlarmScheduler.periodName(i));
        name.setTextSize(12);
        name.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        name.setTextColor(0xFF1B7A71);
        row.addView(name, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        JSONObject x = times.optJSONObject(String.valueOf(i));
        final String f0 = x == null ? "" : x.optString("f", "");
        final String t0 = x == null ? "" : x.optString("t", "");

        TextView from = timePill(a, d, f0.length() >= 4 ? f12(f0) : "من");
        TextView to = timePill(a, d, t0.length() >= 4 ? f12(t0) : "إلى");
        row.addView(from);
        row.addView(to);

        from.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickTime(a, host, times, i, true); }
        });
        to.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickTime(a, host, times, i, false); }
        });
        return row;
    }

    private static TextView timePill(android.app.Activity a, float d, String label) {
        TextView tv = new TextView(a);
        tv.setText(label);
        tv.setTextSize(11.5f);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        tv.setTextColor(0xFF00A99D);
        tv.setBackgroundResource(R.drawable.bg_tf_def);
        tv.setPadding((int) (9 * d), (int) (6 * d), (int) (9 * d), (int) (6 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart((int) (5 * d));
        tv.setLayoutParams(lp);
        return tv;
    }

    private static void pickTime(final android.app.Activity a, final LinearLayout host,
                                 final JSONObject times, final int i, final boolean isFrom) {
        int h = 7, m = 45;
        try {
            JSONObject x = times.optJSONObject(String.valueOf(i));
            String v = x == null ? "" : x.optString(isFrom ? "f" : "t", "");
            if (v.length() >= 4) { int mm = toMin(v); h = mm / 60; m = mm % 60; }
        } catch (Exception e) { }
        new android.app.TimePickerDialog(a, new android.app.TimePickerDialog.OnTimeSetListener() {
            public void onTimeSet(android.widget.TimePicker tp, int hh, int mm) {
                try {
                    JSONObject x = times.optJSONObject(String.valueOf(i));
                    if (x == null) { x = new JSONObject(); times.put(String.valueOf(i), x); }
                    x.put(isFrom ? "f" : "t", hhmm(hh * 60 + mm));
                    saveTimes(a, times);
                } catch (Exception e) { }
                buildInline(a, host);
            }
        }, h, m, false).show();
    }

    private static void addTfRow(final android.app.Activity a, LinearLayout card, final LinearLayout host,
                                 final float d, final JSONObject o, final String key, int labelRes,
                                 String value, final int step, final boolean isTime) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_tf_row);
        int pv = (int) (7 * d), ph = (int) (10 * d);
        row.setPadding(ph, pv, ph, pv);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = (int) (6 * d);
        row.setLayoutParams(rlp);

        TextView lbl = new TextView(a);
        lbl.setText(labelRes);
        lbl.setTextSize(11.5f);
        lbl.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        lbl.setTextColor(0xFF4A4A4A);
        row.addView(lbl, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView minus = tfBtn(a, d, "−");
        TextView val = new TextView(a);
        val.setText(value);
        val.setTextSize(13);
        val.setGravity(Gravity.CENTER);
        val.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        val.setTextColor(0xFF00A99D);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams((int) (62 * d),
                LinearLayout.LayoutParams.WRAP_CONTENT);
        vlp.setMarginStart((int) (8 * d));
        vlp.setMarginEnd((int) (8 * d));
        val.setLayoutParams(vlp);
        TextView plus = tfBtn(a, d, "+");

        row.addView(minus);
        row.addView(val);
        row.addView(plus);

        minus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { bump(a, host, o, key, -step, isTime); }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { bump(a, host, o, key, step, isTime); }
        });
        card.addView(row);
    }

    private static TextView tfBtn(android.app.Activity a, float d, String txt) {
        TextView t = new TextView(a);
        t.setText(txt);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        t.setTextColor(0xFF00A99D);
        t.setBackgroundResource(R.drawable.bg_tf_btn);
        t.setLayoutParams(new LinearLayout.LayoutParams((int) (26 * d), (int) (26 * d)));
        return t;
    }

    private static void bump(android.app.Activity a, LinearLayout host, JSONObject o,
                             String key, int delta, boolean isTime) {
        try {
            if (isTime) {
                int v = toMin(o.optString("start", "07:45")) + delta;
                v = ((v % 1440) + 1440) % 1440;
                o.put("start", hhmm(v));
            } else {
                int v = o.optInt(key, 0) + delta;
                if (v < 0) v = 0;
                if (v > 240) v = 240;
                o.put(key, v);
            }
            saveTf(a, o);
        } catch (Exception e) { }
        applyTimes(a);
        buildInline(a, host);
    }

    private static int lessonOf(android.content.Context c, String dayAr, int period) {
        try {
            JSONObject o = new JSONObject(Prefs.p(c).getString("schedule", "{}"));
            int v = o.optInt(dayAr + ":" + period, Integer.MIN_VALUE);
            if (v != Integer.MIN_VALUE) return v;
            int idx = dayAr.equals("الأحد") ? 0 : dayAr.equals("الاثنين") ? 1 : dayAr.equals("الثلاثاء") ? 2
                    : dayAr.equals("الأربعاء") ? 3 : dayAr.equals("الخميس") ? 4 : -1;
            return idx >= 0 ? o.optInt(idx + ":" + period, -1) : -1;
        } catch (Exception e) { return -1; }
    }

    /** فصل الخانة (زي «٤/١») — مخزّن جنب المادة */
    private static String cellClass(android.app.Activity a, String dayAr, int period) {
        try {
            JSONObject o = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
            return o.optString(dayAr + ":" + period + "|c", "");
        } catch (Exception e) { return ""; }
    }

    private static boolean eq(String a, String b) {
        String x = a == null ? "" : a.trim(), y = b == null ? "" : b.trim();
        return x.equals(y);
    }

    /** حفظ خانة: المادة + الفصل (أو مسحها لو sub < 0) */
    private static void putCell(android.app.Activity a, String dayAr, int period, int sub, String cls) {
        try {
            JSONObject o = new JSONObject(Prefs.p(a).getString("schedule", "{}"));
            if (sub < 0) {
                o.remove(dayAr + ":" + period);
                o.remove(dayAr + ":" + period + "|c");
            } else {
                o.put(dayAr + ":" + period, sub);
                if (cls != null && cls.length() > 0) o.put(dayAr + ":" + period + "|c", cls);
                else o.remove(dayAr + ":" + period + "|c");
            }
            Prefs.p(a).edit().putString("schedule", o.toString()).apply();
            Sync.background(a);
            syncLessons(a);
        } catch (Exception e) { }
    }

    /** مودال الخانة: «فصولي» بضغطة، أو إدخال يدوي (مادة ← صف ← فصل)، مع تم/مسح/إلغاء */
    private static void pickCell(final android.app.Activity a, final String dayAr, final int period,
                                 final LinearLayout host) {
        final float d = a.getResources().getDisplayMetrics().density;
        String title = "الحصة " + AlarmScheduler.periodName(period - 1) + " · " + Lang.t(a, dayAr);

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * d);
        box.setPadding(pad, pad, pad, pad);

        // القيمة الحالية للخانة (زي قائمة ١٢٩٩ المنسدلة)
        int curSub = lessonOf(a, dayAr, period);
        String curCls = cellClass(a, dayAr, period);
        if (curSub >= 0 && curSub < Ui.SUBJECTS.length) {
            String cur = Ui.SUBJECTS[curSub];
            if (curCls != null && curCls.length() > 0) cur = cur + " — " + curCls;
            TextView curV = new TextView(a);
            curV.setText(cur + "  ⌄");
            curV.setTextSize(13);
            curV.setGravity(Gravity.CENTER);
            curV.setTypeface(Ui.typeface(a, Ui.W_BOLD));
            curV.setTextColor(0xFF0E9E93);
            curV.setBackgroundResource(R.drawable.bg_tf_def);
            curV.setPadding((int) (10 * d), (int) (10 * d), (int) (10 * d), (int) (10 * d));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = (int) (10 * d);
            curV.setLayoutParams(clp);
            box.addView(curV);
        }

        TextView head = new TextView(a);
        head.setText("فصولي");
        head.setTextSize(11.5f);
        head.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        head.setTextColor(0xFF7E9A97);
        box.addView(head);

        final java.util.List<String> mine = Prefs.classLines(a);
        if (mine.isEmpty()) {
            TextView none = new TextView(a);
            none.setText("لسه مفيش فصول محفوظة — استخدم «إدخال يدوي» أو «فصولك» من الرئيسية.");
            none.setTextSize(11.5f);
            none.setTypeface(Ui.typeface(a, Ui.W_MED));
            none.setTextColor(0xFF9A6A2E);
            none.setPadding(0, (int) (6 * d), 0, (int) (8 * d));
            box.addView(none);
        } else {
            LinearLayout chips = new LinearLayout(a);
            chips.setOrientation(LinearLayout.HORIZONTAL);
            chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            int n = 0;
            for (final String line : mine) {
                if (n++ >= 8) break;
                TextView c = new TextView(a);
                c.setText(prettyClass(line));
                c.setTextSize(11.5f);
                c.setTypeface(Ui.typeface(a, Ui.W_BOLD));
                c.setTextColor(0xFF0E9E93);
                c.setBackgroundResource(R.drawable.bg_tf_def);
                c.setPadding((int) (10 * d), (int) (6 * d), (int) (10 * d), (int) (6 * d));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd((int) (6 * d));
                lp.topMargin = (int) (6 * d);
                c.setLayoutParams(lp);
                c.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        // سطر الفصل زي «عربي ٤/١» → نفصل المادة عن الفصل
                        int idx = subjectIndexFor(a, line);
                        String cls = classPartOf(line);
                        putCell(a, dayAr, period, idx, cls);
                        buildInline(a, host);
                    }
                });
                chips.addView(c);
            }
            box.addView(chips);
        }

        final AlertDialog dlg = new AlertDialog.Builder(a)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("تم", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface x, int w) { buildInline(a, host); }
                })
                .setNeutralButton("مسح", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface x, int w) {
                        putCell(a, dayAr, period, -1, null);
                        buildInline(a, host);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .create();
        dlg.show();

        // «إدخال يدوي» جوه نفس المودال
        TextView manual = new TextView(a);
        manual.setText("إدخال يدوي (مادة ← صف ← فصل)");
        manual.setTextSize(12.5f);
        manual.setTypeface(Ui.typeface(a, Ui.W_BOLD));
        manual.setTextColor(0xFF0E9E93);
        manual.setPadding(0, (int) (14 * d), 0, (int) (4 * d));
        box.addView(manual);
        manual.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dlg.dismiss();
                pickSubjectThenClass(a, dayAr, period, host);
            }
        });
    }

    /** إدخال يدوي: مادة ← صف ← فصل */
    private static void pickSubjectThenClass(final android.app.Activity a, final String dayAr,
                                             final int period, final LinearLayout host) {
        final String[] items = new String[Ui.SUBJECTS.length];
        for (int i = 0; i < Ui.SUBJECTS.length; i++) items[i] = Lang.t(a, Ui.SUBJECTS[i]);
        new AlertDialog.Builder(a)
                .setTitle("المادة")
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface x, final int which) {
                        final String[] grades = {"أولى", "تانية", "تالتة", "رابعة", "خامسة", "سادسة"};
                        new AlertDialog.Builder(a)
                                .setTitle("الصف")
                                .setItems(grades, new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface y, final int g) {
                                        final String[] secs = {"١", "٢", "٣", "٤"};
                                        new AlertDialog.Builder(a)
                                                .setTitle("الفصل")
                                                .setItems(secs, new DialogInterface.OnClickListener() {
                                                    public void onClick(DialogInterface z, int s) {
                                                        String cls = grades[g] + "/" + secs[s];
                                                        putCell(a, dayAr, period, which, cls);
                                                        buildInline(a, host);
                                                    }
                                                }).show();
                                    }
                                }).show();
                    }
                }).show();
    }

    /** «عربي ٤/١» → فهرس المادة لو موجود */
    /** «1|0|4|1» → «عربي ٤/١» (زي ١٢٩٩) */
    private static String prettyClass(String line) {
        String[] f = line.split("\\|");
        if (f.length >= 4) {
            try {
                int s = Integer.parseInt(f[1].trim());
                int g = Integer.parseInt(f[2].trim());
                String sec = f[3].trim();
                String nm = (s >= 0 && s < Ui.SUBJECTS.length) ? Ui.SUBJECTS[s] : "";
                return nm + " " + f12(g) + "/" + f12(Integer.parseInt(sec));
            } catch (Exception e) { }
        }
        return line;
    }

    private static String f12(int n) {
        String ar = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : String.valueOf(n).toCharArray()) b.append(ar.charAt(ch - '0'));
        return b.toString();
    }

    private static int subjectIndexFor(android.app.Activity a, String line) {
        String[] f = line.split("\\|");
        if (f.length >= 2) {
            try { return Integer.parseInt(f[1].trim()); } catch (Exception e) { }
        }
        for (int i = 0; i < Ui.SUBJECTS.length; i++) {
            if (line.contains(Ui.SUBJECTS[i])) return i;
        }
        return 0;
    }

    /** «عربي ٤/١» → «٤/١» */
    private static String classPartOf(String line) {
        String[] parts = line.split("\\s+");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }

    private void build() {
        buildInline(this, box);
    }

    private void pickDays() {
        final String[] items = { getString(R.string.work_days_5), getString(R.string.work_days_6) };
        int cur = Prefs.workDays(this) == 6 ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(R.string.work_days)
                .setSingleChoiceItems(items, cur, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        Prefs.setWorkDays(ScheduleActivity.this, which == 1 ? 6 : 5);
                        dlg.dismiss();
                        build();
                    }
                }).show();
    }

    private void pick(final String dayAr, final int period) {
        final String[] items = new String[Ui.SUBJECTS.length + 1];
        for (int i = 0; i < Ui.SUBJECTS.length; i++) items[i] = Lang.t(this, Ui.SUBJECTS[i]);
        items[Ui.SUBJECTS.length] = getString(R.string.clear_period);
        new AlertDialog.Builder(this)
                .setTitle(Lang.t(this, dayAr) + " · " + (Lang.on(this) ? "Period " + period : "الحصة " + AR[period]))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        put(dayAr, period, which == Ui.SUBJECTS.length ? -1 : which);
                        build();
                    }
                }).show();
    }

    /** نص حصص النهارده للوحة الرئيسية */
    public static String todayText(android.app.Activity a) {
        try {
            int day = Days.todayIndex(a);
            if (day < 0) return a.getString(R.string.no_lessons_today);
            String dayAr = Days.names(a)[day];
            StringBuilder sb = new StringBuilder();
            for (int p = 1; p <= PERIODS; p++) {
                int sub = new JSONObject(Prefs.p(a).getString("schedule", "{}")).optInt(dayAr + ":" + p, -1);
                if (sub < 0 || sub >= Ui.SUBJECTS.length) continue;
                if (sb.length() > 0) sb.append("\n");
                sb.append(Lang.on(a) ? "Period " + p : "الحصة " + AR[p]).append(" — ").append(Lang.t(a, Ui.SUBJECTS[sub]));
            }
            return sb.length() > 0 ? sb.toString() : a.getString(R.string.no_lessons_today);
        } catch (Exception e) { return a.getString(R.string.no_lessons_today); }
    }
}
