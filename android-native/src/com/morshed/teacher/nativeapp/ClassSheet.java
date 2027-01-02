package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * شيت «اختار الفصل» زي ١٢٩٩ بالحرف:
 * ١. المادة (مواد التخصص + المواد الإضافية) ← ٢. الصف ← ٣. الفصل (١..٦ وممكن أكتر من فصل)
 * ← «إضافة» بتجمّع في بوكس «فصولك (١)» بشرائح بتتشال بـ ✕ ← «حفظ» بتقفل وتحدّث الرئيسية.
 */
public class ClassSheet {
    public interface OnDone { void onDone(); }

    /** نفس SUBSHORT بتاع ١٢٩٩ */
    static final String[] SHORT = {"عربي", "إنجليزي", "رياضيات", "دراسات", "علوم", "دين",
            "فنية", "تكنولوجيا", "مجالات", "موسيقية", "بدنية", "توكاتسو"};
    /** المواد الإضافية اللي ١٢٩٩ بيحطها بعد مواد التخصص */
    private static final int[] EXTRA = {10, 11, 6, 7, 8, 9};

    private final Activity a;
    private final FrameLayout layer;
    private final OnDone done;
    private final float d;

    private boolean showExtra = false;
    private Integer sub = null;
    private Integer grade = null;
    private final ArrayList<Integer> secs = new ArrayList<Integer>();

    private LinearLayout subBox, gradeBox, secBox, addedBox;
    private TextView help;
    private TextView addBtn;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public static void show(Activity act, FrameLayout layer, OnDone done) {
        new ClassSheet(act, layer, done).build();
    }

    private ClassSheet(Activity act, FrameLayout layer, OnDone done) {
        this.a = act;
        this.layer = layer;
        this.done = done;
        this.d = act.getResources().getDisplayMetrics().density;
    }

    // ---------- بناء الشيت ----------

