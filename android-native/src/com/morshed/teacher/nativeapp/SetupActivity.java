package com.morshed.teacher.nativeapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * «بيانات المعلم» — أول تشغيل بعد إنشاء الحساب، زي شاشة setup في ١٢٩٩ بالظبط:
 * صورة + التخصص + الاسم الأول واسم العائلة + النوع + نظام العمل، وبعدها «تم».
 */
public class SetupActivity extends BaseActivity {

    /** التخصصات الخمسة بنفس ترتيب ونص ١٢٩٩ */
    private static final String[] SPECS = {
            "لغة عربية ودراسات إسلامية",
            "اللغة الإنجليزية",
            "الرياضيات",
            "الدراسات الاجتماعية",
            "العلوم"};
    private static final String[] GENDERS = {"ذكر", "أنثى"};
    private static final String[] WORK = {"٥ أيام — الأحد للخميس", "٦ أيام — السبت للخميس"};

    private static final int RC_PHOTO = 4301;

    private float d;
    private TextView specVal, genVal, workVal;
    private ImageView avatar;
    private EditText first, second;

    private String spec = "";
    private String gender = "m";
    private int workDays = 5;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        spec = Prefs.specialty(this);
        gender = Prefs.gender(this);
        workDays = Prefs.workDays(this);
        build();
    }

    private int col(int id) { return getResources().getColor(id); }

    private GradientDrawable round(int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(radiusDp * d);
        if (stroke != 0) g.setStroke((int) (strokeDp * d), stroke);
        return g;
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(col(R.color.bg));
        sv.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * d);
        root.setPadding(pad, (int) (22 * d), pad, (int) (22 * d));
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView h = new TextView(this);
        h.setText("أهلاً بك في مرشد المعلم");
        h.setTextSize(21);
        h.setGravity(Gravity.CENTER);
        h.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        h.setTextColor(col(R.color.ink));
        root.addView(h);

        TextView sub = new TextView(this);
        sub.setText("بياناتك بتخلّي التطبيق على مقاسك");
        sub.setTextSize(12.5f);
        sub.setGravity(Gravity.CENTER);
        sub.setTypeface(Ui.typeface(this, Ui.W_MED));
        sub.setTextColor(0xFF7E9A97);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = (int) (5 * d);
        slp.bottomMargin = (int) (16 * d);
        root.addView(sub, slp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFFFFFFFF, 20, 0xFFE7F3F1, 1));
        card.setElevation(2 * d);
        int p = (int) (16 * d);
        card.setPadding(p, p, p, p);
        root.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // صورة المعلم + شارة الكاميرا
        FrameLayout ph = new FrameLayout(this);
        FrameLayout circle = new FrameLayout(this);
        circle.setBackground(round(0xFFE7F8F6, 48, 0, 0));
        avatar = new ImageView(this);
        if (Photo.exists(this)) avatar.setImageBitmap(Photo.loadCircle(this, (int) (92 * d)));
        else avatar.setImageResource(R.drawable.ic_avatar);
        FrameLayout.LayoutParams alp = new FrameLayout.LayoutParams((int) (92 * d), (int) (92 * d));
        alp.gravity = Gravity.CENTER;
        circle.addView(avatar, alp);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams((int) (92 * d), (int) (92 * d));
        clp.gravity = Gravity.CENTER;
        ph.addView(circle, clp);

        FrameLayout cam = new FrameLayout(this);
        cam.setBackground(round(0xFF12A594, 16, 0xFFFFFFFF, 2));
        ImageView camIc = new ImageView(this);
        camIc.setImageResource(R.drawable.ic_pic);
        FrameLayout.LayoutParams cilp = new FrameLayout.LayoutParams((int) (16 * d), (int) (16 * d));
        cilp.gravity = Gravity.CENTER;
        cam.addView(camIc, cilp);
        FrameLayout.LayoutParams camlp = new FrameLayout.LayoutParams((int) (30 * d), (int) (30 * d));
        camlp.gravity = Gravity.CENTER;
        camlp.leftMargin = (int) (66 * d);
        camlp.topMargin = (int) (66 * d);
        ph.addView(cam, camlp);

        LinearLayout.LayoutParams phlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (100 * d));
        phlp.bottomMargin = (int) (6 * d);
        card.addView(ph, phlp);
        ph.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickPhoto(); }
        });

        // التخصص
        specVal = addPicker(card, "التخصص", spec.length() == 0 ? "اختر التخصص" : spec, new View.OnClickListener() {
            public void onClick(View v) { chooseSpec(); }
        });

        // الاسم الأول واسم العائلة
        first = addField(card, "الاسم الأول", Prefs.name(this));
        second = addField(card, "الاسم الثاني (العائلة)", Prefs.name2(this));

        // النوع
        genVal = addPicker(card, "النوع", "f".equals(gender) ? "أنثى" : "ذكر", new View.OnClickListener() {
            public void onClick(View v) { chooseGender(); }
        });

        // نظام العمل
        workVal = addPicker(card, "نظام العمل", workDays == 6 ? WORK[1] : WORK[0], new View.OnClickListener() {
            public void onClick(View v) { chooseWork(); }
        });

        // زر تم
        TextView ok = new TextView(this);
        ok.setText("تم");
        ok.setTextSize(16);
        ok.setGravity(Gravity.CENTER);
        ok.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        ok.setTextColor(0xFFFFFFFF);
        ok.setBackground(round(0xFF12A594, 14, 0, 0));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (50 * d));
        olp.topMargin = (int) (18 * d);
        root.addView(ok, olp);
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });

        setContentView(sv);
        Ui.fonts(sv, this);
    }

    private void showPhoto() {
        if (avatar == null) return;
        android.graphics.Bitmap bm = Photo.loadCircle(this, (int) (92 * d));
        if (bm != null) { avatar.setImageBitmap(bm); avatar.setPadding(0, 0, 0, 0); }
    }

    /** صورة المعلم اختيارية — الضغط على الدايرة بيفتح صور الجهاز */
    private void pickPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(i, "اختار صورة"), RC_PHOTO);
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أفتح صور الجهاز");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == RC_PHOTO && res == RESULT_OK && data != null && data.getData() != null) {
            if (Photo.save(this, data.getData())) { showPhoto(); Ui.toast(this, "اتحفظت"); }
            else Ui.toast(this, "مش قادر أقرا الصورة دي، جرّب صورة تانية");
        }
    }

    private TextView addPicker(LinearLayout card, String label, String value, View.OnClickListener click) {
        TextView lab = new TextView(this);
        lab.setText(label);
        lab.setTextSize(11.5f);
        lab.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        lab.setTextColor(0xFF7E9A97);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = (int) (12 * d);
        llp.bottomMargin = (int) (5 * d);
        card.addView(lab, llp);

        FrameLayout row = new FrameLayout(this);
        row.setBackgroundResource(R.drawable.bg_field);
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(14);
        tv.setTypeface(Ui.typeface(this, Ui.W_MED));
        tv.setTextColor(0xFF1F2A2E);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.gravity = Gravity.CENTER_VERTICAL | Gravity.RIGHT;
        tlp.rightMargin = (int) (38 * d);
        tlp.leftMargin = (int) (14 * d);
        row.addView(tv, tlp);

        ImageView chev = new ImageView(this);
        chev.setImageResource(R.drawable.ic_chev_down);
        FrameLayout.LayoutParams chlp = new FrameLayout.LayoutParams((int) (16 * d), (int) (16 * d));
        chlp.gravity = Gravity.CENTER_VERTICAL | Gravity.LEFT;
        chlp.leftMargin = (int) (14 * d);
        row.addView(chev, chlp);

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        card.addView(row, rlp);
        row.setOnClickListener(click);
        return tv;
    }

    private EditText addField(LinearLayout card, String label, String value) {
        TextView lab = new TextView(this);
        lab.setText(label);
        lab.setTextSize(11.5f);
        lab.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        lab.setTextColor(0xFF7E9A97);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = (int) (12 * d);
        llp.bottomMargin = (int) (5 * d);
        card.addView(lab, llp);

        EditText et = new EditText(this);
        et.setText(value);
        et.setTextSize(14);
        et.setTypeface(Ui.typeface(this, Ui.W_MED));
        et.setTextColor(0xFF1F2A2E);
        et.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        et.setBackgroundResource(R.drawable.bg_field);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setSingleLine(true);
        et.setPadding((int) (14 * d), 0, (int) (14 * d), 0);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        card.addView(et, elp);
        return et;
    }

    private void chooseSpec() {
        new AlertDialog.Builder(this)
                .setTitle("التخصص")
                .setItems(SPECS, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        spec = SPECS[which];
                        specVal.setText(spec);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void chooseGender() {
        new AlertDialog.Builder(this)
                .setTitle("النوع")
                .setItems(GENDERS, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        gender = which == 1 ? "f" : "m";
                        genVal.setText(GENDERS[which]);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void chooseWork() {
        new AlertDialog.Builder(this)
                .setTitle("نظام العمل")
                .setItems(WORK, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dlg, int which) {
                        workDays = which == 1 ? 6 : 5;
                        workVal.setText(WORK[which]);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void save() {
        String n1 = first.getText().toString().trim();
        if (spec.length() == 0) { Ui.toast(this, "اختار التخصص الأول"); return; }
        if (n1.length() == 0) { Ui.toast(this, "اكتب اسمك الأول"); return; }
        Prefs.setName(this, n1);
        Prefs.setName2(this, second.getText().toString());
        Prefs.setSpecialty(this, spec);
        Prefs.setGender(this, gender);
        Prefs.setWorkDays(this, workDays);
        Prefs.setSetupDone(this, true);
        // نرفع الاسم للسيرفر في الخلفية (لوحة التحكم تعرضه)
        new Thread(new Runnable() {
            public void run() { Sync.pushProfile(SetupActivity.this); }
        }).start();
        Intent i = new Intent(this, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
