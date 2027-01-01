package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** شبكة أزرار .clsg زي ١٢٩٩: ٣ أعمدة، فرق ٨، radius 12، حشو 11/4، 14/700 #1E9286، والنشط تدرّج */
public class Grid {
    public interface OnPick { void onPick(int index); }

    public static void buttons(Activity a, LinearLayout box, String[] labels, int selected, final OnPick cb) {
        float d = a.getResources().getDisplayMetrics().density;
        box.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < labels.length; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = (int) (8 * d);
                row.setLayoutParams(rlp);
                box.addView(row);
            }
            TextView b = new TextView(a);
            b.setText(labels[i]);
            b.setGravity(Gravity.CENTER);
            b.setTextSize(14);
            b.setTypeface(Ui.typeface(a, Ui.W_BOLD));
            b.setPadding((int) (4 * d), (int) (11 * d), (int) (4 * d), (int) (11 * d));
            boolean on = i == selected;
            b.setBackgroundResource(on ? R.drawable.bg_clsg_on : R.drawable.bg_clsg);
            b.setTextColor(on ? 0xFFFFFFFF : 0xFF1E9286);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 3 != 0) lp.setMarginStart((int) (8 * d));
            b.setLayoutParams(lp);
            final int idx = i;
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { cb.onPick(idx); }
            });
            row.addView(b);
        }
    }
}