    private void build() {
        layer.removeAllViews();

        FrameLayout scrim = new FrameLayout(a);
        scrim.setBackgroundColor(0x73180C2C);
        scrim.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { close(false); }
        });
        layer.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 22, 0, 0));
        int cp = (int) (13 * d);
        card.setPadding(cp, cp, cp, cp);
        card.setElevation(18 * d);
        int w = Math.min((int) (340 * d),
                a.getResources().getDisplayMetrics().widthPixels - (int) (48 * d));
        // الشيت جوّه سكرول بارتفاع بيتظبط على قد المحتوى، وبحد أقصى ٩٠٪ من الشاشة
        final ScrollView sc = new ScrollView(a);
        sc.setFillViewport(false);
        sc.setVerticalScrollBarEnabled(false);
        FrameLayout.LayoutParams scp = new FrameLayout.LayoutParams(w,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scp.gravity = Gravity.CENTER;
        scrim.addView(sc, scp);
        sc.addView(card, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final int maxH = (int) (a.getResources().getDisplayMetrics().heightPixels * 0.9f);
        card.post(new Runnable() {
            public void run() {
                int ch = card.getHeight();
                if (ch > maxH) {
                    ViewGroup.LayoutParams lp = sc.getLayoutParams();
                    lp.height = maxH;
                    sc.setLayoutParams(lp);
                }
            }
        });

        // العنوان + ✕
        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("اختار الفصل", 16, 0xFF1A4541, Ui.W_BOLD);
        head.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView x = text("✕", 14, 0xFF2FBFB1, Ui.W_BOLD);
        x.setGravity(Gravity.CENTER);
        x.setBackground(round(0xFFF0FAF9, 15, 0, 0));
        x.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { close(false); }
        });
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams((int) (30 * d), (int) (30 * d));
        head.addView(x, xlp);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = (int) (12 * d);
        card.addView(head, hlp);

        // السطر الإرشادي
        TextView hint = text("اختر المادة ثم الصف ثم الفصل", 12.5f, 0xFF9AA5A3, Ui.W_BOLD);
        LinearLayout.LayoutParams hl2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hl2.bottomMargin = (int) (6 * d);
        card.addView(hint, hl2);

        card.addView(label("١. المادة"));
        subBox = new LinearLayout(a);
        subBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(subBox);

        card.addView(label("٢. الصف"));
        gradeBox = new LinearLayout(a);
        gradeBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(gradeBox);

        card.addView(label("٣. الفصل"));
        secBox = new LinearLayout(a);
        secBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(secBox);

        help = text("اختار الصف الأول", 11.5f, 0xFF9AA5A3, Ui.W_BOLD);
        help.setPadding((int) (2 * d), (int) (2 * d), (int) (2 * d), (int) (6 * d));
        card.addView(help);

        addedBox = new LinearLayout(a);
        addedBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(addedBox);

        addBtn = text("إضافة", 14, 0xFFFFFFFF, Ui.W_BOLD);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setBackground(a.getResources().getDrawable(R.drawable.bg_clsg_on));
        addBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { addSelected(); }
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (44 * d));
        alp.topMargin = (int) (12 * d);
        card.addView(addBtn, alp);

        TextView save = text("حفظ", 16, 0xFF12A594, Ui.W_BOLD);
        save.setGravity(Gravity.CENTER);
        save.setBackground(round(0xFFEAF7F5, 14, 0, 0));
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { close(true); }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        slp.topMargin = (int) (8 * d);
        card.addView(save, slp);

        redraw();
        layer.setVisibility(View.VISIBLE);
    }

    // ---------- إعادة الرسم ----------

    private void redraw() {
        drawSubs();
        drawGrades();
        drawSecs();
        drawAdded();
        help.setVisibility(grade == null ? View.VISIBLE : View.GONE);
        boolean ok = sub != null && grade != null && !secs.isEmpty();
        addBtn.setEnabled(ok);
        addBtn.setAlpha(ok ? 1f : 0.45f);
        addBtn.setText(secs.size() > 1 ? ("إضافة (" + ar(secs.size()) + ")") : "إضافة");
    }

    private void drawSubs() {
        subBox.removeAllViews();
        int[] core = coreSubs();
        LinearLayout row = null;
        int n = core.length + EXTRA.length;
        int idx = 0;
        for (int i = 0; i < core.length; i++) {
            if (idx % 4 == 0) { row = newRow(); subBox.addView(row); }
            final int k = core[i];
            TextView b = chip(SHORT[k], sub != null && sub == k);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { sub = k; redraw(); }
            });
            cell(row, b, idx % 4);
            idx++;
        }
        if (!showExtra) {
            if (idx % 4 == 0) { row = newRow(); subBox.addView(row); }
            TextView more = chip("+ مادة تانية", false);
            more.setBackground(round(0x00FFFFFF, 10, 0xFF9CCFC8, 1));  // إطار منقّط شكله
            more.setTextColor(0xFF0E9E93);
            more.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showExtra = true; redraw(); }
            });
            cell(row, more, idx % 4);
            idx++;
        } else {
            for (int i = 0; i < EXTRA.length; i++) {
                if (idx % 4 == 0) { row = newRow(); subBox.addView(row); }
                final int k = EXTRA[i];
                TextView b = chip(SHORT[k], sub != null && sub == k);
                b.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { sub = k; redraw(); }
                });
                cell(row, b, idx % 4);
                idx++;
            }
        }
    }

    private void drawGrades() {
        gradeBox.removeAllViews();
        int n = Prefs.stage(a) == 2 ? 3 : 6;
        LinearLayout row = null;
        for (int g = 1; g <= n; g++) {
            if ((g - 1) % 3 == 0) { row = newRow(); gradeBox.addView(row); }
            final int gg = g;
            TextView b = chip(Ui.gradeNameFor(a, g), grade != null && grade == g);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { grade = gg; redraw(); }
            });
            cell(row, b, (g - 1) % 3);
        }
    }

    private void drawSecs() {
        secBox.removeAllViews();
        LinearLayout row = newRow();
        secBox.addView(row);
        for (int c = 1; c <= 6; c++) {
            final int cc = c;
            boolean on = secs.contains(c);
            TextView b = circle(ar(c), on);
            if (grade == null) {
                b.setAlpha(0.45f);
                b.setClickable(false);
            } else {
                b.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (secs.contains(cc)) secs.remove(Integer.valueOf(cc));
                        else secs.add(cc);
                        redraw();
                    }
                });
            }
            cell(row, b, c - 1);
        }
    }

    private void drawAdded() {
        addedBox.removeAllViews();
        List<String> list = Prefs.classLines(a);
        if (list.isEmpty()) return;

        TextView lab = text("فصولك (" + ar(list.size()) + ")", 11, 0xFF7CA8A4, Ui.W_BOLD);
        lab.setPadding((int) (2 * d), (int) (12 * d), (int) (2 * d), (int) (6 * d));
        addedBox.addView(lab);

        // مجمّعة بالمادة زي ١٢٩٩: اسم المادة وبعدها شرائح «١/١ ✕»
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);
        addedBox.addView(wrap);

        ArrayList<Integer> order = new ArrayList<Integer>();
        ArrayList<ArrayList<int[]>> groups = new ArrayList<ArrayList<int[]>>();
        ArrayList<Integer> indexes = new ArrayList<Integer>();
        for (int i = 0; i < list.size(); i++) {
            int[] f = parse(list.get(i));
            if (f == null) continue;
            int pos = order.indexOf(f[1]);
            if (pos < 0) {
                order.add(f[1]);
                groups.add(new ArrayList<int[]>());
                indexes.add(i);
                pos = order.size() - 1;
            }
            groups.get(pos).add(new int[]{f[1], f[2], f[3], i});
        }

        for (int gi = 0; gi < order.size(); gi++) {
            LinearLayout line = new LinearLayout(a);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.bottomMargin = (int) (5 * d);
            line.setLayoutParams(llp);

            int sIdx = order.get(gi);
            TextView nm = text(SHORT[Math.max(0, Math.min(SHORT.length - 1, sIdx))],
                    10.5f, 0xFF22A89B, Ui.W_BOLD);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    (int) (52 * d), ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.setMarginEnd((int) (6 * d));
            line.addView(nm, nlp);

            LinearLayout chips = new LinearLayout(a);
            chips.setOrientation(LinearLayout.HORIZONTAL);
            line.addView(chips, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            ArrayList<int[]> grp = groups.get(gi);
            for (int j = 0; j < grp.size(); j++) {
                final int[] it = grp.get(j);
                TextView c = text(ar(it[1]) + "/" + ar(it[2]) + " ✕", 11, 0xFF1B7A45, Ui.W_BOLD);
                c.setGravity(Gravity.CENTER);
                c.setBackground(round(0xFFE7F8EE, 10, 0xFFBEE9CF, 1));
                c.setPadding((int) (9 * d), (int) (6 * d), (int) (9 * d), (int) (6 * d));
                c.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        int idx = findIndex(it[1], it[2], it[3]);
                        if (idx >= 0) {
                            Prefs.removeClass(a, idx);
                            redraw();
                        }
                    }
                });
                LinearLayout.LayoutParams ccp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ccp.setMarginEnd((int) (5 * d));
                chips.addView(c, ccp);
            }
            wrap.addView(line);
        }
    }

    // ---------- العمليات ----------

    private void addSelected() {
        if (sub == null || grade == null || secs.isEmpty()) return;
        int added = 0, dup = 0;
        for (int i = 0; i < secs.size(); i++) {
            int sec = secs.get(i);
            if (Prefs.hasClass(a, sub, grade, sec)) { dup++; continue; }
            Prefs.addClass(a, Prefs.stage(a), sub, grade, sec);
            added++;
        }
        StringBuilder nm = new StringBuilder();
        if (secs.size() > 1) {
            nm.append("فصول ").append(ar(grade)).append(": ");
            for (int i = 0; i < secs.size(); i++) {
                if (i > 0) nm.append(" و ");
                nm.append(ar(secs.get(i)));
            }
        } else {
            // السيكشن الفاضي يتكتب «٤» مش «٤/٠» زي clsNum في ١٢٩٩
            nm.append(SHORT[sub]).append(' ').append(ar(grade));
            if (secs.get(0) > 0) nm.append('/').append(ar(secs.get(0)));
        }
        final String msg = added > 0 ? ("تمت إضافة " + nm) : ("موجود أصلًا: " + nm);

        sub = null;
        grade = null;
        secs.clear();
        redraw();

        final TextView ok = text(msg, 11.5f, 0xFF1B7A45, Ui.W_BOLD);
        ok.setPadding((int) (2 * d), (int) (8 * d), (int) (2 * d), 0);
        addedBox.addView(ok);
        handler.postDelayed(new Runnable() {
            public void run() {
                if (ok.getParent() instanceof ViewGroup) {
                    ((ViewGroup) ok.getParent()).removeView(ok);
                }
            }
        }, 2200);
    }

    private void close(boolean saved) {
        layer.removeAllViews();
        layer.setVisibility(View.GONE);
        if (saved && done != null) done.onDone();
    }

    // ---------- أدوات ----------

    private int findIndex(int s, int g, int c) {
        List<String> list = Prefs.classLines(a);
        for (int i = 0; i < list.size(); i++) {
            int[] f = parse(list.get(i));
            if (f != null && f[1] == s && f[2] == g && f[3] == c) return i;
        }
        return -1;
    }

    /** سطر الفصل «مرحلة|مادة|صف|فصل» — بيدعم السطور القديمة اللي من غير فصل */
    static int[] parse(String line) {
        if (line == null) return null;
        String[] f = line.split("\\|");
        if (f.length < 3) return null;
        try {
            int stage = Integer.parseInt(f[0]);
            int sub = Integer.parseInt(f[1]);
            int grade = Integer.parseInt(f[2]);
            int sec = f.length >= 4 ? Integer.parseInt(f[3]) : 0;
            return new int[]{stage, sub, grade, sec};
        } catch (Exception e) {
            return null;
        }
    }

    /** مواد التخصص زي ١٢٩٩: حسب مادة المعلم */
    private int[] coreSubs() {
        int cur = Prefs.subject(a);
        String nm = Ui.SUBJECTS[Math.max(0, Math.min(Ui.SUBJECTS.length - 1, cur))];
        if (nm.contains("الإنجليزية")) return new int[]{1};
        if (nm.contains("الرياضيات")) return new int[]{2};
        if (nm.contains("الدراسات")) return new int[]{3};
        if (nm.contains("العلوم")) return new int[]{4};
        if (nm.contains("العربية") || nm.contains("الإسلامية")) return new int[]{0, 5};
        return new int[]{0, 1, 2, 3, 4, 5};
    }

    private LinearLayout newRow() {
        LinearLayout r = new LinearLayout(a);
        r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8 * d);
        r.setLayoutParams(lp);
        return r;
    }

    private void cell(LinearLayout row, View v, int index) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (52 * d), 1f);
        if (index > 0) lp.setMarginStart((int) (8 * d));
        row.addView(v, lp);
    }

    private TextView text(String s, float size, int color, int weight) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Ui.typeface(a, weight));
        return t;
    }

    private TextView label(String s) {
        TextView t = text(s, 11.5f, 0xFF7CA8A4, Ui.W_BOLD);
        t.setPadding((int) (2 * d), (int) (6 * d), (int) (2 * d), (int) (6 * d));
        return t;
    }

    private TextView chip(String s, boolean on) {
        TextView t = text(s, 15, on ? 0xFFFFFFFF : 0xFF12786F, Ui.W_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(on ? 0xFF12A594 : 0xFFF4FCFA, 14,
                on ? 0xFF12A594 : 0xFFD6EDE9, 1.5f));
        return t;
    }

    private TextView circle(String s, boolean on) {
        TextView t = text(s, 17, on ? 0xFFFFFFFF : 0xFF12786F, Ui.W_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(on ? 0xFF12A594 : 0xFFF4FCFA, 26,
                on ? 0xFF12A594 : 0xFFD6EDE9, 1.5f));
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
        if (Lang.on(a)) return String.valueOf(n);
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : String.valueOf(n).toCharArray()) {
            b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        }
        return b.toString();
    }
}
