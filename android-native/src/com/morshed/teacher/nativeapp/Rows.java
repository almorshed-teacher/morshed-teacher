package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** صفوف الكروت المستخدمة في شاشات القوايم (نفس شكل كارت ١٢٩٩) */
public class Rows {
    public static View add(Activity a, LinearLayout box, int icon, String name, String meta, boolean chevron) {
        View row = LayoutInflater.from(a).inflate(R.layout.row_card, box, false);
        ((ImageView) row.findViewById(R.id.rowIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.rowName)).setText(name);
        TextView m = (TextView) row.findViewById(R.id.rowMeta);
        if (meta == null || meta.length() == 0) m.setVisibility(View.GONE);
        else m.setText(meta);
        if (chevron) row.findViewById(R.id.rowGo).setVisibility(View.VISIBLE);
        box.addView(row);
        Ui.fonts(row, a);
        return row;
    }
}
