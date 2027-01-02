package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** ملزمة المرشد — نفس بطاقة ١٢٩٩، والطلب بيتم على واتساب */
public class PacketActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.packet_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PacketActivity.this, SettingsActivity.class));
            }
        });
        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        View r = Rows.add(this, box, R.drawable.ic_book, "ملزمة الترم " + Ui.termName(this),
                "PDF · ٢٤ صفحة · شرح وتدريبات", true);
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PacketActivity.this, RequestActivity.class));
            }
        });
        Ui.foot(this, box);
    }
}
