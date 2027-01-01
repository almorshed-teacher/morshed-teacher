package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** اختيار المرحلة — زي ١٢٩٩ */
public class PickActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_pick);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.pick_stage_title);
        ((TextView) findViewById(R.id.pageSub)).setText(R.string.pick_stage_sub);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PickActivity.this, SettingsActivity.class));
            }
        });
        Prefs.setEditClass(this, -1);
        findViewById(R.id.stagePrimary).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(1); }
        });
        findViewById(R.id.stagePrep).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { go(2); }
        });
        findViewById(R.id.inviteBtn).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, getString(R.string.invite_text));
                    startActivity(Intent.createChooser(i, getString(R.string.invite_title)));
                } catch (Exception e) { }
            }
        });
    }

    private void go(int stage) {
        Prefs.setStage(this, stage);
        startActivity(new Intent(this, SubjectsActivity.class));
    }
}
