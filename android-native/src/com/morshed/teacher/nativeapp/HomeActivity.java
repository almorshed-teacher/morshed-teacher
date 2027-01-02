package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** الشاشة الرئيسية — مطابقة لتصميم ١٢٩٩ */
public class HomeActivity extends BaseActivity {
    public static boolean foreground = false;
    private static final String APP_LINK = "https://almorshed-teacher.github.io/morshed-teacher/";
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

        findViewById(R.id.tabClasses).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(true); showPanel(true); }
        });
        findViewById(R.id.tabSchedule).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(false); showPanel(false); }
        });

        selectTab(true);

        click(R.id.cardDist, DistActivity.class);
        click(R.id.cardBooks, BooksActivity.class);
        click(R.id.cardPrep, PrepActivity.class);
        click(R.id.cardPerf, PerfActivity.class);
        click(R.id.cardAssess, AssessActivity.class);
        click(R.id.cardRasd, RasdActivity.class);
        click(R.id.cardHolidays, HolidaysActivity.class);
        click(R.id.cardRadio, RadioActivity.class);
        click(R.id.cardCert, CertActivity.class);
        click(R.id.cardPacket, PacketActivity.class);

        // «الكل» بيفرد الشبكة وبيبقى «أقل» — زي ١٢٩٩
        final View extra1 = findViewById(R.id.extraRow1);
        final View extra2 = findViewById(R.id.extraRow2);
        final TextView allLabel = (TextView) findViewById(R.id.allLabel);
        final View allChev = findViewById(R.id.allChev);
        findViewById(R.id.cardAll).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean show = extra1.getVisibility() != View.VISIBLE;
                extra1.setVisibility(show ? View.VISIBLE : View.GONE);
                extra2.setVisibility(show ? View.VISIBLE : View.GONE);
                allLabel.setText(show ? R.string.t_less : R.string.t_all);
                allChev.animate().rotation(show ? 180f : 0f).setDuration(140).start();
            }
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
            public void onClick(View v) {
                hideSheet();
                View pnl = findViewById(R.id.tabPanel);
                if (pnl != null) pnl.setVisibility(View.GONE);
                View sc = findViewById(R.id.homeScroll);
                if (sc != null) sc.scrollTo(0, 0);
            }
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
        try {
            startActivity(new Intent(this, target));
        } catch (Exception e) {
            // ممنوع زرار يدوس ومفيش حاجة تحصل — نافذة فيها سبب المشكلة بالحرف
            try {
                new android.app.AlertDialog.Builder(this)
                        .setTitle("مش قادر أفتح الشاشة")
                        .setMessage("الشاشة: " + target.getSimpleName()
                                + "\nالسبب: " + e.getClass().getSimpleName()
                                + (e.getMessage() == null ? "" : ("\n" + e.getMessage())))
                        .setPositiveButton("تمام", null)
                        .show();
            } catch (Exception e2) {
                Ui.toast(this, "الشاشة دي لسه مش متاحة في النسخة دي");
            }
        }
    }

    /** لوحة فصولك/جدولك — بتفتح جوه الرئيسية تحت الهيدر زي ١٢٩٩ */
    private void showPanel(boolean classes) {
        View p = findViewById(R.id.tabPanel);
        if (p.getVisibility() == View.VISIBLE && panelIsClasses == classes) {
            p.setVisibility(View.GONE);
            return;
        }
        panelIsClasses = classes;
        p.setVisibility(View.VISIBLE);
        renderPanel(classes);
    }

    /** إعادة رسم اللوحة اللي ظاهرة (بعد ما الشيت بيحفظ مثلًا) */
    private void refreshPanel() {
        View p = findViewById(R.id.tabPanel);
        if (p != null && p.getVisibility() == View.VISIBLE) renderPanel(panelIsClasses);
    }

    /** شيت «اختار الفصل» زي ١٢٩٩ */
    private void showClassSheet() {
        android.widget.FrameLayout layer =
                (android.widget.FrameLayout) findViewById(R.id.sheetLayer);
        ClassSheet.show(this, layer, new ClassSheet.OnDone() {
            public void onDone() { refreshPanel(); }
        });
    }

    private void renderPanel(boolean classes) {
        View p = findViewById(R.id.tabPanel);
        LinearLayout panel = (LinearLayout) p;
        panel.removeAllViews();
        float d = getResources().getDisplayMetrics().density;

        // زي ١٢٩٩: اللوحة بيضاء بحواف ١٢ وبتاخد عرض الشاشة من غير حشو الكروت
        int pad = (int) (5 * d);
        if (classes) {
            panel.setBackgroundColor(0x00000000);
            panel.setPadding(0, 0, 0, 0);
        } else {
            panel.setBackgroundResource(R.drawable.bg_panel_inline);
            panel.setPadding(pad, pad, pad, pad);
        }
        LinearLayout.LayoutParams plp = (LinearLayout.LayoutParams) panel.getLayoutParams();
        plp.setMarginStart((int) (-6 * d));
        plp.setMarginEnd((int) (-6 * d));
        plp.topMargin = (int) (-6 * d);
        panel.setLayoutParams(plp);

        TextView title = new TextView(this);
        title.setText(classes ? R.string.tab_classes : R.string.tab_schedule);
        title.setTextSize(16.5f);
        title.setTextColor(0xFF123B3F);
        title.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        panel.addView(title);

        if (classes) {
            // كارت «فصولك» زي ١٢٩٩: العنوان + العدد + ملخص + زرار تعديل
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_page_card);
            int cp = (int) (14 * d);
            card.setPadding(cp, (int) (12 * d), cp, (int) (12 * d));
            card.setElevation(1 * d);
            LinearLayout.LayoutParams clpm = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clpm.setMarginStart((int) (8 * d));
            clpm.setMarginEnd((int) (8 * d));
            card.setLayoutParams(clpm);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView lbl = new TextView(this);
            lbl.setText(getString(R.string.tab_classes) + " (" + arNum(countClasses()) + ")");
            lbl.setTextSize(14);
            lbl.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            lbl.setTextColor(0xFF0E9E93);
            row.addView(lbl, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView cnt = new TextView(this);
            String raw = Prefs.classesRaw(this);
            int n = 0;
            for (String ln : raw.split("\n")) {
                if (ln.split("\\|").length >= 3) n++;
            }
            cnt.setText(String.valueOf(n));
            cnt.setTextSize(14);
            cnt.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            cnt.setTextColor(0xFF0E9E93);
            row.addView(cnt);
            card.addView(row);

            // مجمّع حسب المادة زي clsGrouped في ١٢٩٩: سطر المادة وتحته شرائح فصولها
            org.json.JSONArray items = Prefs.classItems(this);
            java.util.LinkedHashMap<Integer, java.util.ArrayList<String>> bySub =
                    new java.util.LinkedHashMap<Integer, java.util.ArrayList<String>>();
            for (int i = 0; i < items.length(); i++) {
                org.json.JSONObject o = items.optJSONObject(i);
                if (o == null) continue;
                int sub = o.optInt("s", 0);
                int g = o.optInt("g", 0);
                String sec = o.optString("c", "");
                String label = arNum(g);
                if (sec.length() > 0 && !"0".equals(sec)) {
                    int secNum = 0;
                    try { secNum = Integer.parseInt(sec.trim()); } catch (Exception e) { secNum = 0; }
                    if (secNum > 0) label = label + "/" + arNum(secNum);
                }
                if (!bySub.containsKey(sub)) bySub.put(sub, new java.util.ArrayList<String>());
                bySub.get(sub).add(label);
            }
            if (bySub.isEmpty()) {
                TextView none = new TextView(this);
                none.setText(getString(R.string.no_classes_yet));
                none.setTextSize(11.5f);
                none.setTextColor(0xFF8AA9A5);
                none.setPadding(0, (int) (6 * d), 0, (int) (10 * d));
                card.addView(none);
            } else {
                for (Integer sub : bySub.keySet()) {
                    TextView subName = new TextView(this);
                    subName.setText(Lang.t(this, ClassSheet.SHORT[Math.max(0,
                            Math.min(ClassSheet.SHORT.length - 1, sub))]));
                    subName.setTextSize(12);
                    subName.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                    subName.setTextColor(0xFF123B3F);
                    subName.setPadding(0, (int) (8 * d), 0, (int) (4 * d));
                    card.addView(subName);

                    LinearLayout chips = new LinearLayout(this);
                    chips.setOrientation(LinearLayout.HORIZONTAL);
                    chips.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
                    for (String cl : bySub.get(sub)) {
                        TextView chip = new TextView(this);
                        chip.setText(cl);
                        chip.setTextSize(11.5f);
                        chip.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                        chip.setTextColor(0xFF0E9E93);
                        chip.setBackgroundResource(R.drawable.bg_chip_ok);
                        chip.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        lp.setMarginEnd((int) (6 * d));
                        chip.setLayoutParams(lp);
                        chips.addView(chip);
                    }
                    card.addView(chips);
                }
            }

            LinearLayout edit = new LinearLayout(this);
            edit.setOrientation(LinearLayout.HORIZONTAL);
            edit.setGravity(android.view.Gravity.CENTER);
            edit.setBackgroundResource(R.drawable.bg_edit_pill);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams((int) (101 * d), (int) (40 * d));
            elp.gravity = android.view.Gravity.START;
            edit.setLayoutParams(elp);
            ImageView pen = new ImageView(this);
            pen.setImageResource(R.drawable.ic_pencil);
            edit.addView(pen, new LinearLayout.LayoutParams((int) (16 * d), (int) (16 * d)));
            TextView et = new TextView(this);
            et.setText(R.string.edit);
            et.setTextSize(13);
            et.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            et.setTextColor(0xFF6D28D9);
            LinearLayout.LayoutParams etlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            etlp.setMarginStart((int) (7 * d));
            edit.addView(et, etlp);
            edit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showClassSheet(); }
            });
            card.addView(edit);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showClassSheet(); }
            });

            panel.addView(card);
        } else {
            ScheduleActivity.buildInline(this, panel);
        }

        Ui.fonts(panel, this);
        refreshLang(panel);
    }

    private int countClasses() {
        try { return Prefs.classItems(this).length(); } catch (Exception e) { return 0; }
    }

    private boolean panelIsClasses = true;

    private String arNum(int n) {
        if (Lang.on(this)) return String.valueOf(n);
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char ch : String.valueOf(n).toCharArray()) {
            b.append(ch >= '0' && ch <= '9' ? dg.charAt(ch - '0') : ch);
        }
        return b.toString();
    }

    /** شيت «المزيد» زي ١٢٩٩ — جوّه الشاشة عشان شريط التنقل يفضل باين فوقه */
    private void showMoreSheet() {
        final android.widget.FrameLayout layer = (android.widget.FrameLayout) findViewById(R.id.sheetLayer);
        View v = getLayoutInflater().inflate(R.layout.sheet_more, null);
        layer.removeAllViews();
        layer.addView(v);
        layer.setVisibility(View.VISIBLE);
        View scrim = v.findViewById(R.id.sheetScrim);
        if (scrim != null) scrim.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { hideSheet(); }
        });
        android.widget.LinearLayout list = (android.widget.LinearLayout) v.findViewById(R.id.sheetList);
        View cert = sheetRow(list, R.drawable.ic_award, getString(R.string.sheet_cert), CertActivity.class);
        if (cert != null) {
            android.widget.LinearLayout rowL = (android.widget.LinearLayout) ((android.view.ViewGroup) cert).getChildAt(0);
            android.widget.TextView badge = new android.widget.TextView(this);
            badge.setText("تجربة مجانية");
            badge.setTextSize(9f);
            badge.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            badge.setTextColor(0xFF0E9E93);
            badge.setBackgroundResource(R.drawable.bg_badge_trial);
            badge.setPadding((int) (7 * getResources().getDisplayMetrics().density),
                    (int) (2 * getResources().getDisplayMetrics().density),
                    (int) (7 * getResources().getDisplayMetrics().density),
                    (int) (2 * getResources().getDisplayMetrics().density));
            android.widget.LinearLayout.LayoutParams blp = new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.setMarginEnd((int) (6 * getResources().getDisplayMetrics().density));
            badge.setLayoutParams(blp);
            rowL.addView(badge, rowL.getChildCount() - 1);
        }
        sheetRow(list, R.drawable.ic_speaker, getString(R.string.radio_title), RadioActivity.class);
        sheetRow(list, R.drawable.ic_calendar, getString(R.string.holidays_title), HolidaysActivity.class);
        View pk = sheetRow(list, R.drawable.ic_doc, getString(R.string.packet_title), PacketActivity.class);
        if (pk != null) {
            View cv = pk.findViewById(R.id.sheetChev);
            if (cv instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) cv;
                iv.setImageResource(R.drawable.ic_lock);
                iv.setImageTintList(android.content.res.ColorStateList.valueOf(0xFFB5D6D3));
            }
        }
        // لوحة التحكم — بتظهر للأدمن بس (التحقق من السيرفر بـam_i_admin)
        // بتظهر للأدمن — وكمان لو لسه ما اتأكدتش من الصلاحية (الصفحة نفسها بتتحقق)
        if (Prefs.isAdmin(this) || !Prefs.p(this).getBoolean("admin_checked", false)) {
            View adm = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, list, false);
            ((android.widget.ImageView) adm.findViewById(R.id.sheetIcon)).setImageResource(R.drawable.ic_shield);
            ((android.widget.TextView) adm.findViewById(R.id.sheetLabel)).setText("لوحة التحكم");
            adm.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) { hideSheet(); open(AdminActivity.class); }
            });
            list.addView(adm);
        }
        View share = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, list, false);
        ((android.widget.ImageView) share.findViewById(R.id.sheetIcon)).setImageResource(R.drawable.ic_share);
        ((android.widget.TextView) share.findViewById(R.id.sheetLabel)).setText(R.string.invite_title);
        share.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { hideSheet(); shareApp(); }
        });
        list.addView(share);
        View settings = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, list, false);
        ((android.widget.ImageView) settings.findViewById(R.id.sheetIcon)).setImageResource(R.drawable.ic_gear);
        ((android.widget.TextView) settings.findViewById(R.id.sheetLabel)).setText("الإعدادات");
        settings.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { hideSheet(); open(SettingsActivity.class); }
        });
        list.addView(settings);
        // آخر صف من غير خط فاصل، والإصدار تحت زي ١٢٩٩
        if (list.getChildCount() > 0) {
            View last = list.getChildAt(list.getChildCount() - 1);
            View dv = last.findViewById(R.id.sheetDiv);
            if (dv != null) dv.setVisibility(View.GONE);
        }
        ((TextView) v.findViewById(R.id.sheetVer)).setText(
                "الإصدار v" + Ui.versionCode(this));
        Ui.fonts(v, this);
    }

    @Override
    public void onBackPressed() {
        android.widget.FrameLayout layer = (android.widget.FrameLayout) findViewById(R.id.sheetLayer);
        if (layer != null && layer.getVisibility() == View.VISIBLE) { hideSheet(); return; }
        super.onBackPressed();
    }

    private void hideSheet() {
        android.widget.FrameLayout layer = (android.widget.FrameLayout) findViewById(R.id.sheetLayer);
        if (layer != null) {
            layer.removeAllViews();
            layer.setVisibility(View.GONE);
        }
    }

    private View sheetRow(android.widget.LinearLayout list,
                          int icon, String label, final Class<?> target) {
        View row = android.view.LayoutInflater.from(this).inflate(R.layout.row_sheet, list, false);
        ((android.widget.ImageView) row.findViewById(R.id.sheetIcon)).setImageResource(icon);
        ((android.widget.TextView) row.findViewById(R.id.sheetLabel)).setText(label);
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                hideSheet();
                if (target == null) Ui.toast(HomeActivity.this, getString(R.string.soon));
                else open(target);
            }
        });
        list.addView(row);
        return row;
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

    /** ١٢٩٩ بيسيب الشرطة الصفرا تحت التبويبين الاتنين — التبديل بس بيفتح اللوحة */
    private void selectTab(boolean classes) {
        findViewById(R.id.underlineClasses).setVisibility(View.VISIBLE);
        findViewById(R.id.underlineSchedule).setVisibility(View.VISIBLE);
    }

    private void refresh() {
        // الاسم الكامل من بيانات الحساب: الاسم الأول + العائلة
        String name = Prefs.name(this);
        String name2 = Prefs.name2(this);
        String full = (name + " " + name2).trim();
        if (full.length() == 0) full = name;
        ((TextView) findViewById(R.id.greeting)).setText(Ui.greeting(this));
        ((TextView) findViewById(R.id.userName)).setText(
                full.length() == 0 ? getString(R.string.teacher_prefix).trim()
                        : getString(R.string.teacher_prefix) + full);
        TextView specV = (TextView) findViewById(R.id.userSpec);
        if (specV != null) {
            // زي ١٢٩٩: «معلم اللغة العربية» — مش اسم التخصص الخام
            specV.setText(getString(R.string.app_tagline));
        }
        ((TextView) findViewById(R.id.dateWeek)).setText(Ui.todayWeek(this));
        ((TextView) findViewById(R.id.dateText)).setText(Ui.todayDateOnly(this));
        TextView ver = (TextView) findViewById(R.id.versionText);
        if (ver != null) ver.setText("نسخة " + Ui.versionCode(this));
        refreshLang();
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        refresh();
        View pnl = findViewById(R.id.tabPanel);
        if (pnl != null && pnl.getVisibility() == View.VISIBLE) {
            pnl.setVisibility(View.GONE);
            showPanel(panelIsClasses);
        }
        showPhoto();
        Sync.background(this);
        // نجيب الاسم/التخصص من الحساب لو مش موجودين محليًا، وبعدها نحدّث الترحيب
        new Thread(new Runnable() {
            public void run() {
                Sync.fetchProfile(HomeActivity.this);
                runOnUiThread(new Runnable() {
                    public void run() { refresh(); }
                });
            }
        }).start();
        AlarmScheduler.reschedule(this);
        // لو التذكير شغال والإشعارات ممنوعة: نطلب الإذن مرة واحدة بس
        try {
            if (ScheduleStore.bellOn(this) && !Perms.notifGranted(this)
                    && !Prefs.p(this).getBoolean("asked_notif", false)) {
                Prefs.p(this).edit().putBoolean("asked_notif", true).apply();
                Perms.requestNotif(this, 4110);
            }
        } catch (Exception e) { }
        // صلاحية الأدمن: بتتحدد من السيرفر وبتخلي «لوحة التحكم» تظهر في المزيد
        new Thread(new Runnable() {
            public void run() {
                if (!Sync.signedIn(HomeActivity.this)) { Prefs.setAdmin(HomeActivity.this, false); return; }
                // نجدد الجلسة قبل أي طلب (التوكن بيعيش ساعة)
                try { Sync.ensureSession(HomeActivity.this); } catch (Exception e) { }
                Object r = Sync.rpc(HomeActivity.this, "am_i_admin", new org.json.JSONObject());
                boolean adm = false;
                if (r instanceof org.json.JSONObject) {
                    org.json.JSONObject o = (org.json.JSONObject) r;
                    adm = o.optBoolean("am_i_admin", o.optBoolean("value", false));
                }
                Prefs.setAdmin(HomeActivity.this, adm);
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] perms, int[] res) {
        super.onRequestPermissionsResult(rc, perms, res);
        try { AlarmScheduler.reschedule(this); } catch (Exception e) { }
    }

    @Override
    protected void onPause() {
        foreground = false;
        super.onPause();
    }
}
