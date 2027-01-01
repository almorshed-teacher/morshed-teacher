package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** الإذاعة المدرسية — قسم اللغة العربية (المحتوى لسه زي ١٢٩٩: فاضي) */
public class RadioActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.radio_title);
        ((TextView) findViewById(R.id.pageSub)).setText("قسم اللغة العربية");
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(RadioActivity.this, SettingsActivity.class));
            }
        });
        LinearLayout box = (LinearLayout) findViewById(R.id.listBox);
        View card = getLayoutInflater().inflate(R.layout.row_empty_state, box, false);
        ((TextView) card.findViewById(R.id.emptyTitle)).setText("لسه فاضية");
        ((TextView) card.findViewById(R.id.emptyMsg)).setText("هنضيف محتواها مع بعض");
        box.addView(card);
        Ui.fonts(card, this);
        TextView foot = new TextView(this);
        foot.setText("مرشد المعلم");
        foot.setTextSize(10.5f);
        foot.setTextColor(0xFF9AB6B3);
        foot.setGravity(android.view.Gravity.CENTER);
        foot.setPadding(0, (int) (14 * getResources().getDisplayMetrics().density), 0, 0);
        box.addView(foot);
        Ui.fonts(foot, this);
    }
}
