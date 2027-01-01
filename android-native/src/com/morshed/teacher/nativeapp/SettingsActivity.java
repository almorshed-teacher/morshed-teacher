package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** ضبط — إعدادات التطبيق */
public class SettingsActivity extends Activity {
    private static final int RC_NOTIF = 4102;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.settings_title);
        ((TextView) findViewById(R.id.pageSub)).setText(R.string.settings_sub);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { }
        });

        findViewById(R.id.rowLang).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setLangOn(SettingsActivity.this, !Prefs.langOn(SettingsActivity.this));
                refresh();
                Ui.toast(SettingsActivity.this, getString(R.string.soon));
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
            public void onClick(View v) { Ui.toast(SettingsActivity.this, getString(R.string.soon)); }
        });
        findViewById(R.id.rowAbout).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(SettingsActivity.this, getString(R.string.version_label)); }
        });
        findViewById(R.id.rowSupport).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(SettingsActivity.this, getString(R.string.soon)); }
        });
        findViewById(R.id.rowPass).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(SettingsActivity.this, getString(R.string.soon)); }
        });
        findViewById(R.id.rowLogout).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(SettingsActivity.this, getString(R.string.soon)); }
        });

        SeekBar seek = (SeekBar) findViewById(R.id.fontSeek);
        seek.setProgress(Prefs.fontStep(this));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                Prefs.setFontStep(SettingsActivity.this, p);
                ((TextView) findViewById(R.id.pctLabel)).setText(Ui.pct(Prefs.fontScale(SettingsActivity.this)));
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
        mark(R.id.swLang, Prefs.langOn(this));
        mark(R.id.swRead, Prefs.readMode(this));
        mark(R.id.swSounds, Prefs.soundsMuted(this));
        mark(R.id.swNotif, Perms.notifGranted(this));
        ((TextView) findViewById(R.id.pctLabel)).setText(Ui.pct(Prefs.fontScale(this)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }
}
