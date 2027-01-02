package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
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
        // ١٢٩٩: أيقونة ٥٠×٥٠ على مربع ذهبي + سهم
        ImageView ic = (ImageView) r.findViewById(R.id.rowIcon);
        int s50 = Math.round(50 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s50, s50);
        ic.setLayoutParams(lp);
        int pad = Math.round(13 * getResources().getDisplayMetrics().density);
        ic.setPadding(pad, pad, pad, pad);
        ic.setBackgroundResource(R.drawable.bg_tile_gold);
        ic.setColorFilter(0xFFFFFFFF);
        r.findViewById(R.id.rowGo).setVisibility(View.VISIBLE);
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(PacketActivity.this, RequestActivity.class));
            }
        });
        Ui.foot(this, box);
    }
}
