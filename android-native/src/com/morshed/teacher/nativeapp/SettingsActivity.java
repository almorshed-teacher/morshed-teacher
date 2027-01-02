package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** ضبط — إعدادات التطبيق */
public class SettingsActivity extends BaseActivity {
    private static final int RC_NOTIF = 4102;
    private TextView alarmStatus;
    private LinearLayout alarmWarn;
    private TextView alarmWarnText;
    private TextView alarmTone;
    private android.media.MediaPlayer toneMp;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        Ui.fonts(findViewById(android.R.id.content), this);
        Ui.footAtEnd(this);
        addPermsRow();
        addAlarmCard();
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.settings_title);
        ((TextView) findViewById(R.id.pageSub)).setText(R.string.settings_sub);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        // زر الشمال في «ضبط» = مربع ذهبي بدرع (زي ١٢٩٩ بالظبط)
        View shieldBtn = findViewById(R.id.btnSettings);
        shieldBtn.setBackgroundResource(R.drawable.bg_sq_gold);
        android.widget.ImageView shieldIc = (android.widget.ImageView)
                ((android.widget.FrameLayout) shieldBtn).getChildAt(0);
        shieldIc.setImageResource(R.drawable.ic_shield);
        shieldIc.setContentDescription("لوحة التحكم");
        // الدرع الذهبي = لوحة التحكم (زي ١٢٩٩) — الشاشة نفسها بتتحقق من صلاحية الأدمن
        shieldBtn.setClickable(true);
        shieldBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, AdminActivity.class));
            }
        });

        findViewById(R.id.rowLang).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setLangOn(SettingsActivity.this, !Prefs.langOn(SettingsActivity.this));
                recreate();
            }
        });
        findViewById(R.id.rowRead).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setReadMode(SettingsActivity.this, !Prefs.readMode(SettingsActivity.this));
                refresh();
            }
        });
        findViewById(R.id.rowSounds).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setSoundsMuted(SettingsActivity.this, !Prefs.soundsMuted(SettingsActivity.this));
                AlarmScheduler.reschedule(SettingsActivity.this);
                refresh();
            }
        });
        findViewById(R.id.rowNotif).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Perms.notifGranted(SettingsActivity.this)) Perms.openNotif(SettingsActivity.this);
                else Perms.requestNotif(SettingsActivity.this, RC_NOTIF);
            }
        });
        findViewById(R.id.rowUpdate).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { checkUpdate(); }
        });
        findViewById(R.id.rowAbout).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new android.app.AlertDialog.Builder(SettingsActivity.this)
                        .setTitle(R.string.app_name)
                        .setMessage("مرشد المعلم — نسخة أندرويد أصلية\n"
                                + "الإصدار " + Update.ar(SettingsActivity.this, Ui.versionCode(SettingsActivity.this))
                                + "\n\n"
                                + "توزيعة المنهج، التحضير، الأداءات اليومية، التقييم الأسبوعي، سجلات الرصد، "
                                + "ملزمة المرشد، الإذاعة المدرسية، الإجازات الرسمية.")
                        .setPositiveButton("تمام", null)
                        .show();
            }
        });
        findViewById(R.id.rowSupport).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://wa.me/201212100188")));
                } catch (Exception e) {
                    Ui.toast(SettingsActivity.this, "مش قادر أفتح واتساب");
                }
            }
        });
        findViewById(R.id.rowPass).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { changePassword(); }
        });
        findViewById(R.id.rowLogout).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!Sync.signedIn(SettingsActivity.this)) {
                    Ui.toast(SettingsActivity.this, "مفيش حساب مسجل دخول");
                    return;
                }
                Sync.signOut(SettingsActivity.this);
                Ui.toast(SettingsActivity.this, "اتسجلت خروج");
            }
        });

        SeekBar seek = (SeekBar) findViewById(R.id.fontSeek);
        seek.setProgress(Prefs.fontStep(this));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                Prefs.setFontStep(SettingsActivity.this, p);
                ((TextView) findViewById(R.id.pctLabel)).setText(Ui.pct(SettingsActivity.this, Prefs.fontScale(SettingsActivity.this)));
                // تطبيق فوري على الشاشة — قبل كده كان محتاج تخرج وتدخل
                Ui.fonts(findViewById(android.R.id.content), SettingsActivity.this);
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        refresh();
    }

    /** تغيير باسورد الحساب — بيتم على السيرفر وبيشتغل بعد كده على الموقع والتطبيق */
    private void changePassword() {
        if (!Sync.signedIn(this)) {
            Ui.toast(this, "سجّل دخول الأول من «الحساب والمزامنة»");
            return;
        }
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setHint("الباسورد الجديد (٦ حروف على الأقل)");
        in.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        in.setPadding(pad, pad, pad, pad);
        new android.app.AlertDialog.Builder(this)
                .setTitle("تغيير الباسورد")
                .setView(in)
                .setPositiveButton("تغيير", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        final String pw = in.getText().toString();
                        if (pw.length() < 6) { Ui.toast(SettingsActivity.this, "الباسورد لازم ٦ حروف على الأقل"); return; }
                        new Thread(new Runnable() {
                            public void run() {
                                final String err = Sync.changePassword(SettingsActivity.this, pw);
                                runOnUiThread(new Runnable() {
                                    public void run() {
                                        Ui.toast(SettingsActivity.this, err == null ? "اتغير الباسورد" : err);
                                    }
                                });
                            }
                        }).start();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void mark(int id, boolean on) {
        FrameLayout f = (FrameLayout) findViewById(id);
        f.setBackgroundResource(on ? R.drawable.bg_switch_on : R.drawable.bg_switch_off);
        View knob = f.getChildAt(0);
        if (knob != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) knob.getLayoutParams();
            lp.gravity = on ? android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.END
                    : android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START;
            knob.setLayoutParams(lp);
        }
    }

    private void refresh() {
        refreshAlarm();
        mark(R.id.swLang, Prefs.langOn(this));
        mark(R.id.swRead, Prefs.readMode(this));
        mark(R.id.swSounds, Prefs.soundsMuted(this));
        mark(R.id.swNotif, Perms.notifGranted(this));
        ((TextView) findViewById(R.id.pctLabel)).setText(Ui.pct(this, Prefs.fontScale(this)));
    }

    /** «تحديث التطبيق»: بيقرا version.json ويقارن برقم النسخة الحالي */
    private void checkUpdate() {
        final android.app.ProgressDialog pd = new android.app.ProgressDialog(this);
        pd.setMessage("بدور على تحديث…");
        pd.setCancelable(false);
        pd.show();
        Update.check(this, new Update.Cb() {
            public void done(int latestCode, String latestName, final String apkUrl,
                             String notes, String error) {
                if (pd.isShowing()) { try { pd.dismiss(); } catch (Exception e) { } }
                int mine = Ui.versionCode(SettingsActivity.this);
                android.app.AlertDialog.Builder b =
                        new android.app.AlertDialog.Builder(SettingsActivity.this);
                if (error != null) {
                    b.setTitle("مش قادر أشوف التحديث")
                            .setMessage(error)
                            .setPositiveButton("افتح صفحة التحميل", new android.content.DialogInterface.OnClickListener() {
                                public void onClick(android.content.DialogInterface d, int w) {
                                    try {
                                        startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(Update.PAGE_URL)));
                                    } catch (Exception e) { }
                                }
                            })
                            .setNegativeButton("إغلاق", null)
                            .show();
                    return;
                }
                if (latestCode > mine) {
                    String msg = "فيه نسخة جديدة v" + Update.ar(SettingsActivity.this, latestCode)
                            + "\nأنت على v" + Update.ar(SettingsActivity.this, mine)
                            + (notes.length() > 0 ? "\n\n" + notes : "")
                            + "\n\nهتنزّل من هنا وتتثبت فوق نسختك وبياناتك بتفضل زي ما هي.";
                    b.setTitle("فيه تحديث جديد")
                            .setMessage(msg)
                            .setPositiveButton("نزّل التحديث", new android.content.DialogInterface.OnClickListener() {
                                public void onClick(android.content.DialogInterface d, int w) {
                                    try {
                                        startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(apkUrl.length() > 0 ? apkUrl : Update.PAGE_URL)));
                                    } catch (Exception e) { }
                                }
                            })
                            .setNegativeButton("بعدين", null)
                            .show();
                } else {
                    b.setTitle("أنت على أحدث نسخة")
                            .setMessage("الإصدار " + Update.ar(SettingsActivity.this, mine) + " هو الأحدث المنشور.")
                            .setPositiveButton("تمام", null)
                            .show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onDestroy() {
        try { if (toneMp != null) { toneMp.release(); toneMp = null; } } catch (Exception e) { }
        super.onDestroy();
    }

    /** صف «أذونات التطبيق» — بيرجع شاشة الأذونات في أي وقت */
    private void addPermsRow() {
        try {
            android.view.View root = findViewById(android.R.id.content);
            android.widget.ScrollView sc = findScroll(root);
            if (sc == null || sc.getChildCount() == 0) return;
            if (!(sc.getChildAt(0) instanceof android.widget.LinearLayout)) return;
            android.widget.LinearLayout box = (android.widget.LinearLayout) sc.getChildAt(0);
            float d = getResources().getDisplayMetrics().density;
            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding((int) (14 * d), (int) (12 * d), (int) (14 * d), (int) (12 * d));
            android.widget.TextView t = new android.widget.TextView(this);
            t.setText("أذونات التطبيق");
            t.setTextSize(14.5f);
            t.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            t.setTextColor(0xFF123B3F);
            row.addView(t, new android.widget.LinearLayout.LayoutParams(0,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.TextView go = new android.widget.TextView(this);
            go.setText("اضبط");
            go.setTextSize(12.5f);
            go.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            go.setTextColor(0xFF0E9E93);
            row.addView(go);
            row.setOnClickListener(new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) {
                    startActivity(new android.content.Intent(SettingsActivity.this, PermissionsActivity.class));
                }
            });
            box.addView(row, 0);
            Ui.fonts(row, this);

            // تحذير واضح لو الرنة مش مضمونة (إذن ناقص)
            if (!Perms.critical(this)) {
                android.widget.LinearLayout warn = new android.widget.LinearLayout(this);
                warn.setOrientation(android.widget.LinearLayout.VERTICAL);
                warn.setBackgroundColor(0xFFFDF3E6);
                warn.setPadding((int) (14 * d), (int) (10 * d), (int) (14 * d), (int) (10 * d));
                android.widget.TextView wt = new android.widget.TextView(this);
                wt.setText("الرنة مش مضمونة — فيه إذن ناقص");
                wt.setTextSize(13);
                wt.setTypeface(Ui.typeface(this, Ui.W_BOLD));
                wt.setTextColor(0xFFB4671B);
                warn.addView(wt);
                android.widget.TextView ws = new android.widget.TextView(this);
                ws.setText("من غير الإشعارات والتنبيهات الدقيقة واستثناء البطارية، الرنة ممكن تتأخر أو ما ترنش والتطبيق مقفول. اضغط هنا لضبطها.");
                ws.setTextSize(11.5f);
                ws.setTypeface(Ui.typeface(this, Ui.W_MED));
                ws.setTextColor(0xFF9A6A2E);
                warn.addView(ws);
                warn.setOnClickListener(new android.view.View.OnClickListener() {
                    public void onClick(android.view.View v) {
                        startActivity(new android.content.Intent(SettingsActivity.this, PermissionsActivity.class));
                    }
                });
                box.addView(warn, 1);
                Ui.fonts(warn, this);
            }
        } catch (Exception e) { }
    }

    /** كارت تشخيص «منبهات الحصص» — عدد المنبهات المسجّلة وأقرب ميعاد + تجربة فورية */
    private void addAlarmCard() {
        try {
            android.view.View root = findViewById(android.R.id.content);
            android.widget.ScrollView sc = findScroll(root);
            if (sc == null || sc.getChildCount() == 0) return;
            if (!(sc.getChildAt(0) instanceof LinearLayout)) return;
            final LinearLayout box = (LinearLayout) sc.getChildAt(0);
            final float d = getResources().getDisplayMetrics().density;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.bg_page_card);
            int pad = (int) (14 * d);
            card.setPadding(pad, pad, pad, pad);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, (int) (10 * d), 0, 0);
            card.setLayoutParams(clp);

            LinearLayout head = new LinearLayout(this);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
            head.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView title = new TextView(this);
            title.setText("منبهات الحصص");
            title.setTextSize(14);
            title.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            title.setTextColor(0xFF123B3F);
            head.addView(title, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView go = new TextView(this);
            go.setText("الجدول");
            go.setTextSize(12.5f);
            go.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            go.setTextColor(0xFF0E9E93);
            go.setPadding((int) (8 * d), (int) (2 * d), 0, (int) (2 * d));
            go.setOnClickListener(new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) {
                    startActivity(new android.content.Intent(SettingsActivity.this, ScheduleActivity.class));
                }
            });
            head.addView(go);
            card.addView(head);

            alarmStatus = new TextView(this);
            alarmStatus.setTextSize(11.5f);
            alarmStatus.setTypeface(Ui.typeface(this, Ui.W_MED));
            alarmStatus.setTextColor(0xFF63807D);
            alarmStatus.setLineSpacing(0, 1.35f);
            alarmStatus.setPadding(0, (int) (6 * d), 0, (int) (8 * d));
            card.addView(alarmStatus);

            LinearLayout btns = new LinearLayout(this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            btns.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
            TextView test = new TextView(this);
            test.setText("جرّب منبه بعد دقيقة");
            test.setTextSize(12);
            test.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            test.setTextColor(0xFFFFFFFF);
            test.setBackgroundResource(R.drawable.bg_bell_on);
            test.setGravity(android.view.Gravity.CENTER);
            test.setPadding((int) (16 * d), (int) (9 * d), (int) (16 * d), (int) (9 * d));
            test.setOnClickListener(new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) {
                    AlarmScheduler.testSoon(SettingsActivity.this, 60);
                    Ui.toast(SettingsActivity.this, "تمام — المنبه هيرن بعد دقيقة. سيب التطبيق واقفل الشاشة وجرّب.");
                    refreshAlarm();
                }
            });
            btns.addView(test);
            TextView hear = new TextView(this);
            hear.setText("اسمع النغمة");
            hear.setTextSize(12);
            hear.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            hear.setTextColor(0xFF0E9E93);
            hear.setBackgroundResource(R.drawable.bg_page_card);
            hear.setGravity(android.view.Gravity.CENTER);
            hear.setPadding((int) (14 * d), (int) (9 * d), (int) (14 * d), (int) (9 * d));
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            hlp.setMarginStart((int) (8 * d));
            hear.setLayoutParams(hlp);
            hear.setOnClickListener(new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) { playTone(); }
            });
            btns.addView(hear);
            card.addView(btns);

            alarmTone = new TextView(this);
            alarmTone.setTextSize(11.5f);
            alarmTone.setTypeface(Ui.typeface(this, Ui.W_MED));
            alarmTone.setTextColor(0xFF63807D);
            alarmTone.setPadding(0, (int) (8 * d), 0, 0);
            card.addView(alarmTone);

            // بلوك التحذير — بيظهر بس لو فيه منبه ضاع أو تجربة ما اشتغلتش
            alarmWarn = new LinearLayout(this);
            alarmWarn.setOrientation(LinearLayout.VERTICAL);
            alarmWarn.setBackgroundColor(0xFFFDF3E6);
            alarmWarn.setPadding(pad, (int) (10 * d), pad, (int) (10 * d));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            wlp.setMargins(0, (int) (10 * d), 0, 0);
            alarmWarn.setLayoutParams(wlp);
            alarmWarnText = new TextView(this);
            alarmWarnText.setTextSize(12);
            alarmWarnText.setTypeface(Ui.typeface(this, Ui.W_BOLD));
            alarmWarnText.setTextColor(0xFFB4671B);
            alarmWarnText.setLineSpacing(0, 1.35f);
            alarmWarn.addView(alarmWarnText);

            LinearLayout wbtns = new LinearLayout(this);
            wbtns.setOrientation(LinearLayout.HORIZONTAL);
            wbtns.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
            wbtns.setPadding(0, (int) (8 * d), 0, 0);
            wbtns.addView(warnBtn("إعدادات البطارية", new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) { Perms.openBattery(SettingsActivity.this); }
            }), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            wbtns.addView(warnBtn("تشغيل تلقائي", new android.view.View.OnClickListener() {
                public void onClick(android.view.View v) { Perms.openAuto(SettingsActivity.this); }
            }), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            alarmWarn.addView(wbtns);
            card.addView(alarmWarn);

            box.addView(card, Math.min(2, box.getChildCount()));
            Ui.fonts(card, this);
            refreshAlarm();
        } catch (Exception e) { }
    }

    private TextView warnBtn(String label, final android.view.View.OnClickListener cl) {
        float d = getResources().getDisplayMetrics().density;
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextSize(11.5f);
        b.setTypeface(Ui.typeface(this, Ui.W_BOLD));
        b.setTextColor(0xFFB4671B);
        b.setBackgroundResource(R.drawable.bg_page_card);
        b.setGravity(android.view.Gravity.CENTER);
        b.setPadding((int) (8 * d), (int) (8 * d), (int) (8 * d), (int) (8 * d));
        b.setOnClickListener(cl);
        return b;
    }

    /** بيشغّل نغمة الجرس اللي المنبه بيستخدمها */
    private void playTone() {
        try {
            if (toneMp != null) { try { toneMp.release(); } catch (Exception e) { } toneMp = null; }
            toneMp = new android.media.MediaPlayer();
            toneMp.setAudioAttributes(new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            toneMp.setDataSource(this, Prefs.soundUri(this));
            toneMp.setOnCompletionListener(new android.media.MediaPlayer.OnCompletionListener() {
                public void onCompletion(android.media.MediaPlayer m) {
                    try { m.release(); } catch (Exception e) { }
                    if (toneMp == m) toneMp = null;
                }
            });
            toneMp.prepare();
            toneMp.start();
        } catch (Exception e) {
            Ui.toast(SettingsActivity.this, "مش قادر أشغّل النغمة");
        }
    }

    /** بيحدّث سطر حالة المنبهات والتحذير */
    private void refreshAlarm() {
        try {
            if (alarmStatus == null) return;
            int n = AlarmScheduler.count(this);
            long nx = AlarmScheduler.next(this);
            int reason = AlarmScheduler.reason(this);
            String st;
            if (reason != AlarmScheduler.R_OK) {
                st = AlarmScheduler.reasonText(this);
            } else if (n <= 0) {
                st = "التذكير شغال بس مفيش منبه مسجّل دلوقتي";
            } else {
                st = Ui.ar(String.valueOf(n)) + " منبه مسجّل · أقرب منبه " + AlarmScheduler.when(nx);
            }
            if (!Perms.notifGranted(this)) st += "\nالإشعارات ممنوعة للتطبيق — من غيرها التنبيه مش هيظهر";
            else if (!Perms.exact(this)) st += "\nالتنبيهات الدقيقة ممنوعة — التنبيه ممكن يتأخر دقايق";
            long test = AlarmScheduler.testAt(this);
            if (test > 0 && System.currentTimeMillis() < test + 90000L) {
                st += "\nمنبه تجربة مجدول " + AlarmScheduler.when(test);
            }
            alarmStatus.setText(st);
            if (alarmTone != null) {
                alarmTone.setText("نغمة المنبه: " + Prefs.ringtoneLabel(this));
            }

            if (alarmWarn == null) return;
            long missed = AlarmScheduler.missedAt(this);
            boolean testFail = test > 0 && System.currentTimeMillis() > test + 90000L
                    && AlarmScheduler.lastFired(this) < test;
            if (missed > 0) {
                alarmWarnText.setText("النظام منع منبه كان ميعاده " + AlarmScheduler.when(missed)
                        + ". ده بيحصل لما البطارية أو التشغيل التلقائي يقفلوا التطبيق — اسمح له من الزرارين دول.");
                alarmWarn.setVisibility(android.view.View.VISIBLE);
            } else if (testFail) {
                alarmWarnText.setText("منبه التجربة ما اشتغلش خالص. يعني النظام مانع التنبيهات — اسمح بالبطارية والتشغيل التلقائي وجرّب تاني.");
                alarmWarn.setVisibility(android.view.View.VISIBLE);
            } else {
                alarmWarn.setVisibility(android.view.View.GONE);
            }
        } catch (Exception e) { }
    }

    private android.widget.ScrollView findScroll(android.view.View v) {
        if (v instanceof android.widget.ScrollView) return (android.widget.ScrollView) v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.ScrollView s = findScroll(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }
}
