package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private static final int RC_RING = 4101;
    private static final int RC_NOTIF = 4102;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        Ui.fonts(findViewById(android.R.id.content), this);

        final EditText input = (EditText) findViewById(R.id.nameInput);
        input.setText(Prefs.name(this));

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });

        findViewById(R.id.btnSaveName).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setName(SettingsActivity.this, input.getText().toString());
                Ui.toast(SettingsActivity.this, getString(R.string.s_saved));
            }
        });

        findViewById(R.id.btnRingPick).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickRingtone(); }
        });

        findViewById(R.id.btnRingTest).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                AlarmScheduler.testSoon(SettingsActivity.this, 10);
                Ui.toast(SettingsActivity.this, getString(R.string.s_ring_test_done));
            }
        });

        findViewById(R.id.rowNotif).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.requestNotif(SettingsActivity.this, RC_NOTIF); }
        });
        findViewById(R.id.rowExact).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openExact(SettingsActivity.this); }
        });
        findViewById(R.id.rowOverlay).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openOverlay(SettingsActivity.this); }
        });
        findViewById(R.id.rowBattery).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openBattery(SettingsActivity.this); }
        });
        findViewById(R.id.rowAuto).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Perms.openAuto(SettingsActivity.this); }
        });
    }

    private void pickRingtone() {
        try {
            Intent i = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM);
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false);
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, getString(R.string.s_ring));
            String cur = Prefs.ringtoneString(this);
            if (cur.length() > 0) i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(cur));
            startActivityForResult(i, RC_RING);
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أفتح نغمات الموبايل");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == RC_RING && res == RESULT_OK && data != null) {
            Uri u = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            Prefs.setRingtone(this, u == null ? "" : u.toString());
            AlarmReceiver.resetChannel(this);
            AlarmScheduler.reschedule(this);
            refresh();
        }
    }

    private void mark(int id, boolean ok) {
        TextView tv = (TextView) findViewById(id);
        tv.setText(ok ? getString(R.string.on) : getString(R.string.off));
        tv.setBackgroundResource(ok ? R.drawable.bg_chip_ok : R.drawable.bg_chip_off);
        tv.setTextColor(ok ? 0xFF0F8B82 : 0xFF7A5A05);
    }

    private void refresh() {
        ((TextView) findViewById(R.id.ringName)).setText(Prefs.ringtoneLabel(this));
        mark(R.id.stNotif, Perms.notifGranted(this));
        mark(R.id.stExact, Perms.exact(this));
        mark(R.id.stOverlay, Perms.overlay(this));
        mark(R.id.stBattery, Perms.battery(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }
}
