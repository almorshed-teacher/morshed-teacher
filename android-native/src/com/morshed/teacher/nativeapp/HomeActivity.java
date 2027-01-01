package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** الشاشة الرئيسية — مطابقة لتصميم ١٢٩٩ */
public class HomeActivity extends Activity {
    public static boolean foreground = false;
    private static final String APP_LINK = "https://morshed-teacher.surge.sh";
    private static final String FACEBOOK = "https://www.facebook.com/share/19oBGCj5E9/";
    private static final String WHATSAPP = "https://wa.me/201212100188";
    private static final int RC_PHOTO = 4201;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_home);
        Ui.fonts(findViewById(android.R.id.content), this);

        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayDate(this));

        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { open(SettingsActivity.class); }
        });

        findViewById(R.id.btnPhoto).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickPhoto(); }
        });

        findViewById(R.id.tabClasses).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(true); }
        });
        findViewById(R.id.tabSchedule).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(false); }
        });

        click(R.id.cardDist, DistActivity.class);
        click(R.id.cardPrep, PrepActivity.class);
        click(R.id.cardPerf, PerfActivity.class);
        click(R.id.cardAssess, AssessActivity.class);
        click(R.id.cardRasd, RasdActivity.class);
        findViewById(R.id.cardBooks).setVisibility(View.GONE);
        click(R.id.cardAll, null);

        findViewById(R.id.btnShare).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, "تطبيق مرشد المعلم: " + APP_LINK);
                    startActivity(Intent.createChooser(i, getString(R.string.share_app)));
                } catch (Exception e) { Ui.toast(HomeActivity.this, getString(R.string.soon)); }
            }
        });

        findViewById(R.id.navHome).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { }
        });
        findViewById(R.id.navVisit).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openUrl(FACEBOOK); }
        });
        findViewById(R.id.navContact).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openUrl(WHATSAPP); }
        });
        findViewById(R.id.navMore).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(HomeActivity.this, getString(R.string.soon)); }
        });
    }

    /** اختيار صورة من الجهاز — الصورة اختيارية، والدايرة نفسها هي الزرار */
    private void pickPhoto() {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(i, "اختار صورة"), RC_PHOTO);
        } catch (Exception e) {
            try {
                startActivityForResult(new Intent(Intent.ACTION_PICK,
                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI), RC_PHOTO);
            } catch (Exception e2) {
                Ui.toast(this, "مش قادر أفتح صور الجهاز");
            }
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == RC_PHOTO && res == RESULT_OK && data != null && data.getData() != null) {
            boolean ok = Photo.save(this, data.getData());
            if (ok) { showPhoto(); Ui.toast(this, "اتحفظت"); }
            else Ui.toast(this, "مش قادر أقرا الصورة دي، جرّب صورة تانية");
        }
    }

    private void showPhoto() {
        try {
            android.widget.ImageView av = (android.widget.ImageView) findViewById(R.id.avatar);
            int px = (int) (44 * getResources().getDisplayMetrics().density);
            Bitmap b = Photo.loadCircle(this, px * 2);
            if (b != null) {
                av.setPadding(0, 0, 0, 0);
                av.setImageBitmap(b);
            } else {
                int pad = (int) (7 * getResources().getDisplayMetrics().density);
                av.setPadding(pad, pad, pad, pad);
                av.setImageResource(R.drawable.ic_avatar);
            }
        } catch (Exception e) { }
    }

    private void click(int id, final Class<?> target) {
        findViewById(id).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (target == null) { Ui.toast(HomeActivity.this, getString(R.string.soon)); return; }
                open(target);
            }
        });
    }

    private void open(Class<?> target) {
        try { startActivity(new Intent(this, target)); } catch (Exception e) { }
    }

    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Ui.toast(this, getString(R.string.soon)); }
    }

    private void selectTab(boolean classes) {
        findViewById(R.id.underlineClasses).setVisibility(classes ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.underlineSchedule).setVisibility(classes ? View.INVISIBLE : View.VISIBLE);
        Ui.toast(this, getString(R.string.soon));
    }

    private void refresh() {
        String name = Prefs.name(this);
        ((TextView) findViewById(R.id.greeting)).setText(Ui.greeting(this));
        ((TextView) findViewById(R.id.userName)).setText(
                name.length() == 0 ? getString(R.string.teacher_prefix).trim()
                        : getString(R.string.teacher_prefix) + name);
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayDate(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        refresh();
        showPhoto();
        AlarmScheduler.reschedule(this);
    }

    @Override
    protected void onPause() {
        foreground = false;
        super.onPause();
    }
}
