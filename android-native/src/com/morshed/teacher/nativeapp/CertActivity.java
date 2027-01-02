package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * شهادة تقدير — أندرويد أصلي بالكامل (بدل shahada.html).
 * الشهادة بتترسم Bitmap من الكود، وتتحفظ في التنزيلات وتتشارك كصورة.
 */
public class CertActivity extends BaseActivity {
    private Bitmap bmp;
    private EditText nameEd, classEd;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_cert);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.cert_title);
        ((TextView) findViewById(R.id.pageSub)).setText("اعمل شهادة تقدير لتلميذ واطبعها");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(CertActivity.this, SettingsActivity.class)); }
        });

        nameEd = (EditText) findViewById(R.id.stName);
        classEd = (EditText) findViewById(R.id.stClass);
        nameEd.setText(Prefs.p(this).getString("cert_name", ""));
        classEd.setText(Prefs.p(this).getString("cert_class", ""));
        TextWatcher w = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { redraw(); }
            public void afterTextChanged(Editable s) { }
        };
        nameEd.addTextChangedListener(w);
        classEd.addTextChangedListener(w);

        findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        findViewById(R.id.btnShare).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { share(); }
        });
        redraw();
    }

    private void redraw() {
        String nm = nameEd.getText().toString().trim();
        String cl = classEd.getText().toString().trim();
        Prefs.p(this).edit().putString("cert_name", nm).putString("cert_class", cl).apply();
        bmp = draw(nm, cl);
        ((ImageView) findViewById(R.id.certImg)).setImageBitmap(bmp);
    }

    /** الشهادة: ١٢٤٠×١٧٥٤ (A4) بخلفية كريمي وإطار ذهبي */
    private Bitmap draw(String student, String cls) {
        int w = 1240, h = 1754;
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        cv.drawColor(0xFFFBF7EE);

        // إطار مزدوج
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(10);
        p.setColor(0xFFF4B522);
        cv.drawRect(28, 28, w - 28, h - 28, p);
        p.setStrokeWidth(3);
        p.setColor(0xFF0E9E93);
        cv.drawRect(52, 52, w - 52, h - 52, p);
        p.setStyle(Paint.Style.FILL);

        // شريط علوي
        p.setColor(0xFF0E9E93);
        cv.drawRoundRect(new RectF(96, 96, w - 96, 250), 26, 26, p);
        p.setColor(0xFFFFFFFF);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(64);
        p.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        cv.drawText("مرشد المعلم", w / 2f, 195, p);

        p.setColor(0xFF103330);
        p.setTextSize(76);
        cv.drawText("شهادة تقدير", w / 2f, 430, p);

        p.setColor(0xFF7E9A97);
        p.setTextSize(38);
        p.setTypeface(Ui.typeface(this, Ui.W_MED));
        cv.drawText("تُمنح هذه الشهادة إلى", w / 2f, 530, p);

        p.setColor(0xFF0E9E93);
        p.setTextSize(84);
        p.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        cv.drawText(student.length() == 0 ? "اسم التلميذ" : student, w / 2f, 660, p);

        p.setColor(0xFF103330);
        p.setTextSize(34);
        p.setTypeface(Ui.typeface(this, Ui.W_MED));
        if (cls.length() > 0) cv.drawText(cls, w / 2f, 720, p);

        String[] lines = {
                "تقديرًا لاجتهاده وحسن سلوكه وتفاعله في الحصص،",
                "مع تمنياتنا له بدوام التوفيق والتفوق."
        };
        p.setColor(0xFF54706D);
        p.setTextSize(40);
        int y = 860;
        for (String ln : lines) {
            cv.drawText(ln, w / 2f, y, p);
            y += 70;
        }

        // خط توقيع
        p.setColor(0xFFE0D9C8);
        p.setStrokeWidth(3);
        cv.drawLine(w - 560, 1420, w - 180, 1420, p);
        p.setColor(0xFF103330);
        p.setTextSize(34);
        p.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        cv.drawText(Prefs.name(this).length() == 0 ? "معلم المادة" : Prefs.name(this), w - 370, 1480, p);
        p.setColor(0xFF7E9A97);
        p.setTextSize(28);
        p.setTypeface(Ui.typeface(this, Ui.W_MED));
        cv.drawText("معلم اللغة العربية", w - 370, 1530, p);

        p.setTextSize(28);
        cv.drawText(Ui.todayDate(this), 370, 1480, p);
        return bm;
    }

    private void save() {
        try {
            String name = "شهادة-" + (nameEd.getText().toString().trim().length() == 0
                    ? "تلميذ" : nameEd.getText().toString().trim()) + ".png";
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver()
                        .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri != null) {
                    java.io.OutputStream os = getContentResolver().openOutputStream(uri);
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
                    if (os != null) os.close();
                    Ui.toast(this, "اتحفظت في التنزيلات: " + name);
                    return;
                }
            }
            java.io.File dir = android.os.Environment
                    .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
            if (!dir.exists()) dir.mkdirs();
            java.io.File f = new java.io.File(dir, name);
            java.io.FileOutputStream fo = new java.io.FileOutputStream(f);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fo);
            fo.close();
            Ui.toast(this, "اتحفظت: " + f.getAbsolutePath());
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أحفظ الصورة");
        }
    }

    private void share() {
        try {
            // من غير AndroidX: بنحفظ الصورة في التنزيلات وبنشارك الـcontent Uri بتاعها
            String name = "شهادة-" + System.currentTimeMillis() + ".png";
            android.content.ContentValues v = new android.content.ContentValues();
            v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
            v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS);
            Uri u = getContentResolver()
                    .insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (u == null) { Ui.toast(this, "مش قادر أجهّز الصورة"); return; }
            java.io.OutputStream os = getContentResolver().openOutputStream(u);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            if (os != null) os.close();
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "مشاركة الشهادة"));
        } catch (Exception e) {
            Ui.toast(this, "استخدم «حفظ الصورة» وشاركها من المعرض");
        }
    }
}
