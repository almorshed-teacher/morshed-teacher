package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** الشاشة الرئيسية — مطابقة لتصميم ١٢٩٩ */
public class HomeActivity extends BaseActivity {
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

        ((TextView) findViewById(R.id.dateWeek)).setText(Ui.todayWeek(this));
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayDateOnly(this));

        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { open(SettingsActivity.class); }
        });

        findViewById(R.id.btnPhoto).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickPhoto(); }
        });

        findViewById(R.id.panelAction).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setEditClass(HomeActivity.this, -1);
                open(PickActivity.class);
            }
        });
        findViewById(R.id.tabClasses).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(true); showPanel(true); }
        });
        findViewById(R.id.tabSchedule).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(false); showPanel(false); }
        });

        click(R.id.cardDist, DistActivity.class);
        click(R.id.cardPrep, PrepActivity.class);
        click(R.id.cardPerf, PerfActivity.class);
        click(R.id.cardAssess, AssessActivity.class);
        click(R.id.cardRasd, RasdActivity.class);
        findViewById(R.id.cardBooks).setVisibility(View.GONE);
        findViewById(R.id.cardAll).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(HomeActivity.this, SectionsActivity.class)); }
        });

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
            public void onClick(View v) { showMoreSheet(); }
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

    /** لوحة فصولك/جدولك تحت التبويبات — نفس فكرة ١٢٩٩ (فاضية لحد ما تبقى فيه بيانات) */
    private void showPanel(boolean classes) {
        View p = findViewById(R.id.tabPanel);
        TextView t = (TextView) findViewById(R.id.panelTitle);
        TextView m = (TextView) findViewById(R.id.panelMeta);
        if (p.getVisibility() == View.VISIBLE && panelIsClasses == classes) {
            p.setVisibility(View.GONE);
            return;
        }
        panelIsClasses = classes;
        p.setVisibility(View.VISIBLE);
        if (classes) {
            String raw = Prefs.classesRaw(this);
            if (raw.length() == 0) {
                t.setText(getString(R.string.pick_classes));
                m.setText(getString(R.string.no_classes_yet));
            } else {
                StringBuilder sb = new StringBuilder();
                String[] lines = raw.split("\n");
                for (String ln : lines) {
                    String[] f = ln.split("\\|");
                    if (f.length < 3) continue;
                    try {
                        int st = Integer.parseInt(f[0]), sub = Integer.parseInt(f[1]), gr = Integer.parseInt(f[2]);
                        if (sb.length() > 0) sb.append("\n");
                        sb.append(Lang.t(this, Ui.SUBJECTS[Math.max(0, Math.min(Ui.SUBJECTS.length - 1, sub))]))
                          .append(Lang.on(this) ? " — Grade " : " — الصف ")
                          .append(Ui.gradeNameFor(this, gr))
                          .append(Lang.on(this) ? (st == 2 ? " Preparatory" : " Primary")
                                  : (st == 2 ? " الإعدادي" : " الابتدائي"));
                    } catch (Exception e) { }
                }
                t.setText(R.string.tab_classes);
                m.setText(sb.length() > 0 ? sb.toString() : getString(R.string.no_classes_yet));
            }
        } else {
            t.setText(R.string.tab_schedule);
            m.setText(ScheduleActivity.todayText(this));
        }
        p.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                open(classes ? ClassesActivity.class : ScheduleActivity.class);
            }
        });
    }

    private boolean panelIsClasses = true;

    /** شيت «المزيد» زي ١٢٩٩: ٦ عناصر من تحت */
    private void showMoreSheet() {
        final android.app.Dialog dlg = new android.app.Dialog(this, R.style.SheetTheme);
        View v = getLayoutInflater().inflate(R.layout.sheet_more, null);
        dlg.setContentView(v);
        android.view.Window win = dlg.getWindow();
        if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            win.setGravity(android.view.Gravity.BOTTOM);
            win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
        }
        android.widget.LinearLayout list = (android.widget.LinearLayout) v.findViewById(R.id.sheetList);
        sheetRow(dlg, list, R.drawable.ic_award, getString(R.string.cert_title), CertActivity.class);
        sheetRow(dlg, list, R.drawable.ic_mic, getString(R.string.radio_title), RadioActivity.class);
        sheetRow(dlg, list, R.drawable.ic_calendar, getString(R.string.holidays_title), HolidaysActivity.class);
        sheetRow(dlg, list, R.drawable.ic_book, getString(R.string.packet_title), PacketActivity.class);
        final android.widget.LinearLayout listRef = list;
        View share = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, listRef, false);
        ((android.widget.ImageView) share.findViewById(R.id.sheetIcon)).setImageResource(R.drawable.ic_share);
        ((android.widget.TextView) share.findViewById(R.id.sheetLabel)).setText(R.string.invite_title);
        share.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { dlg.dismiss(); shareApp(); }
        });
        listRef.addView(share);
        View settings = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, listRef, false);
        ((android.widget.ImageView) settings.findViewById(R.id.sheetIcon)).setImageResource(R.drawable.ic_gear);
        ((android.widget.TextView) settings.findViewById(R.id.sheetLabel)).setText(R.string.settings_title);
        settings.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { dlg.dismiss(); open(SettingsActivity.class); }
        });
        listRef.addView(settings);
        // زيادة على ١٢٩٩: شاشة الحساب والمزامنة (الموقع بيفتحها في صفحة لوحده)
        sheetRow(dlg, listRef, R.drawable.ic_eye, getString(R.string.account_title), LoginActivity.class);
        Ui.fonts(v, this);
        dlg.show();
    }

    private void sheetRow(final android.app.Dialog dlg, android.widget.LinearLayout list,
                          int icon, String label, final Class<?> target) {
        View row = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, list, false);
        ((android.widget.ImageView) row.findViewById(R.id.sheetIcon)).setImageResource(icon);
        ((android.widget.TextView) row.findViewById(R.id.sheetLabel)).setText(label);
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dlg.dismiss();
                if (target == null) Ui.toast(HomeActivity.this, getString(R.string.soon));
                else open(target);
            }
        });
        list.addView(row);
    }

    private void shareApp() {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, getString(R.string.invite_text));
            startActivity(Intent.createChooser(i, getString(R.string.invite_title)));
        } catch (Exception e) { }
    }

    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Ui.toast(this, getString(R.string.soon)); }
    }

    private void selectTab(boolean classes) {
        findViewById(R.id.underlineClasses).setVisibility(classes ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.underlineSchedule).setVisibility(classes ? View.INVISIBLE : View.VISIBLE);
    }

    private void refresh() {
        String name = Prefs.name(this);
        ((TextView) findViewById(R.id.greeting)).setText(Ui.greeting(this));
        ((TextView) findViewById(R.id.userName)).setText(
                name.length() == 0 ? getString(R.string.teacher_prefix).trim()
                        : getString(R.string.teacher_prefix) + name);
        ((TextView) findViewById(R.id.dateWeek)).setText(Ui.todayWeek(this));
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayDateOnly(this));
        refreshLang();
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        refresh();
        showPhoto();
        Sync.background(this);
        AlarmScheduler.reschedule(this);
    }

    @Override
    protected void onPause() {
        foreground = false;
        super.onPause();
    }
}
